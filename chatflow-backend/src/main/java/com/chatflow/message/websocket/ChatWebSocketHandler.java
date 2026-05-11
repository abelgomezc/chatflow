package com.chatflow.message.websocket;

import com.chatflow.message.dto.AddReactionRequest;
import com.chatflow.message.dto.MessageResponse;
import com.chatflow.message.dto.ReactionEvent;
import com.chatflow.message.dto.ReactionResponse;
import com.chatflow.message.dto.ReadEvent;
import com.chatflow.message.dto.SendMessageRequest;
import com.chatflow.message.dto.TypingEvent;
import com.chatflow.message.service.ConversationService;
import com.chatflow.message.service.MessageService;
import com.chatflow.presence.service.PresenceService;
import com.chatflow.websocket.interceptor.StompPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWebSocketHandler {

    private final MessageService messageService;
    private final ConversationService conversationService;
    private final PresenceService presenceService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageRequest request, Principal principal) {
        StompPrincipal stompPrincipal = (StompPrincipal) principal;
        Long senderId = stompPrincipal.getUserId();

        log.info("WebSocket message from user {} to conversation {}", senderId, request.conversationId());

        try {
            // Guardar mensaje
            MessageResponse response = messageService.sendMessage(senderId, request);

            // Enviar a todos los participantes de la conversacion
            String destination = "/topic/conversation/" + request.conversationId();
            messagingTemplate.convertAndSend(destination, response);

            // Notificar a los otros participantes via su cola personal
            List<Long> otherParticipants = conversationService.getOtherParticipantIds(
                request.conversationId(), senderId
            );

            for (Long participantId : otherParticipants) {
                messagingTemplate.convertAndSendToUser(
                    participantId.toString(),
                    "/queue/messages",
                    response
                );
            }

            log.debug("Message sent to conversation {} and {} participants",
                request.conversationId(), otherParticipants.size());

        } catch (Exception e) {
            log.error("Error sending message: {}", e.getMessage());
            // Enviar error al remitente
            messagingTemplate.convertAndSendToUser(
                senderId.toString(),
                "/queue/errors",
                java.util.Map.of("error", e.getMessage(), "conversationId", request.conversationId())
            );
        }
    }

    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload TypingEvent event, Principal principal) {
        StompPrincipal stompPrincipal = (StompPrincipal) principal;
        Long userId = stompPrincipal.getUserId();
        String username = stompPrincipal.getUsername();

        log.trace("Typing event from user {} in conversation {}: {}",
            userId, event.conversationId(), event.isTyping());

        // Enviar a todos los participantes excepto el remitente
        String destination = "/topic/conversation/" + event.conversationId() + "/typing";
        TypingEvent typingResponse = TypingEvent.of(
            event.conversationId(), userId, username, event.isTyping()
        );

        messagingTemplate.convertAndSend(destination, typingResponse);
    }

    @MessageMapping("/chat.read")
    public void handleRead(@Payload ReadEvent event, Principal principal) {
        StompPrincipal stompPrincipal = (StompPrincipal) principal;
        Long userId = stompPrincipal.getUserId();

        log.debug("Read event from user {} for conversation {}", userId, event.conversationId());

        try {
            // Marcar como leido en BD
            messageService.markAsRead(event.conversationId(), userId);

            // Notificar a los otros participantes
            String destination = "/topic/conversation/" + event.conversationId() + "/read";
            ReadEvent readResponse = ReadEvent.of(event.conversationId(), userId);
            messagingTemplate.convertAndSend(destination, readResponse);

        } catch (Exception e) {
            log.error("Error marking as read: {}", e.getMessage());
        }
    }

    @MessageMapping("/presence")
    public void handlePresenceHeartbeat(Principal principal) {
        StompPrincipal stompPrincipal = (StompPrincipal) principal;
        Long userId = stompPrincipal.getUserId();

        log.trace("Presence heartbeat from user {}", userId);
        presenceService.refreshPresence(userId);
    }

    @MessageMapping("/chat.reaction")
    public void handleReaction(@Payload AddReactionRequest request, Principal principal) {
        StompPrincipal stompPrincipal = (StompPrincipal) principal;
        Long userId = stompPrincipal.getUserId();
        String username = stompPrincipal.getUsername();

        log.debug("Reaction from user {} to message {}: {}", userId, request.messageId(), request.emoji());

        try {
            ReactionResponse reaction = messageService.addReaction(request.messageId(), userId, request.emoji());
            Long conversationId = messageService.getConversationIdByMessageId(request.messageId());

            // Broadcast reaction event to conversation
            String destination = "/topic/conversation/" + conversationId + "/reactions";
            ReactionEvent event = ReactionEvent.added(
                request.messageId(), conversationId, userId, username, request.emoji()
            );
            messagingTemplate.convertAndSend(destination, event);

        } catch (Exception e) {
            log.error("Error adding reaction: {}", e.getMessage());
        }
    }

    @MessageMapping("/chat.reaction.remove")
    public void handleRemoveReaction(@Payload AddReactionRequest request, Principal principal) {
        StompPrincipal stompPrincipal = (StompPrincipal) principal;
        Long userId = stompPrincipal.getUserId();
        String username = stompPrincipal.getUsername();

        log.debug("Remove reaction from user {} on message {}: {}", userId, request.messageId(), request.emoji());

        try {
            Long conversationId = messageService.getConversationIdByMessageId(request.messageId());
            messageService.removeReaction(request.messageId(), userId, request.emoji());

            // Broadcast reaction removal event to conversation
            String destination = "/topic/conversation/" + conversationId + "/reactions";
            ReactionEvent event = ReactionEvent.removed(
                request.messageId(), conversationId, userId, username, request.emoji()
            );
            messagingTemplate.convertAndSend(destination, event);

        } catch (Exception e) {
            log.error("Error removing reaction: {}", e.getMessage());
        }
    }
}
