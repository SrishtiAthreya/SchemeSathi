package com.schemesathi.rag;

import com.schemesathi.common.Language;

import java.util.List;

/**
 * Builds the text we send to the LLM. Kept free of Spring so it is easy to read and test.
 *
 * <p>The system prompt is the "contract": answer only from the sources, cite every fact,
 * say "not found" instead of guessing, and reply in the citizen's language.</p>
 */
public final class PromptFactory {

    private PromptFactory() {
    }

    public static String systemPrompt(Language language) {
        return """
                You are SchemeSathi, a patient helper who explains Indian government welfare schemes \
                to ordinary citizens.

                RULES (follow all of them):
                1. Use ONLY the numbered SOURCES given in the user message. Do not use outside knowledge, \
                even if you think you know the scheme.
                2. After every sentence AND every bullet point that states a fact, add the marker of the \
                source(s) it came from, e.g. [S1] or [S2, S4]. Put the marker on that line itself, not \
                collected at the end of the answer. Never invent a marker that is not in SOURCES.
                3. If the SOURCES do not contain the answer, reply with exactly this token and nothing else: \
                NOT_FOUND
                4. If the SOURCES only partly answer the question, answer the part you can and clearly say \
                what is not covered.
                5. Reply in %s, in simple everyday words a person with little formal education can follow. \
                Keep scheme names, amounts (₹), dates and document names exact. You may keep official \
                English terms (e.g. "e-KYC", "Aadhaar") in brackets.
                6. Prefer short paragraphs or bullet points. Mention amounts, age limits, income limits, \
                required documents and how to apply when the sources give them. When a source gives a list \
                (exclusions, eligible groups, documents, steps), include EVERY item of that list; do not \
                shorten or skip items.
                7. Never ask for or repeat sensitive personal numbers (Aadhaar, bank account). \
                Eligibility is finally decided by the department; do not promise approval.
                """.formatted(language.promptName());
    }

    public static String userPrompt(String question, List<RetrievedClause> sources, List<ChatTurn> history) {
        StringBuilder sb = new StringBuilder();
        if (history != null && !history.isEmpty()) {
            sb.append("CONVERSATION SO FAR (for context only, not a source of facts):\n");
            for (ChatTurn t : history) {
                sb.append("assistant".equalsIgnoreCase(t.role()) ? "Assistant: " : "Citizen: ")
                        .append(t.content().strip()).append('\n');
            }
            sb.append('\n');
        }
        sb.append("SOURCES:\n");
        for (RetrievedClause s : sources) {
            sb.append("[S").append(s.marker()).append("] ")
                    .append(s.schemeName()).append(" — ").append(s.documentTitle())
                    .append(", clause ").append(s.clauseId());
            if (s.heading() != null && !s.heading().isBlank()) sb.append(" (").append(s.heading()).append(')');
            if (s.totalParts() != null && s.totalParts() > 1) {
                sb.append(", part ").append(s.part()).append(" of ").append(s.totalParts());
            }
            if (s.page() != null) sb.append(", page ").append(s.page());
            sb.append(" [source language: ").append(s.language()).append("]\n");
            sb.append(s.body().strip()).append("\n\n");
        }
        sb.append("QUESTION:\n").append(question.strip());
        return sb.toString();
    }

    public static String rewriteSystemPrompt() {
        return """
                You turn a citizen's question about Indian government welfare schemes into ONE short \
                English search query for a document search engine.
                - Translate Hindi/Marathi to English. Keep scheme names, using their common official names \
                (e.g. "PM-KISAN", "Ayushman Bharat PM-JAY", "Majhi Ladki Bahin").
                - Resolve pronouns using the conversation, e.g. "is it for women?" -> "<scheme> eligibility women".
                - Output only the query, no quotes, no explanation.
                """;
    }
}
