package com.chatflow.message.dto;

import com.chatflow.message.entity.MessageReaction;

public record ReactionResponse(
    Long id,
    Long messageId,
    Long userId,
    String username,
    String emoji
) {
    public static ReactionResponse fromEntity(MessageReaction reaction, String username) {
        return new ReactionResponse(
            reaction.getId(),
            reaction.getMessageId(),
            reaction.getUserId(),
            username,
            reaction.getEmoji()
        );
    }
}
