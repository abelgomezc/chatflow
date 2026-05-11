package com.chatflow.friend.controller;

import com.chatflow.friend.dto.FriendRequestResponse;
import com.chatflow.friend.dto.FriendResponse;
import com.chatflow.friend.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/friends")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @GetMapping
    public ResponseEntity<List<FriendResponse>> getFriends(@AuthenticationPrincipal Long userId) {
        log.debug("Getting friends for user: {}", userId);
        return ResponseEntity.ok(friendshipService.getFriends(userId));
    }

    @GetMapping("/requests/pending")
    public ResponseEntity<List<FriendRequestResponse>> getPendingRequestsReceived(
            @AuthenticationPrincipal Long userId
    ) {
        log.debug("Getting pending requests received for user: {}", userId);
        return ResponseEntity.ok(friendshipService.getPendingRequestsReceived(userId));
    }

    @GetMapping("/requests/sent")
    public ResponseEntity<List<FriendRequestResponse>> getPendingRequestsSent(
            @AuthenticationPrincipal Long userId
    ) {
        log.debug("Getting pending requests sent for user: {}", userId);
        return ResponseEntity.ok(friendshipService.getPendingRequestsSent(userId));
    }

    @PostMapping("/request/{targetUserId}")
    public ResponseEntity<Void> sendFriendRequest(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long targetUserId
    ) {
        log.info("User {} sending friend request to {}", userId, targetUserId);
        friendshipService.sendFriendRequest(userId, targetUserId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/accept/{requesterId}")
    public ResponseEntity<Void> acceptFriendRequest(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long requesterId
    ) {
        log.info("User {} accepting friend request from {}", userId, requesterId);
        friendshipService.acceptFriendRequest(userId, requesterId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/decline/{requesterId}")
    public ResponseEntity<Void> declineFriendRequest(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long requesterId
    ) {
        log.info("User {} declining friend request from {}", userId, requesterId);
        friendshipService.declineFriendRequest(userId, requesterId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{friendId}")
    public ResponseEntity<Void> removeFriend(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long friendId
    ) {
        log.info("User {} removing friend {}", userId, friendId);
        friendshipService.removeFriend(userId, friendId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/block/{userToBlockId}")
    public ResponseEntity<Void> blockUser(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long userToBlockId
    ) {
        log.info("User {} blocking user {}", userId, userToBlockId);
        friendshipService.blockUser(userId, userToBlockId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/block/{userToUnblockId}")
    public ResponseEntity<Void> unblockUser(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long userToUnblockId
    ) {
        log.info("User {} unblocking user {}", userId, userToUnblockId);
        friendshipService.unblockUser(userId, userToUnblockId);
        return ResponseEntity.noContent().build();
    }
}
