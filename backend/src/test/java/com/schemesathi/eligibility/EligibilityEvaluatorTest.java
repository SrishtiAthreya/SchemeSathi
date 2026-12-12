package com.schemesathi.eligibility;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EligibilityEvaluatorTest {

    private final EligibilityEvaluator evaluator = new EligibilityEvaluator();

    /** Shaped like Majhi Ladki Bahin: women 21-65, Maharashtra, income up to 2.5 lakh. */
    private final EligibilityRules womenScheme = new EligibilityRules(21, 65, 250_000L,
            Set.of("FEMALE"), Set.of(), Set.of("MAHARASHTRA"), false, null);

    @Test
    void allRulesPass() {
        var o = evaluator.evaluate(womenScheme, new CitizenProfile(30, "female", null, "Maharashtra", 200_000L));
        assertThat(o.status()).isEqualTo(EligibilityStatus.LIKELY_ELIGIBLE);
        assertThat(o.reasons()).allMatch(EligibilityReason::passed);
    }

    @Test
    void oneFailureMeansNotEligible() {
        var o = evaluator.evaluate(womenScheme, new CitizenProfile(30, "FEMALE", null, "GUJARAT", 200_000L));
        assertThat(o.status()).isEqualTo(EligibilityStatus.NOT_ELIGIBLE);
        assertThat(o.reasons()).extracting(EligibilityReason::code).contains(EligibilityReason.Code.STATE_MISMATCH);
    }

    @Test
    void missingAnswerMeansNeedMoreInfo() {
        var o = evaluator.evaluate(womenScheme, new CitizenProfile(null, "FEMALE", null, "MAHARASHTRA", null));
        assertThat(o.status()).isEqualTo(EligibilityStatus.NEED_MORE_INFO);
        assertThat(o.reasons()).extracting(EligibilityReason::code)
                .contains(EligibilityReason.Code.AGE_MISSING, EligibilityReason.Code.INCOME_MISSING);
    }

    @Test
    void failureBeatsMissing() {
        var o = evaluator.evaluate(womenScheme, new CitizenProfile(70, "FEMALE", null, null, null));
        assertThat(o.status()).isEqualTo(EligibilityStatus.NOT_ELIGIBLE);
    }

    @Test
    void schemeNeedingVerificationIsNeverMoreThanNeedMoreInfo() {
        var rules = new EligibilityRules(null, null, null, Set.of(), Set.of("FARMER"), Set.of(), true,
                "Land records are verified by the state");
        var o = evaluator.evaluate(rules, new CitizenProfile(40, "MALE", "farmer", "BIHAR", 100_000L));
        assertThat(o.status()).isEqualTo(EligibilityStatus.NEED_MORE_INFO);
    }

    @Test
    void noRulesMeansLikelyEligible() {
        var rules = new EligibilityRules(null, null, null, null, null, null, false, null);
        assertThat(evaluator.evaluate(rules, new CitizenProfile(null, null, null, null, null)).status())
                .isEqualTo(EligibilityStatus.LIKELY_ELIGIBLE);
    }
}
