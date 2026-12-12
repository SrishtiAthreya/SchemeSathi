package com.schemesathi.eligibility;

import com.schemesathi.scheme.Scheme;
import com.schemesathi.scheme.SchemeService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class EligibilityService {

    private final SchemeService schemes;
    private final EligibilityEvaluator evaluator = new EligibilityEvaluator();

    public EligibilityService(SchemeService schemes) {
        this.schemes = schemes;
    }

    public List<EligibilityMatch> match(CitizenProfile profile, boolean includeIneligible) {
        return schemes.findAllEntities().stream()
                .map(s -> toMatch(s, evaluator.evaluate(s.eligibilityRules(), profile)))
                .filter(m -> includeIneligible || m.status() != EligibilityStatus.NOT_ELIGIBLE)
                .sorted(Comparator.comparing(EligibilityMatch::status).thenComparing(EligibilityMatch::schemeName))
                .toList();
    }

    private static EligibilityMatch toMatch(Scheme s, EligibilityEvaluator.Outcome o) {
        return new EligibilityMatch(s.getCode(), s.getNameEn(), s.getNameHi(), s.getNameMr(), s.getSummaryEn(),
                s.getOfficialUrl(), o.status(), o.reasons());
    }
}
