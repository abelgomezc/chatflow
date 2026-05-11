package com.chatflow.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "El nombre de usuario es requerido")
    @Size(min = 3, max = 30, message = "El nombre de usuario debe tener entre 3 y 30 caracteres")
    @Pattern(regexp = "^[a-z0-9_]+$", message = "El nombre de usuario solo puede contener letras minusculas, numeros y guion bajo")
    String username,

    @NotBlank(message = "El correo es requerido")
    @Email(message = "El correo debe ser valido")
    String email,

    @NotBlank(message = "La contrasena es requerida")
    @Size(min = 8, message = "La contrasena debe tener al menos 8 caracteres")
    @Pattern(regexp = ".*[A-Z].*", message = "La contrasena debe contener al menos una mayuscula")
    @Pattern(regexp = ".*[0-9].*", message = "La contrasena debe contener al menos un numero")
    String password,

    @NotBlank(message = "El nombre completo es requerido")
    @Size(min = 2, max = 100, message = "El nombre completo debe tener entre 2 y 100 caracteres")
    String fullName
) {}
