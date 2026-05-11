package com.chatflow.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AddReactionRequest(
    @NotNull(message = "El ID del mensaje es requerido")
    Long messageId,

    @NotBlank(message = "El emoji es requerido")
    @Size(max = 10, message = "El emoji no puede exceder 10 caracteres")
    String emoji
) {}
