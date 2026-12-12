package com.schemesathi.rag;

/**
 * One chunk returned by the vector search, plus the marker ([S1], [S2]...) it gets in the prompt.
 */
public record RetrievedClause(
        int marker,
        String chunkId,
        String schemeCode,
        String schemeName,
        String documentTitle,
        String clauseId,
        String heading,
        Integer page,
        String sourceUrl,
        String language,
        String body,
        double score,
        Integer part,
        Integer totalParts
) {
    public RetrievedClause withMarker(int newMarker) {
        return new RetrievedClause(newMarker, chunkId, schemeCode, schemeName, documentTitle, clauseId, heading,
                page, sourceUrl, language, body, score, part, totalParts);
    }
}
