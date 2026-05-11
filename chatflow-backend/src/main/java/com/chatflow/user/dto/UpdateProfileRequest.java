package com.chatflow.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(min = 2, max = 100, message = "El nombre completo debe tener entre 2 y 100 caracteres")
    String fullName,

    @Size(max = 200, message = "La biografia no puede exceder 200 caracteres")
    String bio,

    @Size(max = 100, message = "El mensaje de estado no puede exceder 100 caracteres")
    String statusMessage
) {}
