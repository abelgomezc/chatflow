package com.chatflow.user.dto;

import com.chatflow.user.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String username,
    String email,
    String fullName,
    String bio,
    String avatarUrl,
    String statusMessage,
    String theme,
    String language,
    Boolean notificationsEnabled,
    Boolean soundEnabled,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime lastSeen,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getFullName(),
            user.getBio(),
            user.getAvatarUrl(),
            user.getStatusMessage(),
            user.getTheme(),
            user.getLanguage(),
            user.getNotificationsEnabled(),
            user.getSoundEnabled(),
            user.getLastSeen(),
            user.getCreatedAt()
        );
    }

    public static UserResponse publicProfile(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            null, // No exponer email en perfil publico
            user.getFullName(),
            user.getBio(),
            user.getAvatarUrl(),
            user.getStatusMessage(),
            null,
            null,
            null,
            null,
            user.getLastSeen(),
            user.getCreatedAt()
        );
    }
}
