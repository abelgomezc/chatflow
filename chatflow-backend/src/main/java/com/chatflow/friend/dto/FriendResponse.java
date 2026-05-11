package com.chatflow.friend.dto;

import com.chatflow.user.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record FriendResponse(
    Long id,
    String username,
    String fullName,
    String avatarUrl,
    String statusMessage,
    Boolean isOnline,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime lastSeen
) {
    public static FriendResponse fromEntity(User user, boolean isOnline) {
        return new FriendResponse(
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getAvatarUrl(),
            user.getStatusMessage(),
            isOnline,
            user.getLastSeen()
        );
    }
}
