package com.chatflow.message.service;

import com.chatflow.common.exception.MessageException;
import com.chatflow.message.dto.MessageResponse;
import com.chatflow.message.dto.ReactionResponse;
import com.chatflow.message.dto.SendMessageRequest;
import com.chatflow.message.entity.Message;
import com.chatflow.message.entity.MessageReaction;
import com.chatflow.message.entity.MessageRead;
import com.chatflow.message.entity.MessageType;
import com.chatflow.message.repository.MessageReactionRepository;
import com.chatflow.message.repository.MessageReadRepository;
import com.chatflow.message.repository.MessageRepository;
import com.chatflow.user.entity.User;
import com.chatflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private static final int MAX_MESSAGE_LENGTH = 4000;
    private static final int DEFAULT_PAGE_SIZE = 30;

    private final MessageRepository messageRepository;
    private final MessageReadRepository messageReadRepository;
    private final MessageReactionRepository messageReactionRepository;
    private final ConversationService conversationService;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public MessageResponse sendMessage(Long senderId, SendMessageRequest request) {
        log.info("User {} sending message to conversation {}", senderId, request.conversationId());

        // Validar que el usuario es participante
        conversationService.validateParticipant(request.conversationId(), senderId);

        // Validar contenido
        if (request.type() == MessageType.TEXTO) {
            if (request.content() == null || request.content().isBlank()) {
                throw MessageException.emptyMessage();
            }
            if (request.content().length() > MAX_MESSAGE_LENGTH) {
                throw MessageException.messageTooLong(MAX_MESSAGE_LENGTH);
            }
        }

        // Verificar idempotencia
        if (request.clientMessageId() != null && !request.clientMessageId().isBlank()) {
            if (messageRepository.findByClientMessageId(request.clientMessageId()).isPresent()) {
                throw MessageException.duplicateMessage(request.clientMessageId());
            }
        }

        // Crear mensaje
        Message message = Message.builder()
            .conversationId(request.conversationId())
            .senderId(senderId)
            .content(request.content())
            .type(request.type())
            .fileUrl(request.fileUrl())
            .fileName(request.fileName())
            .fileSize(request.fileSize())
            .mimeType(request.mimeType())
            .thumbnailUrl(request.thumbnailUrl())
            .audioDuration(request.audioDuration())
            .replyToMessageId(request.replyToMessageId())
            .clientMessageId(request.clientMessageId())
            .build();

        message = messageRepository.save(message);
        log.info("Message saved with ID: {} in conversation {}", message.getId(), request.conversationId());

        // Obtener datos del remitente
        User sender = userRepository.findById(senderId).orElse(null);
        String senderName = sender != null ? sender.getFullName() : null;
        String senderAvatar = sender != null ? sender.getAvatarUrl() : null;

        return MessageResponse.fromEntity(message, senderName, senderAvatar, List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(Long conversationId, Long userId, Long cursor, int limit) {
        log.debug("Getting messages for conversation {} by user {}, cursor: {}", conversationId, userId, cursor);

        // Validar participante
        conversationService.validateParticipant(conversationId, userId);

        int pageSize = limit > 0 ? Math.min(limit, 100) : DEFAULT_PAGE_SIZE;
        PageRequest pageable = PageRequest.of(0, pageSize);

        List<Message> messages;
        if (cursor != null && cursor > 0) {
            messages = messageRepository.findByConversationIdBeforeCursor(conversationId, cursor, pageable);
        } else {
            messages = messageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable);
        }

        if (messages.isEmpty()) {
            return List.of();
        }

        // Obtener IDs de remitentes unicos
        List<Long> senderIds = messages.stream()
            .map(Message::getSenderId)
            .distinct()
            .toList();

        // Cargar datos de remitentes
        Map<Long, User> usersMap = userRepository.findAllByIds(senderIds).stream()
            .collect(Collectors.toMap(User::getId, u -> u));

        // Obtener reacciones para todos los mensajes
        List<Long> messageIds = messages.stream().map(Message::getId).toList();
        List<MessageReaction> allReactions = messageReactionRepository.findByMessageIdIn(messageIds);
        Map<Long, List<MessageReaction>> reactionsByMessage = allReactions.stream()
            .collect(Collectors.groupingBy(MessageReaction::getMessageId));

        // Obtener usernames para las reacciones
        List<Long> reactionUserIds = allReactions.stream()
            .map(MessageReaction::getUserId)
            .distinct()
            .toList();
        Map<Long, String> usernamesMap = userRepository.findAllByIds(reactionUserIds).stream()
            .collect(Collectors.toMap(User::getId, User::getUsername));

        // Obtener estados de lectura y reacciones para cada mensaje
        List<MessageResponse> responses = messages.stream()
            .map(msg -> {
                User sender = usersMap.get(msg.getSenderId());
                List<Long> readByUserIds = messageReadRepository.findUserIdsByMessageId(msg.getId());
                List<ReactionResponse> reactions = reactionsByMessage.getOrDefault(msg.getId(), List.of())
                    .stream()
                    .map(r -> ReactionResponse.fromEntity(r, usernamesMap.get(r.getUserId())))
                    .toList();
                return MessageResponse.fromEntity(
                    msg,
                    sender != null ? sender.getFullName() : null,
                    sender != null ? sender.getAvatarUrl() : null,
                    readByUserIds,
                    reactions
                );
            })
            .toList();

        // Revertir orden para que los mas antiguos esten primero
        List<MessageResponse> mutableList = new java.util.ArrayList<>(responses);
        Collections.reverse(mutableList);
        return mutableList;
    }

    @Override
    @Transactional
    public void markAsRead(Long conversationId, Long userId) {
        log.debug("Marking conversation {} as read by user {}", conversationId, userId);

        // Validar participante
        conversationService.validateParticipant(conversationId, userId);

        // Obtener mensajes no leidos
        List<Message> unreadMessages = messageRepository.findUnreadMessages(conversationId, userId);

        if (unreadMessages.isEmpty()) {
            return;
        }

        // Crear registros de lectura
        List<MessageRead> reads = unreadMessages.stream()
            .map(msg -> MessageRead.builder()
                .messageId(msg.getId())
                .userId(userId)
                .build())
            .toList();

        messageReadRepository.saveAll(reads);
        log.info("Marked {} messages as read in conversation {} by user {}", reads.size(), conversationId, userId);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId, Long userId, boolean forAll) {
        log.info("User {} deleting message {} (forAll: {})", userId, messageId, forAll);

        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> MessageException.messageNotFound(messageId));

        // Solo el remitente puede eliminar para todos
        if (forAll && !message.getSenderId().equals(userId)) {
            throw MessageException.cannotDeleteMessage();
        }

        // Validar que el usuario es participante
        conversationService.validateParticipant(message.getConversationId(), userId);

        if (forAll) {
            message.setDeletedForAll(true);
            message.setContent("[Mensaje eliminado]");
            messageRepository.save(message);
        }
        // TODO: Implementar eliminacion solo para el usuario actual si se requiere
    }

    @Override
    @Transactional
    public ReactionResponse addReaction(Long messageId, Long userId, String emoji) {
        log.info("User {} adding reaction {} to message {}", userId, emoji, messageId);

        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> MessageException.messageNotFound(messageId));

        // Validar que el usuario es participante de la conversacion
        conversationService.validateParticipant(message.getConversationId(), userId);

        // Verificar si ya existe la reaccion
        if (messageReactionRepository.findByMessageIdAndUserIdAndEmoji(messageId, userId, emoji).isPresent()) {
            throw new IllegalStateException("Ya reaccionaste con este emoji");
        }

        // Crear reaccion
        MessageReaction reaction = MessageReaction.builder()
            .messageId(messageId)
            .userId(userId)
            .emoji(emoji)
            .build();

        reaction = messageReactionRepository.save(reaction);

        User user = userRepository.findById(userId).orElse(null);
        String username = user != null ? user.getUsername() : null;

        return ReactionResponse.fromEntity(reaction, username);
    }

    @Override
    @Transactional
    public void removeReaction(Long messageId, Long userId, String emoji) {
        log.info("User {} removing reaction {} from message {}", userId, emoji, messageId);

        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> MessageException.messageNotFound(messageId));

        // Validar que el usuario es participante
        conversationService.validateParticipant(message.getConversationId(), userId);

        messageReactionRepository.deleteByMessageIdAndUserIdAndEmoji(messageId, userId, emoji);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getConversationIdByMessageId(Long messageId) {
        return messageRepository.findById(messageId)
            .map(Message::getConversationId)
            .orElseThrow(() -> MessageException.messageNotFound(messageId));
    }
}
