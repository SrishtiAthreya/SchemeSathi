package com.schemesathi.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Turns "माझ्या आईला लाडकी बहीण योजनेचे पैसे मिळतील का?" into
 * "Majhi Ladki Bahin eligibility mother" before searching.
 *
 * <p>Two reasons: (1) most scheme PDFs are in English, and same-language search is more
 * reliable than cross-language search; (2) follow-up questions ("and the documents?") need
 * the earlier conversation folded in to be searchable on their own.</p>
 */
@Component
public class QueryRewriter {

    private static final Logger log = LoggerFactory.getLogger(QueryRewriter.class);

    private final ChatClient chatClient;

    public QueryRewriter(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String rewrite(String question, List<ChatTurn> history) {
        StringBuilder user = new StringBuilder();
        if (history != null && !history.isEmpty()) {
            user.append("Conversation:\n");
            history.forEach(t -> user.append(t.role()).append(": ").append(t.content()).append('\n'));
            user.append('\n');
        }
        user.append("Question: ").append(question);
        try {
            String q = chatClient.prompt()
                    .system(PromptFactory.rewriteSystemPrompt())
                    .user(user.toString())
                    .call()
                    .content();
            return q == null || q.isBlank() ? question : q.strip().replaceAll("^\"|\"$", "");
        } catch (RuntimeException e) {
            // Retrieval still works with the original question, so never fail the request here.
            log.warn("Query rewrite failed, using original question: {}", e.getMessage());
            return question;
        }
    }
}
