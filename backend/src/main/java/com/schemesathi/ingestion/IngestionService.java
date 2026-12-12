package com.schemesathi.ingestion;

import com.schemesathi.common.Language;
import com.schemesathi.common.NotFoundException;
import com.schemesathi.ingestion.IngestRequest.ClauseInput;
import com.schemesathi.ingestion.IngestRequest.SchemeInput;
import com.schemesathi.scheme.Scheme;
import com.schemesathi.scheme.SchemeRepository;
import com.schemesathi.scheme.SourceDocument;
import com.schemesathi.scheme.SourceDocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The "indexing" half of RAG: clauses in → chunks → embeddings → pgvector.
 */
@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);
    /** Embedding APIs limit how many inputs one request may carry. */
    private static final int EMBED_BATCH = 64;

    private final SchemeRepository schemes;
    private final SourceDocumentRepository documents;
    private final VectorStore vectorStore;
    private final JdbcTemplate jdbc;
    private final ClauseChunker chunker;

    public IngestionService(SchemeRepository schemes, SourceDocumentRepository documents, VectorStore vectorStore,
                            JdbcTemplate jdbc, ClauseChunker chunker) {
        this.schemes = schemes;
        this.documents = documents;
        this.vectorStore = vectorStore;
        this.jdbc = jdbc;
        this.chunker = chunker;
    }

    @Transactional
    public IngestResponse ingest(IngestRequest req) {
        Scheme scheme = upsertScheme(req.scheme());
        var doc = req.document();
        Language language = Language.fromCode(doc.language());

        // 1. Remove the previous version of this document so answers never mix old and new rules.
        int replaced = deleteChunks(doc.documentKey());

        // 2. Clause -> chunks -> Spring AI Documents (text + metadata).
        List<Document> chunks = new ArrayList<>();
        for (ClauseInput clause : req.clauses()) {
            List<String> parts = chunker.chunk(clause.text());
            for (int i = 0; i < parts.size(); i++) {
                chunks.add(toDocument(scheme, doc, language, clause, parts.get(i), i + 1, parts.size()));
            }
        }

        // 3. Embed + store. VectorStore.add() calls the embedding model for us.
        for (int from = 0; from < chunks.size(); from += EMBED_BATCH) {
            vectorStore.add(chunks.subList(from, Math.min(chunks.size(), from + EMBED_BATCH)));
        }

        // 4. Book-keeping row.
        SourceDocument sd = documents.findByDocumentKey(doc.documentKey())
                .orElseGet(() -> new SourceDocument(doc.documentKey(), scheme));
        sd.setScheme(scheme);
        sd.update(doc.title(), language, doc.sourceUrl(), req.clauses().size(), chunks.size());
        documents.save(sd);

        log.info("Ingested {} ({} clauses -> {} chunks, replaced {})",
                doc.documentKey(), req.clauses().size(), chunks.size(), replaced);
        return new IngestResponse(scheme.getCode(), doc.documentKey(), req.clauses().size(), chunks.size(), replaced);
    }

    @Transactional
    public int deleteDocument(String documentKey) {
        SourceDocument sd = documents.findByDocumentKey(documentKey)
                .orElseThrow(() -> new NotFoundException("No document " + documentKey));
        int removed = deleteChunks(documentKey);
        documents.delete(sd);
        return removed;
    }

    private int deleteChunks(String documentKey) {
        return jdbc.update("DELETE FROM vector_store WHERE metadata ->> 'documentKey' = ?", documentKey);
    }

    private Document toDocument(Scheme scheme, IngestRequest.DocumentInput doc, Language language,
                                ClauseInput clause, String body, int part, int totalParts) {
        // A short context header is embedded together with the text ("contextual chunk header").
        // Without it, a chunk saying "The benefit is Rs 6000 per year" doesn't say WHICH scheme.
        String header = "Scheme: " + scheme.getNameEn()
                + " | Document: " + doc.title()
                + " | Clause " + clause.clauseId()
                + (clause.heading() == null || clause.heading().isBlank() ? "" : " - " + clause.heading());
        String content = header + "\n\n" + body;

        Map<String, Object> meta = new HashMap<>();
        meta.put(ChunkMetadata.SCHEME_CODE, scheme.getCode());
        meta.put(ChunkMetadata.SCHEME_NAME, scheme.getNameEn());
        meta.put(ChunkMetadata.DOCUMENT_KEY, doc.documentKey());
        meta.put(ChunkMetadata.DOCUMENT_TITLE, doc.title());
        meta.put(ChunkMetadata.LANGUAGE, language.name().toLowerCase());
        meta.put(ChunkMetadata.CLAUSE_ID, clause.clauseId());
        meta.put(ChunkMetadata.PART, part);
        meta.put(ChunkMetadata.TOTAL_PARTS, totalParts);
        meta.put(ChunkMetadata.BODY, body);
        if (clause.heading() != null) meta.put(ChunkMetadata.HEADING, clause.heading());
        if (clause.page() != null) meta.put(ChunkMetadata.PAGE, clause.page());
        if (doc.sourceUrl() != null) meta.put(ChunkMetadata.SOURCE_URL, doc.sourceUrl());

        // Deterministic id: re-ingesting the same clause part produces the same row id.
        String id = UUID.nameUUIDFromBytes((doc.documentKey() + "|" + clause.clauseId() + "|" + part)
                .getBytes(StandardCharsets.UTF_8)).toString();
        return new Document(id, content, meta);
    }

    private Scheme upsertScheme(SchemeInput in) {
        Scheme s = schemes.findByCode(in.code()).orElseGet(() -> new Scheme(in.code()));
        s.setNameEn(in.nameEn());
        s.setNameHi(in.nameHi());
        s.setNameMr(in.nameMr());
        s.setSummaryEn(in.summaryEn());
        s.setMinistry(in.ministry());
        s.setCategory(in.category());
        s.setState(in.state());
        s.setOfficialUrl(in.officialUrl());
        s.setMinAge(in.minAge());
        s.setMaxAge(in.maxAge());
        s.setMaxAnnualIncome(in.maxAnnualIncome());
        s.setAllowedGenders(upper(in.allowedGenders()));
        s.setAllowedOccupations(upper(in.allowedOccupations()));
        s.setAllowedStates(upper(in.allowedStates()));
        s.setRequiresVerification(Boolean.TRUE.equals(in.requiresVerification()));
        s.setVerificationNote(in.verificationNote());
        return schemes.save(s);
    }

    private static java.util.Set<String> upper(java.util.Set<String> in) {
        if (in == null) return java.util.Set.of();
        return in.stream().map(v -> v.trim().toUpperCase(java.util.Locale.ROOT).replace(' ', '_'))
                .collect(java.util.stream.Collectors.toSet());
    }
}
