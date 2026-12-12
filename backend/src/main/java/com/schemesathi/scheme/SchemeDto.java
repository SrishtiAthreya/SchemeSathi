package com.schemesathi.scheme;

import java.util.List;
import java.util.Set;

/** What the API returns for a scheme. */
public record SchemeDto(
        String code,
        String nameEn,
        String nameHi,
        String nameMr,
        String summaryEn,
        String ministry,
        String category,
        String state,
        String officialUrl,
        Integer minAge,
        Integer maxAge,
        Long maxAnnualIncome,
        Set<String> allowedGenders,
        Set<String> allowedOccupations,
        Set<String> allowedStates,
        boolean requiresVerification,
        List<DocumentDto> documents
) {

    public record DocumentDto(String documentKey, String title, String language, String sourceUrl,
                              int clauseCount, int chunkCount) {
    }

    public static SchemeDto from(Scheme s, List<SourceDocument> docs) {
        return new SchemeDto(s.getCode(), s.getNameEn(), s.getNameHi(), s.getNameMr(), s.getSummaryEn(),
                s.getMinistry(), s.getCategory(), s.getState(), s.getOfficialUrl(),
                s.getMinAge(), s.getMaxAge(), s.getMaxAnnualIncome(),
                s.getAllowedGenders(), s.getAllowedOccupations(), s.getAllowedStates(),
                s.isRequiresVerification(),
                docs.stream().map(d -> new DocumentDto(d.getDocumentKey(), d.getTitle(),
                        d.getLanguage().name().toLowerCase(), d.getSourceUrl(),
                        d.getClauseCount(), d.getChunkCount())).toList());
    }
}
