package com.schemesathi.eligibility;

public enum EligibilityStatus {
    /** Every rule we can check passes. Still "likely", because final approval is by the department. */
    LIKELY_ELIGIBLE,
    /** Nothing failed, but some answer is missing or the scheme needs document verification. */
    NEED_MORE_INFO,
    /** At least one rule clearly fails. */
    NOT_ELIGIBLE
}
