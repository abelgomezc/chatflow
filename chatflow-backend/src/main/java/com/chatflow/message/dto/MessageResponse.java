package com.chatflow.message.dto;

import com.chatflow.message.entity.Message;
import com.chatflow.message.entity.MessageType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record MessageResponse(
    Long id,
    Long conversationId,
    Long senderId,
    String senderName,
    String senderAvatarUrl,
    String content,
    MessageType type,
    String fileUrl,
    String fileName,
    Long fileSize,
    String mimeType,
    String thumbnailUrl,
    Integer audioDuration,
    Long replyToMessageId,
    String clientMessageId,
    List<Long> readByUserIds,
    List<ReactionResponse> reactions,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt
) {
    public static MessageResponse fromEntity(Message message, String senderName, String senderAvatarUrl,
            List<Long> readByUserIds, List<ReactionResponse> reactions) {
        return new MessageResponse(
            message.getId(),
            message.getConversationId(),
            message.getSenderId(),
            senderName,
            senderAvatarUrl,
            message.getContent(),
            message.getType(),
            message.getFileUrl(),
            message.getFileName(),
            message.getFileSize(),
            message.getMimeType(),
            message.getThumbnailUrl(),
            message.getAudioDuration(),
            message.getReplyToMessageId(),
            message.getClientMessageId(),
            readByUserIds,
            reactions,
            message.getCreatedAt()
        );
    }

    public static MessageResponse fromEntity(Message message, String senderName, String senderAvatarUrl, List<Long> readByUserIds) {
        return fromEntity(message, senderName, senderAvatarUrl, readByUserIds, List.of());
    }

    public static MessageResponse simple(Message message) {
        return new MessageResponse(
            message.getId(),
            message.getConversationId(),
            message.getSenderId(),
            null,
            null,
            message.getContent(),
            message.getType(),
            message.getFileUrl(),
            message.getFileName(),
            message.getFileSize(),
            message.getMimeType(),
            message.getThumbnailUrl(),
            message.getAudioDuration(),
            message.getReplyToMessageId(),
            message.getClientMessageId(),
            List.of(),
            List.of(),
            message.getCreatedAt()
        );
    }
}
