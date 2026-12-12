package com.schemesathi.config;

import com.schemesathi.ingestion.ClauseChunker;
import com.schemesathi.rag.CitationExtractor;
import com.schemesathi.rag.LanguageDetector;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    /** One shared ChatClient; model/temperature come from spring.ai.openai.chat.options.* */
    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    ClauseChunker clauseChunker(AppProperties props) {
        return new ClauseChunker(props.rag().maxChunkChars(), props.rag().chunkOverlapSentences());
    }

    @Bean
    LanguageDetector languageDetector() {
        return new LanguageDetector();
    }

    @Bean
    CitationExtractor citationExtractor() {
        return new CitationExtractor();
    }
}
