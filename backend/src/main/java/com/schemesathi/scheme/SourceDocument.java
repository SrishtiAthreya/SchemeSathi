package com.schemesathi.scheme;

import com.schemesathi.common.Language;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/** Book-keeping row for one ingested PDF / text document. Its chunks live in vector_store. */
@Entity
@Table(name = "source_document")
public class SourceDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_key", nullable = false, unique = true, length = 128)
    private String documentKey;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scheme_id")
    private Scheme scheme;

    @Column(nullable = false, length = 512)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private Language language;

    @Column(name = "source_url", length = 1024)
    private String sourceUrl;

    @Column(name = "clause_count", nullable = false)
    private int clauseCount;

    @Column(name = "chunk_count", nullable = false)
    private int chunkCount;

    @Column(name = "ingested_at", nullable = false)
    private OffsetDateTime ingestedAt;

    protected SourceDocument() {
    }

    public SourceDocument(String documentKey, Scheme scheme) {
        this.documentKey = documentKey;
        this.scheme = scheme;
    }

    public void update(String title, Language language, String sourceUrl, int clauseCount, int chunkCount) {
        this.title = title;
        this.language = language;
        this.sourceUrl = sourceUrl;
        this.clauseCount = clauseCount;
        this.chunkCount = chunkCount;
        this.ingestedAt = OffsetDateTime.now();
    }

    public void setScheme(Scheme scheme) { this.scheme = scheme; }
    public Long getId() { return id; }
    public String getDocumentKey() { return documentKey; }
    public Scheme getScheme() { return scheme; }
    public String getTitle() { return title; }
    public Language getLanguage() { return language; }
    public String getSourceUrl() { return sourceUrl; }
    public int getClauseCount() { return clauseCount; }
    public int getChunkCount() { return chunkCount; }
    public OffsetDateTime getIngestedAt() { return ingestedAt; }
}
