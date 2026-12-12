package com.schemesathi.rag;

import com.schemesathi.common.Language;

import java.util.List;

/**
 * @param grounded    true when the answer is backed by at least one cited clause
 * @param searchQuery the query actually used for retrieval (handy for debugging)
 */
public record ChatResponse(
        String answer,
        Language language,
        boolean grounded,
        List<Citation> citations,
        String disclaimer,
        String searchQuery
) {

    public record Citation(
            int marker,
            String schemeCode,
            String schemeName,
            String documentTitle,
            String clauseId,
            String heading,
            Integer page,
            String sourceUrl,
            String sourceLanguage,
            String excerpt,
            double score,
            Integer part,
            Integer totalParts
    ) {
        static Citation from(RetrievedClause c) {
            return new Citation(c.marker(), c.schemeCode(), c.schemeName(), c.documentTitle(), c.clauseId(),
                    c.heading(), c.page(), c.sourceUrl(), c.language(), c.body(), c.score(),
                    c.part(), c.totalParts());
        }
    }
}
