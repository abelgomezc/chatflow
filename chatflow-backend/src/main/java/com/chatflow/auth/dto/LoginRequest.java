package com.chatflow.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "El nombre de usuario o correo es requerido")
    String usernameOrEmail,

    @NotBlank(message = "La contrasena es requerida")
    String password
) {}
