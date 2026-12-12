package com.schemesathi.rag;

import com.schemesathi.common.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * @param question   what the citizen typed
 * @param language   optional; if missing we detect it from the question
 * @param schemeCode optional; restrict retrieval to one scheme (e.g. when the user opened a scheme page)
 * @param history    optional; last few turns, so follow-ups like "what documents do I need?" work
 */
public record ChatRequest(
        @NotBlank @Size(max = 2000) String question,
        Language language,
        String schemeCode,
        List<ChatTurn> history
) {
}
