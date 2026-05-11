package com.chatflow.message.controller;

import com.chatflow.message.dto.ConversationResponse;
import com.chatflow.message.service.ConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    public ResponseEntity<List<ConversationResponse>> getConversations(
            @AuthenticationPrincipal Long userId
    ) {
        log.debug("Getting conversations for user: {}", userId);
        return ResponseEntity.ok(conversationService.getUserConversations(userId));
    }

    @PostMapping("/direct/{otherUserId}")
    public ResponseEntity<ConversationResponse> getOrCreateDirectConversation(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long otherUserId
    ) {
        log.info("Getting or creating direct conversation between {} and {}", userId, otherUserId);
        return ResponseEntity.ok(conversationService.getOrCreateDirectConversation(userId, otherUserId));
    }
}
