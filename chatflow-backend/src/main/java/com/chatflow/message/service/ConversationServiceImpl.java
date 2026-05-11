package com.chatflow.message.service;

import com.chatflow.common.exception.MessageException;
import com.chatflow.common.exception.UserNotFoundException;
import com.chatflow.friend.service.FriendshipService;
import com.chatflow.message.dto.ConversationResponse;
import com.chatflow.message.entity.Conversation;
import com.chatflow.message.entity.ConversationType;
import com.chatflow.message.entity.Message;
import com.chatflow.message.repository.ConversationParticipantRepository;
import com.chatflow.message.repository.ConversationRepository;
import com.chatflow.message.repository.MessageRepository;
import com.chatflow.presence.service.PresenceService;
import com.chatflow.user.entity.User;
import com.chatflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final FriendshipService friendshipService;
    private final PresenceService presenceService;

    @Override
    @Transactional(readOnly = true)
    public List<ConversationResponse> getUserConversations(Long userId) {
        log.debug("Getting conversations for user: {}", userId);

        List<Conversation> conversations = conversationRepository.findAllByUserId(userId);

        if (conversations.isEmpty()) {
            return List.of();
        }

        List<ConversationResponse> responses = new ArrayList<>();

        for (Conversation conv : conversations) {
            // Obtener ultimo mensaje
            Message lastMessage = messageRepository.findLastMessage(conv.getId()).orElse(null);

            // Contar mensajes no leidos
            long unreadCount = messageRepository.countUnreadMessages(conv.getId(), userId);

            // Obtener informacion del otro usuario (para conversaciones directas)
            Long otherUserId = null;
            String displayName = conv.getName();
            String displayAvatar = conv.getAvatarUrl();
            Boolean isOnline = false;

            if (conv.getType() == ConversationType.DIRECTA) {
                List<Long> otherUserIds = participantRepository.findOtherParticipantUserIds(conv.getId(), userId);
                if (!otherUserIds.isEmpty()) {
                    otherUserId = otherUserIds.get(0);
                    User otherUser = userRepository.findById(otherUserId).orElse(null);
                    if (otherUser != null) {
                        displayName = otherUser.getFullName();
                        displayAvatar = otherUser.getAvatarUrl();
                        isOnline = presenceService.isOnline(otherUserId);
                    }
                }
            }

            responses.add(ConversationResponse.of(
                conv.getId(),
                conv.getType(),
                displayName,
                displayAvatar,
                lastMessage != null ? lastMessage.getContent() : null,
                lastMessage != null ? lastMessage.getType().name() : null,
                lastMessage != null ? lastMessage.getSenderId() : null,
                lastMessage != null ? lastMessage.getCreatedAt() : conv.getCreatedAt(),
                unreadCount,
                otherUserId,
                isOnline
            ));
        }

        // Ordenar por fecha del ultimo mensaje
        responses.sort((a, b) -> {
            if (a.lastMessageAt() == null && b.lastMessageAt() == null) return 0;
            if (a.lastMessageAt() == null) return 1;
            if (b.lastMessageAt() == null) return -1;
            return b.lastMessageAt().compareTo(a.lastMessageAt());
        });

        return responses;
    }

    @Override
    @Transactional
    public ConversationResponse getOrCreateDirectConversation(Long userId, Long otherUserId) {
        log.info("Getting or creating direct conversation between {} and {}", userId, otherUserId);

        // Verificar que el otro usuario existe
        User otherUser = userRepository.findById(otherUserId)
            .orElseThrow(() -> UserNotFoundException.byId(otherUserId));

        // Usar la funcion de PostgreSQL para obtener o crear la conversacion
        Long conversationId = conversationRepository.getOrCreateDirectConversation(userId, otherUserId);

        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> MessageException.conversationNotFound(conversationId));

        // Obtener ultimo mensaje
        Message lastMessage = messageRepository.findLastMessage(conversationId).orElse(null);

        // Contar mensajes no leidos
        long unreadCount = messageRepository.countUnreadMessages(conversationId, userId);

        // Estado online del otro usuario
        boolean isOnline = presenceService.isOnline(otherUserId);

        return ConversationResponse.of(
            conversation.getId(),
            conversation.getType(),
            otherUser.getFullName(),
            otherUser.getAvatarUrl(),
            lastMessage != null ? lastMessage.getContent() : null,
            lastMessage != null ? lastMessage.getType().name() : null,
            lastMessage != null ? lastMessage.getSenderId() : null,
            lastMessage != null ? lastMessage.getCreatedAt() : conversation.getCreatedAt(),
            unreadCount,
            otherUserId,
            isOnline
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Conversation getConversation(Long conversationId) {
        return conversationRepository.findById(conversationId)
            .orElseThrow(() -> MessageException.conversationNotFound(conversationId));
    }

    @Override
    @Transactional(readOnly = true)
    public void validateParticipant(Long conversationId, Long userId) {
        if (!participantRepository.isParticipant(conversationId, userId)) {
            throw MessageException.notParticipant(conversationId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getParticipantIds(Long conversationId) {
        return participantRepository.findParticipantUserIds(conversationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getOtherParticipantIds(Long conversationId, Long excludeUserId) {
        return participantRepository.findOtherParticipantUserIds(conversationId, excludeUserId);
    }
}
