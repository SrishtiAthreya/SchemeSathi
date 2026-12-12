package com.schemesathi.eligibility;

import java.util.Set;

/**
 * Machine-checkable eligibility conditions of a scheme.
 * A null / empty field means "no restriction on that attribute".
 */
public record EligibilityRules(
        Integer minAge,
        Integer maxAge,
        Long maxAnnualIncome,
        Set<String> allowedGenders,
        Set<String> allowedOccupations,
        Set<String> allowedStates,
        boolean requiresVerification,
        String verificationNote
) {
    public EligibilityRules {
        allowedGenders = allowedGenders == null ? Set.of() : allowedGenders;
        allowedOccupations = allowedOccupations == null ? Set.of() : allowedOccupations;
        allowedStates = allowedStates == null ? Set.of() : allowedStates;
    }
}
