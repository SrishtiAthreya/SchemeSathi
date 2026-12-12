package com.schemesathi.rag;

import com.schemesathi.common.Language;
import com.schemesathi.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The whole question-answering pipeline, step by step:
 *
 * <pre>
 *  question ─► detect language ─► rewrite to English search query
 *           ─► vector search (original + rewrite) ─► top-k clauses [S1..Sn]
 *           ─► prompt = rules + sources + question ─► LLM
 *           ─► validate [S#] markers ─► answer + clause-level citations
 * </pre>
 */
@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);
    private static final String NOT_FOUND_TOKEN = "NOT_FOUND";

    private final ChatClient chatClient;
    private final ClauseRetriever retriever;
    private final QueryRewriter rewriter;
    private final LanguageDetector languageDetector;
    private final CitationExtractor citationExtractor;
    private final AppProperties.Rag cfg;

    public RagService(ChatClient chatClient, ClauseRetriever retriever, QueryRewriter rewriter,
                      LanguageDetector languageDetector, CitationExtractor citationExtractor, AppProperties props) {
        this.chatClient = chatClient;
        this.retriever = retriever;
        this.rewriter = rewriter;
        this.languageDetector = languageDetector;
        this.citationExtractor = citationExtractor;
        this.cfg = props.rag();
    }

    public ChatResponse ask(ChatRequest request) {
        String question = request.question().strip();
        Language language = request.language() != null ? request.language() : languageDetector.detect(question);
        List<ChatTurn> history = trimHistory(request.history());

        // 1. Build search queries.
        Set<String> queries = new LinkedHashSet<>();
        queries.add(question);
        String searchQuery = question;
        if (cfg.queryRewriteEnabled() && (language != Language.EN || !history.isEmpty())) {
            searchQuery = rewriter.rewrite(question, history);
            queries.add(searchQuery);
        }

        // 2. Retrieve.
        List<RetrievedClause> sources = retriever.retrieve(queries, request.schemeCode());
        log.debug("q='{}' lang={} search='{}' -> {} sources", question, language, searchQuery, sources.size());
        if (sources.isEmpty()) {
            return notFound(language, searchQuery);
        }

        // 3. Generate.
        String raw = chatClient.prompt()
                .system(PromptFactory.systemPrompt(language))
                .user(PromptFactory.userPrompt(question, sources, history))
                .call()
                .content();
        if (raw == null || raw.strip().equals(NOT_FOUND_TOKEN) || raw.strip().startsWith(NOT_FOUND_TOKEN)) {
            return notFound(language, searchQuery);
        }

        // 4. Keep only real citations, return them in the order they were used.
        CitationExtractor.Result extracted = citationExtractor.extract(raw, sources.size());
        Map<Integer, RetrievedClause> byMarker = sources.stream()
                .collect(Collectors.toMap(RetrievedClause::marker, Function.identity()));
        List<ChatResponse.Citation> citations = extracted.usedSources().stream()
                .map(byMarker::get)
                .map(ChatResponse.Citation::from)
                .toList();

        return new ChatResponse(extracted.answer(), language, !citations.isEmpty(), citations,
                LocalizedMessages.disclaimer(language), searchQuery);
    }

    private List<ChatTurn> trimHistory(List<ChatTurn> history) {
        if (history == null || history.isEmpty()) return List.of();
        int keep = cfg.maxHistoryTurns() * 2; // user + assistant per turn
        List<ChatTurn> clean = history.stream()
                .filter(t -> t != null && t.content() != null && !t.content().isBlank())
                .toList();
        return clean.subList(Math.max(0, clean.size() - keep), clean.size());
    }

    private static ChatResponse notFound(Language language, String searchQuery) {
        return new ChatResponse(LocalizedMessages.notFound(language), language, false, List.of(),
                LocalizedMessages.disclaimer(language), searchQuery);
    }
}
