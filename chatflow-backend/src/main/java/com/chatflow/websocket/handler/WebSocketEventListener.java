package com.chatflow.websocket.handler;

import com.chatflow.presence.service.PresenceService;
import com.chatflow.user.service.UserService;
import com.chatflow.websocket.interceptor.StompPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final PresenceService presenceService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompPrincipal principal = (StompPrincipal) event.getUser();

        if (principal != null) {
            Long userId = principal.getUserId();
            presenceService.setOnline(userId);

            log.info("User connected: {} (ID: {})", principal.getUsername(), userId);

            // Notificar a todos los suscriptores del cambio de presencia
            messagingTemplate.convertAndSend("/topic/presence",
                Map.of("userId", userId, "status", "online"));
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompPrincipal principal = (StompPrincipal) event.getUser();

        if (principal != null) {
            Long userId = principal.getUserId();
            presenceService.setOffline(userId);
            userService.updateLastSeen(userId);

            log.info("User disconnected: {} (ID: {})", principal.getUsername(), userId);

            // Notificar a todos los suscriptores del cambio de presencia
            messagingTemplate.convertAndSend("/topic/presence",
                Map.of("userId", userId, "status", "offline"));
        }
    }
}
