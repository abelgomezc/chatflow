package com.chatflow.message.dto;

import com.chatflow.message.entity.ConversationType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record ConversationResponse(
    Long id,
    ConversationType type,
    String name,
    String avatarUrl,
    String lastMessage,
    String lastMessageType,
    Long lastMessageSenderId,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime lastMessageAt,
    Long unreadCount,
    Long otherUserId,
    Boolean isOnline
) {
    public static ConversationResponse of(
        Long id,
        ConversationType type,
        String name,
        String avatarUrl,
        String lastMessage,
        String lastMessageType,
        Long lastMessageSenderId,
        LocalDateTime lastMessageAt,
        Long unreadCount,
        Long otherUserId,
        Boolean isOnline
    ) {
        return new ConversationResponse(
            id, type, name, avatarUrl, lastMessage, lastMessageType,
            lastMessageSenderId, lastMessageAt, unreadCount, otherUserId, isOnline
        );
    }
}
