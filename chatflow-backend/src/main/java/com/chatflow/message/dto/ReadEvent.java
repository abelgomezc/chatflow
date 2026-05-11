package com.chatflow.message.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record ReadEvent(
    Long conversationId,
    Long userId,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime readAt
) {
    public static ReadEvent of(Long conversationId, Long userId) {
        return new ReadEvent(conversationId, userId, LocalDateTime.now());
    }
}
