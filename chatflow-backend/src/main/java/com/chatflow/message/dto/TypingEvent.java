package com.chatflow.message.dto;

public record TypingEvent(
    Long conversationId,
    Long userId,
    String username,
    Boolean isTyping
) {
    public static TypingEvent of(Long conversationId, Long userId, String username, Boolean isTyping) {
        return new TypingEvent(conversationId, userId, username, isTyping);
    }
}
