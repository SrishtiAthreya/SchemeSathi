package com.schemesathi.ingestion;

public record IngestResponse(String schemeCode, String documentKey, int clauses, int chunks, int replacedChunks) {
}
