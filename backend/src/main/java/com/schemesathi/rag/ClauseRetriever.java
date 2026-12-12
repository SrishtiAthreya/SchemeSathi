package com.schemesathi.rag;

import com.schemesathi.config.AppProperties;
import com.schemesathi.ingestion.ChunkMetadata;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The "R" in RAG: finds the clauses most similar in meaning to the question.
 */
@Component
public class ClauseRetriever {

    private static final Pattern SAFE_CODE = Pattern.compile("[A-Z0-9_]{2,64}");

    private final VectorStore vectorStore;
    private final AppProperties.Rag cfg;

    public ClauseRetriever(VectorStore vectorStore, AppProperties props) {
        this.vectorStore = vectorStore;
        this.cfg = props.rag();
    }

    /**
     * Runs one similarity search per query (e.g. the original Hindi question AND its English
     * rewrite), merges the hits, keeps the best score per chunk, and numbers them [S1..Sn].
     */
    public List<RetrievedClause> retrieve(Collection<String> queries, String schemeCode) {
        Map<String, RetrievedClause> best = new LinkedHashMap<>();
        for (String q : queries) {
            if (q == null || q.isBlank()) continue;
            SearchRequest.Builder req = SearchRequest.builder()
                    .query(q)
                    .topK(cfg.topK())
                    .similarityThreshold(cfg.similarityThreshold());
            if (schemeCode != null && !schemeCode.isBlank()) {
                if (!SAFE_CODE.matcher(schemeCode).matches()) {
                    throw new IllegalArgumentException("Invalid scheme code");
                }
                // Metadata filter: only chunks whose metadata.schemeCode matches.
                req.filterExpression("schemeCode == '" + schemeCode + "'");
            }
            for (Document d : vectorStore.similaritySearch(req.build())) {
                RetrievedClause c = toClause(d);
                best.merge(c.chunkId(), c, (a, b) -> a.score() >= b.score() ? a : b);
            }
        }
        List<RetrievedClause> sorted = new ArrayList<>(best.values());
        sorted.sort(Comparator.comparingDouble(RetrievedClause::score).reversed());
        List<RetrievedClause> top = sorted.subList(0, Math.min(cfg.topK(), sorted.size()));

        List<RetrievedClause> numbered = new ArrayList<>(top.size());
        for (int i = 0; i < top.size(); i++) {
            numbered.add(top.get(i).withMarker(i + 1));
        }
        return numbered;
    }

    private static RetrievedClause toClause(Document d) {
        Map<String, Object> m = d.getMetadata();
        String body = str(m, ChunkMetadata.BODY);
        if (body == null) {
            // Fallback: strip the context header we prepended at ingestion time.
            String text = d.getText() == null ? "" : d.getText();
            int split = text.indexOf("\n\n");
            body = split >= 0 ? text.substring(split + 2) : text;
        }
        return new RetrievedClause(0, d.getId(),
                str(m, ChunkMetadata.SCHEME_CODE),
                str(m, ChunkMetadata.SCHEME_NAME),
                str(m, ChunkMetadata.DOCUMENT_TITLE),
                str(m, ChunkMetadata.CLAUSE_ID),
                str(m, ChunkMetadata.HEADING),
                integer(m.get(ChunkMetadata.PAGE)),
                str(m, ChunkMetadata.SOURCE_URL),
                str(m, ChunkMetadata.LANGUAGE),
                body,
                d.getScore() == null ? 0.0 : d.getScore(),
                integer(m.get(ChunkMetadata.PART)),
                integer(m.get(ChunkMetadata.TOTAL_PARTS)));
    }

    private static String str(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v == null ? null : v.toString();
    }

    private static Integer integer(Object v) {
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s && !s.isBlank()) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
