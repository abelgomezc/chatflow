package com.chatflow.user.dto;

import jakarta.validation.constraints.Pattern;

public record UpdateSettingsRequest(
    @Pattern(regexp = "^(claro|oscuro|sistema)$", message = "El tema debe ser: claro, oscuro o sistema")
    String theme,

    @Pattern(regexp = "^(es|en)$", message = "El idioma debe ser: es o en")
    String language,

    Boolean notificationsEnabled,

    Boolean soundEnabled
) {}
