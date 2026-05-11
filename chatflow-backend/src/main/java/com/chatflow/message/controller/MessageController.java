package com.chatflow.message.controller;

import com.chatflow.message.dto.MessageResponse;
import com.chatflow.message.dto.ReactionResponse;
import com.chatflow.message.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long conversationId,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "30") int limit
    ) {
        log.debug("Getting messages for conversation {} by user {}, cursor: {}", conversationId, userId, cursor);
        return ResponseEntity.ok(messageService.getMessages(conversationId, userId, cursor, limit));
    }

    @PostMapping("/conversations/{conversationId}/read")
    public ResponseEntity<Void> markAsRead(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long conversationId
    ) {
        log.info("Marking conversation {} as read by user {}", conversationId, userId);
        messageService.markAsRead(conversationId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long messageId,
            @RequestParam(defaultValue = "false") boolean forAll
    ) {
        log.info("Deleting message {} by user {}, forAll: {}", messageId, userId, forAll);
        messageService.deleteMessage(messageId, userId, forAll);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/messages/{messageId}/reactions")
    public ResponseEntity<ReactionResponse> addReaction(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long messageId,
            @RequestParam String emoji
    ) {
        log.info("User {} adding reaction {} to message {}", userId, emoji, messageId);
        return ResponseEntity.ok(messageService.addReaction(messageId, userId, emoji));
    }

    @DeleteMapping("/messages/{messageId}/reactions")
    public ResponseEntity<Void> removeReaction(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long messageId,
            @RequestParam String emoji
    ) {
        log.info("User {} removing reaction {} from message {}", userId, emoji, messageId);
        messageService.removeReaction(messageId, userId, emoji);
        return ResponseEntity.noContent().build();
    }
}
