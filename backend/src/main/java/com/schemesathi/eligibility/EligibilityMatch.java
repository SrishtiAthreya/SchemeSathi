package com.schemesathi.eligibility;

import java.util.List;

public record EligibilityMatch(
        String schemeCode,
        String schemeName,
        String nameHi,
        String nameMr,
        String summaryEn,
        String officialUrl,
        EligibilityStatus status,
        List<EligibilityReason> reasons
) {
}
