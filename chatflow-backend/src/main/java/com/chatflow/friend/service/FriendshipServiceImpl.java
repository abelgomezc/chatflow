package com.chatflow.friend.service;

import com.chatflow.common.exception.FriendshipException;
import com.chatflow.common.exception.UserNotFoundException;
import com.chatflow.friend.dto.FriendRequestResponse;
import com.chatflow.friend.dto.FriendResponse;
import com.chatflow.friend.entity.Friendship;
import com.chatflow.friend.entity.FriendshipStatus;
import com.chatflow.friend.repository.FriendshipRepository;
import com.chatflow.presence.service.PresenceService;
import com.chatflow.user.entity.User;
import com.chatflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FriendshipServiceImpl implements FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final PresenceService presenceService;

    @Override
    @Transactional
    public void sendFriendRequest(Long senderId, Long receiverId) {
        log.info("User {} sending friend request to {}", senderId, receiverId);

        if (senderId.equals(receiverId)) {
            throw FriendshipException.cannotAddSelf();
        }

        // Verificar que el receptor existe
        if (!userRepository.existsById(receiverId)) {
            throw UserNotFoundException.byId(receiverId);
        }

        // Verificar si hay alguna relacion existente
        friendshipRepository.findByUsers(senderId, receiverId).ifPresent(existing -> {
            switch (existing.getStatus()) {
                case ACEPTADA -> throw FriendshipException.alreadyFriends(receiverId);
                case PENDIENTE -> {
                    if (existing.getIdSolicitante().equals(senderId)) {
                        throw FriendshipException.requestAlreadySent(receiverId);
                    } else {
                        // El otro ya envio solicitud, aceptar automaticamente
                        existing.setStatus(FriendshipStatus.ACEPTADA);
                        friendshipRepository.save(existing);
                        log.info("Friend request auto-accepted between {} and {}", senderId, receiverId);
                        return;
                    }
                }
                case BLOQUEADA -> {
                    if (existing.getIdSolicitante().equals(senderId)) {
                        throw FriendshipException.userBlocked(receiverId);
                    } else {
                        throw FriendshipException.blockedByUser(receiverId);
                    }
                }
                case RECHAZADA -> {
                    // Permitir reenviar solicitud
                    existing.setIdSolicitante(senderId);
                    existing.setIdDestinatario(receiverId);
                    existing.setStatus(FriendshipStatus.PENDIENTE);
                    friendshipRepository.save(existing);
                    return;
                }
            }
        });

        // Crear nueva solicitud
        Friendship friendship = Friendship.builder()
            .idSolicitante(senderId)
            .idDestinatario(receiverId)
            .status(FriendshipStatus.PENDIENTE)
            .build();

        friendshipRepository.save(friendship);
        log.info("Friend request sent from {} to {}", senderId, receiverId);
    }

    @Override
    @Transactional
    public void acceptFriendRequest(Long userId, Long requesterId) {
        log.info("User {} accepting friend request from {}", userId, requesterId);

        Friendship friendship = friendshipRepository.findByUsers(userId, requesterId)
            .orElseThrow(() -> FriendshipException.requestNotFound(requesterId));

        if (friendship.getStatus() != FriendshipStatus.PENDIENTE) {
            throw FriendshipException.requestNotFound(requesterId);
        }

        // Verificar que el usuario es el destinatario
        if (!friendship.getIdDestinatario().equals(userId)) {
            throw FriendshipException.requestNotFound(requesterId);
        }

        friendship.setStatus(FriendshipStatus.ACEPTADA);
        friendshipRepository.save(friendship);
        log.info("Friend request accepted: {} and {} are now friends", userId, requesterId);
    }

    @Override
    @Transactional
    public void declineFriendRequest(Long userId, Long requesterId) {
        log.info("User {} declining friend request from {}", userId, requesterId);

        Friendship friendship = friendshipRepository.findByUsers(userId, requesterId)
            .orElseThrow(() -> FriendshipException.requestNotFound(requesterId));

        if (friendship.getStatus() != FriendshipStatus.PENDIENTE) {
            throw FriendshipException.requestNotFound(requesterId);
        }

        if (!friendship.getIdDestinatario().equals(userId)) {
            throw FriendshipException.requestNotFound(requesterId);
        }

        friendship.setStatus(FriendshipStatus.RECHAZADA);
        friendshipRepository.save(friendship);
        log.info("Friend request declined from {} to {}", requesterId, userId);
    }

    @Override
    @Transactional
    public void removeFriend(Long userId, Long friendId) {
        log.info("User {} removing friend {}", userId, friendId);

        Friendship friendship = friendshipRepository.findByUsers(userId, friendId)
            .orElseThrow(() -> FriendshipException.notFriends(friendId));

        if (friendship.getStatus() != FriendshipStatus.ACEPTADA) {
            throw FriendshipException.notFriends(friendId);
        }

        friendshipRepository.delete(friendship);
        log.info("Friendship removed between {} and {}", userId, friendId);
    }

    @Override
    @Transactional
    public void blockUser(Long userId, Long userToBlockId) {
        log.info("User {} blocking user {}", userId, userToBlockId);

        if (userId.equals(userToBlockId)) {
            throw FriendshipException.cannotAddSelf();
        }

        if (!userRepository.existsById(userToBlockId)) {
            throw UserNotFoundException.byId(userToBlockId);
        }

        Friendship friendship = friendshipRepository.findByUsers(userId, userToBlockId)
            .orElse(null);

        if (friendship != null) {
            friendship.setIdSolicitante(userId);
            friendship.setIdDestinatario(userToBlockId);
            friendship.setStatus(FriendshipStatus.BLOQUEADA);
        } else {
            friendship = Friendship.builder()
                .idSolicitante(userId)
                .idDestinatario(userToBlockId)
                .status(FriendshipStatus.BLOQUEADA)
                .build();
        }

        friendshipRepository.save(friendship);
        log.info("User {} blocked user {}", userId, userToBlockId);
    }

    @Override
    @Transactional
    public void unblockUser(Long userId, Long userToUnblockId) {
        log.info("User {} unblocking user {}", userId, userToUnblockId);

        Friendship friendship = friendshipRepository.findBlockedBy(userId, userToUnblockId)
            .orElseThrow(() -> FriendshipException.notFriends(userToUnblockId));

        friendshipRepository.delete(friendship);
        log.info("User {} unblocked user {}", userId, userToUnblockId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendResponse> getFriends(Long userId) {
        List<Long> friendIds = friendshipRepository.findFriendIds(userId);

        if (friendIds.isEmpty()) {
            return List.of();
        }

        List<User> friends = userRepository.findAllByIds(friendIds);
        Map<Long, Boolean> onlineStatus = presenceService.getOnlineStatus(friendIds);

        return friends.stream()
            .map(friend -> FriendResponse.fromEntity(friend, onlineStatus.getOrDefault(friend.getId(), false)))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendRequestResponse> getPendingRequestsReceived(Long userId) {
        List<Friendship> requests = friendshipRepository.findPendingRequestsReceived(userId);

        if (requests.isEmpty()) {
            return List.of();
        }

        List<Long> senderIds = requests.stream()
            .map(Friendship::getIdSolicitante)
            .toList();

        Map<Long, User> usersMap = userRepository.findAllByIds(senderIds).stream()
            .collect(Collectors.toMap(User::getId, u -> u));

        return requests.stream()
            .map(f -> FriendRequestResponse.fromEntities(f, usersMap.get(f.getIdSolicitante())))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendRequestResponse> getPendingRequestsSent(Long userId) {
        List<Friendship> requests = friendshipRepository.findPendingRequestsSent(userId);

        if (requests.isEmpty()) {
            return List.of();
        }

        List<Long> receiverIds = requests.stream()
            .map(Friendship::getIdDestinatario)
            .toList();

        Map<Long, User> usersMap = userRepository.findAllByIds(receiverIds).stream()
            .collect(Collectors.toMap(User::getId, u -> u));

        return requests.stream()
            .map(f -> FriendRequestResponse.fromEntities(f, usersMap.get(f.getIdDestinatario())))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean areFriends(Long userA, Long userB) {
        return friendshipRepository.areFriends(userA, userB);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isBlocked(Long userA, Long userB) {
        return friendshipRepository.isBlocked(userA, userB);
    }
}
