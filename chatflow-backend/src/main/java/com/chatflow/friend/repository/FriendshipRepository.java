package com.chatflow.friend.repository;

import com.chatflow.friend.entity.Friendship;
import com.chatflow.friend.entity.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("""
        SELECT f FROM Friendship f
        WHERE (f.idSolicitante = :userA AND f.idDestinatario = :userB)
           OR (f.idSolicitante = :userB AND f.idDestinatario = :userA)
        """)
    Optional<Friendship> findByUsers(@Param("userA") Long userA, @Param("userB") Long userB);

    @Query("""
        SELECT f FROM Friendship f
        WHERE (f.idSolicitante = :userId OR f.idDestinatario = :userId)
          AND f.status = :status
        """)
    List<Friendship> findAllByUserIdAndStatus(@Param("userId") Long userId, @Param("status") FriendshipStatus status);

    @Query("""
        SELECT f FROM Friendship f
        WHERE f.idDestinatario = :userId AND f.status = 'PENDIENTE'
        ORDER BY f.createdAt DESC
        """)
    List<Friendship> findPendingRequestsReceived(@Param("userId") Long userId);

    @Query("""
        SELECT f FROM Friendship f
        WHERE f.idSolicitante = :userId AND f.status = 'PENDIENTE'
        ORDER BY f.createdAt DESC
        """)
    List<Friendship> findPendingRequestsSent(@Param("userId") Long userId);

    @Query("""
        SELECT CASE
            WHEN f.idSolicitante = :userId THEN f.idDestinatario
            ELSE f.idSolicitante
        END
        FROM Friendship f
        WHERE (f.idSolicitante = :userId OR f.idDestinatario = :userId)
          AND f.status = 'ACEPTADA'
        """)
    List<Long> findFriendIds(@Param("userId") Long userId);

    @Query("""
        SELECT COUNT(f) > 0 FROM Friendship f
        WHERE ((f.idSolicitante = :userA AND f.idDestinatario = :userB)
            OR (f.idSolicitante = :userB AND f.idDestinatario = :userA))
          AND f.status = 'ACEPTADA'
        """)
    boolean areFriends(@Param("userA") Long userA, @Param("userB") Long userB);

    @Query("""
        SELECT COUNT(f) > 0 FROM Friendship f
        WHERE ((f.idSolicitante = :userA AND f.idDestinatario = :userB)
            OR (f.idSolicitante = :userB AND f.idDestinatario = :userA))
          AND f.status = 'BLOQUEADA'
        """)
    boolean isBlocked(@Param("userA") Long userA, @Param("userB") Long userB);

    @Query("""
        SELECT f FROM Friendship f
        WHERE f.idSolicitante = :blocker AND f.idDestinatario = :blocked AND f.status = 'BLOQUEADA'
        """)
    Optional<Friendship> findBlockedBy(@Param("blocker") Long blocker, @Param("blocked") Long blocked);
}
