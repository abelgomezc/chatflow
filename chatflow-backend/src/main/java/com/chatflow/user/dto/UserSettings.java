package com.chatflow.user.dto;

import com.chatflow.user.entity.User;

public record UserSettings(
    String theme,
    String language,
    Boolean notificationsEnabled,
    Boolean soundEnabled
) {
    public static UserSettings fromEntity(User user) {
        return new UserSettings(
            user.getTheme(),
            user.getLanguage(),
            user.getNotificationsEnabled(),
            user.getSoundEnabled()
        );
    }
}
