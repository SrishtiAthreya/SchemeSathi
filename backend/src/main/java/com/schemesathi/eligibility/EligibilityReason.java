package com.schemesathi.eligibility;

/**
 * One explanation line. {@code code} is stable (the frontend translates it),
 * {@code detail} is an English fallback.
 */
public record EligibilityReason(Code code, boolean passed, String detail) {

    public enum Code {
        AGE_OK, AGE_TOO_LOW, AGE_TOO_HIGH, AGE_MISSING,
        INCOME_OK, INCOME_TOO_HIGH, INCOME_MISSING,
        GENDER_OK, GENDER_MISMATCH, GENDER_MISSING,
        OCCUPATION_OK, OCCUPATION_MISMATCH, OCCUPATION_MISSING,
        STATE_OK, STATE_MISMATCH, STATE_MISSING,
        NEEDS_VERIFICATION
    }

    static EligibilityReason pass(Code code, String detail) {
        return new EligibilityReason(code, true, detail);
    }

    static EligibilityReason fail(Code code, String detail) {
        return new EligibilityReason(code, false, detail);
    }

    static EligibilityReason missing(Code code, String detail) {
        return new EligibilityReason(code, false, detail);
    }
}
