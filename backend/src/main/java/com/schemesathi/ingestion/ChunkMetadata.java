package com.schemesathi.ingestion;

/**
 * Keys used in the vector_store.metadata JSON. Keeping them in one place avoids typos
 * between the ingestion side (writer) and the RAG side (reader).
 */
public final class ChunkMetadata {
    public static final String SCHEME_CODE = "schemeCode";
    public static final String SCHEME_NAME = "schemeName";
    public static final String DOCUMENT_KEY = "documentKey";
    public static final String DOCUMENT_TITLE = "documentTitle";
    public static final String LANGUAGE = "language";
    public static final String SOURCE_URL = "sourceUrl";
    public static final String CLAUSE_ID = "clauseId";
    public static final String HEADING = "heading";
    public static final String PAGE = "page";
    public static final String PART = "part";
    public static final String TOTAL_PARTS = "totalParts";
    /** The clause text without the context header, shown to users as the citation excerpt. */
    public static final String BODY = "body";

    private ChunkMetadata() {
    }
}
