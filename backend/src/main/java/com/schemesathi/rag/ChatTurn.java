package com.schemesathi.rag;

/** A previous message in the conversation. role = "user" or "assistant". */
public record ChatTurn(String role, String content) {
}
