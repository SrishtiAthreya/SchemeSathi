package com.schemesathi.eligibility;

import com.schemesathi.eligibility.EligibilityReason.Code;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Deterministic, rule-based eligibility check.
 *
 * <p>Why not ask the LLM "am I eligible?" Because eligibility is a yes/no decision with
 * real consequences: a rule engine is predictable and testable. The LLM is used only to
 * explain clauses in natural language, with citations.</p>
 */
public class EligibilityEvaluator {

    public record Outcome(EligibilityStatus status, List<EligibilityReason> reasons) {
    }

    public Outcome evaluate(EligibilityRules rules, CitizenProfile p) {
        List<EligibilityReason> reasons = new ArrayList<>();
        boolean failed = false;
        boolean missing = false;

        // Age
        if (rules.minAge() != null || rules.maxAge() != null) {
            if (p.age() == null) {
                reasons.add(EligibilityReason.missing(Code.AGE_MISSING, "Age is needed for this scheme"));
                missing = true;
            } else if (rules.minAge() != null && p.age() < rules.minAge()) {
                reasons.add(EligibilityReason.fail(Code.AGE_TOO_LOW, "Minimum age is " + rules.minAge()));
                failed = true;
            } else if (rules.maxAge() != null && p.age() > rules.maxAge()) {
                reasons.add(EligibilityReason.fail(Code.AGE_TOO_HIGH, "Maximum age is " + rules.maxAge()));
                failed = true;
            } else {
                reasons.add(EligibilityReason.pass(Code.AGE_OK, "Age is within " + range(rules)));
            }
        }

        // Income
        if (rules.maxAnnualIncome() != null) {
            if (p.annualIncome() == null) {
                reasons.add(EligibilityReason.missing(Code.INCOME_MISSING, "Annual family income is needed"));
                missing = true;
            } else if (p.annualIncome() > rules.maxAnnualIncome()) {
                reasons.add(EligibilityReason.fail(Code.INCOME_TOO_HIGH,
                        "Family income must be at most ₹" + rules.maxAnnualIncome()));
                failed = true;
            } else {
                reasons.add(EligibilityReason.pass(Code.INCOME_OK,
                        "Family income is within ₹" + rules.maxAnnualIncome()));
            }
        }

        // Set-membership checks
        int[] flags = new int[2]; // [failed, missing]
        checkMembership(rules.allowedGenders(), p.gender(), Code.GENDER_OK, Code.GENDER_MISMATCH,
                Code.GENDER_MISSING, "gender", reasons, flags);
        checkMembership(rules.allowedOccupations(), p.occupation(), Code.OCCUPATION_OK, Code.OCCUPATION_MISMATCH,
                Code.OCCUPATION_MISSING, "occupation", reasons, flags);
        checkMembership(rules.allowedStates(), p.state(), Code.STATE_OK, Code.STATE_MISMATCH,
                Code.STATE_MISSING, "state", reasons, flags);
        failed |= flags[0] > 0;
        missing |= flags[1] > 0;

        if (rules.requiresVerification()) {
            String note = rules.verificationNote() == null
                    ? "Final eligibility is decided after document verification"
                    : rules.verificationNote();
            reasons.add(new EligibilityReason(Code.NEEDS_VERIFICATION, false, note));
            missing = true;
        }

        EligibilityStatus status = failed ? EligibilityStatus.NOT_ELIGIBLE
                : missing ? EligibilityStatus.NEED_MORE_INFO
                : EligibilityStatus.LIKELY_ELIGIBLE;
        return new Outcome(status, List.copyOf(reasons));
    }

    private static void checkMembership(Set<String> allowed, String value, Code ok, Code mismatch, Code absent,
                                        String label, List<EligibilityReason> reasons, int[] flags) {
        if (allowed.isEmpty()) {
            return;
        }
        if (value == null || value.isBlank()) {
            reasons.add(EligibilityReason.missing(absent, "Your " + label + " is needed"));
            flags[1]++;
            return;
        }
        String normalised = value.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
        if (allowed.contains(normalised)) {
            reasons.add(EligibilityReason.pass(ok, "Matches required " + label));
        } else {
            reasons.add(EligibilityReason.fail(mismatch, "Only for " + label + ": " + String.join(", ", allowed)));
            flags[0]++;
        }
    }

    private static String range(EligibilityRules r) {
        String lo = r.minAge() == null ? "any" : r.minAge().toString();
        String hi = r.maxAge() == null ? "any" : r.maxAge().toString();
        return lo + "–" + hi;
    }
}
