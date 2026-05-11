package com.chatflow.websocket.interceptor;

import com.chatflow.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;

    @Override
    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            List<String> authHeader = accessor.getNativeHeader("Authorization");

            if (authHeader != null && !authHeader.isEmpty()) {
                String token = authHeader.get(0);

                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }

                try {
                    if (jwtService.isTokenValid(token)) {
                        Long userId = jwtService.extractUserId(token);
                        String username = jwtService.extractUsername(token);

                        StompPrincipal principal = new StompPrincipal(userId, username);
                        accessor.setUser(principal);

                        log.info("WebSocket connected: user {} (ID: {})", username, userId);
                    } else {
                        log.warn("WebSocket connection rejected: invalid token");
                        return null; // Rechazar conexion
                    }
                } catch (Exception e) {
                    log.warn("WebSocket connection rejected: {}", e.getMessage());
                    return null;
                }
            } else {
                log.warn("WebSocket connection rejected: no Authorization header");
                return null;
            }
        }

        return message;
    }
}
