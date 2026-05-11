package com.chatflow.friend.dto;

import com.chatflow.friend.entity.Friendship;
import com.chatflow.user.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record FriendRequestResponse(
    Long friendshipId,
    Long userId,
    String username,
    String fullName,
    String avatarUrl,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime requestedAt
) {
    public static FriendRequestResponse fromEntities(Friendship friendship, User user) {
        return new FriendRequestResponse(
            friendship.getId(),
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getAvatarUrl(),
            friendship.getCreatedAt()
        );
    }
}
