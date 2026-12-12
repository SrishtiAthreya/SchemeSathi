package com.schemesathi.eligibility;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/eligibility")
public class EligibilityController {

    private final EligibilityService service;

    public EligibilityController(EligibilityService service) {
        this.service = service;
    }

    @PostMapping
    public List<EligibilityMatch> match(@RequestBody CitizenProfile profile,
                                        @RequestParam(defaultValue = "false") boolean includeIneligible) {
        return service.match(profile, includeIneligible);
    }
}
