package com.chatflow.user.dto;

import com.chatflow.user.entity.User;

public record UserSearchResult(
    Long id,
    String username,
    String fullName,
    String avatarUrl,
    String statusMessage
) {
    public static UserSearchResult fromEntity(User user) {
        return new UserSearchResult(
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getAvatarUrl(),
            user.getStatusMessage()
        );
    }
}
