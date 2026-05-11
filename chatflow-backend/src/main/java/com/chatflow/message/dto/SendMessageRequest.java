package com.chatflow.message.dto;

import com.chatflow.message.entity.MessageType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
    @NotNull(message = "El ID de conversacion es requerido")
    Long conversationId,

    @Size(max = 4000, message = "El mensaje no puede exceder 4000 caracteres")
    String content,

    MessageType type,

    String fileUrl,

    String fileName,

    Long fileSize,

    String mimeType,

    String thumbnailUrl,

    Integer audioDuration,

    Long replyToMessageId,

    String clientMessageId
) {
    public SendMessageRequest {
        if (type == null) {
            type = MessageType.TEXTO;
        }
    }
}
