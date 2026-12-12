package com.schemesathi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

/**
 * Everything under {@code schemesathi.*} in application.yml.
 */
@ConfigurationProperties(prefix = "schemesathi")
public record AppProperties(
        String adminApiKey,
        @DefaultValue("http://localhost:5173") List<String> corsAllowedOrigins,
        @DefaultValue Rag rag
) {

    public record Rag(
            @DefaultValue("6") int topK,
            @DefaultValue("0.30") double similarityThreshold,
            @DefaultValue("1200") int maxChunkChars,
            @DefaultValue("1") int chunkOverlapSentences,
            @DefaultValue("true") boolean queryRewriteEnabled,
            @DefaultValue("4") int maxHistoryTurns
    ) {
    }
}
