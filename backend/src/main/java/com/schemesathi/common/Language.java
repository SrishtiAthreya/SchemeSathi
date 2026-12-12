package com.schemesathi.common;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/** The three languages SchemeSathi answers in. */
public enum Language {
    EN("English"),
    HI("Hindi (हिन्दी)"),
    MR("Marathi (मराठी)");

    private final String promptName;

    Language(String promptName) {
        this.promptName = promptName;
    }

    /** How the language is named inside the LLM prompt. */
    public String promptName() {
        return promptName;
    }

    /** Accepts "en", "EN", "hi", "mr" etc. from JSON. */
    @JsonCreator
    public static Language fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        return Language.valueOf(code.trim().toUpperCase(Locale.ROOT));
    }
}
