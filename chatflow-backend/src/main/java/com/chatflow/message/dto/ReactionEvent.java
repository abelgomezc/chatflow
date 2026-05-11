package com.chatflow.message.dto;

public record ReactionEvent(
    Long messageId,
    Long conversationId,
    Long userId,
    String username,
    String emoji,
    boolean added
) {
    public static ReactionEvent added(Long messageId, Long conversationId, Long userId, String username, String emoji) {
        return new ReactionEvent(messageId, conversationId, userId, username, emoji, true);
    }

    public static ReactionEvent removed(Long messageId, Long conversationId, Long userId, String username, String emoji) {
        return new ReactionEvent(messageId, conversationId, userId, username, emoji, false);
    }
}
