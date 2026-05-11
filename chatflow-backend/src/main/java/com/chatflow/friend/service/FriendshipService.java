package com.chatflow.friend.service;

import com.chatflow.friend.dto.FriendRequestResponse;
import com.chatflow.friend.dto.FriendResponse;

import java.util.List;

public interface FriendshipService {

    void sendFriendRequest(Long senderId, Long receiverId);

    void acceptFriendRequest(Long userId, Long requesterId);

    void declineFriendRequest(Long userId, Long requesterId);

    void removeFriend(Long userId, Long friendId);

    void blockUser(Long userId, Long userToBlockId);

    void unblockUser(Long userId, Long userToUnblockId);

    List<FriendResponse> getFriends(Long userId);

    List<FriendRequestResponse> getPendingRequestsReceived(Long userId);

    List<FriendRequestResponse> getPendingRequestsSent(Long userId);

    boolean areFriends(Long userA, Long userB);

    boolean isBlocked(Long userA, Long userB);
}
