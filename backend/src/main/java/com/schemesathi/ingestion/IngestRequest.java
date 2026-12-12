package com.schemesathi.ingestion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.Set;

/**
 * Payload sent by the Python ingestion pipeline: one scheme, one document, its clauses.
 * Re-sending the same documentKey replaces the previous version of that document.
 */
public record IngestRequest(
        @NotNull @Valid SchemeInput scheme,
        @NotNull @Valid DocumentInput document,
        @NotEmpty List<@Valid ClauseInput> clauses
) {

    public record SchemeInput(
            @NotBlank @Pattern(regexp = "[A-Z0-9_]{2,64}") String code,
            @NotBlank String nameEn,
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
            Boolean requiresVerification,
            String verificationNote
    ) {
    }

    public record DocumentInput(
            @NotBlank @Pattern(regexp = "[a-z0-9_\\-]{2,128}") String documentKey,
            @NotBlank String title,
            @NotBlank @Pattern(regexp = "en|hi|mr") String language,
            String sourceUrl
    ) {
    }

    /**
     * @param clauseId the number printed in the PDF, e.g. "4.2" or "Annexure-I"
     * @param heading  the clause title if any, e.g. "Exclusion criteria"
     * @param page     1-based page where the clause starts
     */
    public record ClauseInput(
            @NotBlank String clauseId,
            String heading,
            Integer page,
            @NotBlank String text
    ) {
    }
}
