package com.chatflow.message.repository;

import com.chatflow.message.entity.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, Long> {

    @Query("""
        SELECT p FROM ConversationParticipant p
        WHERE p.conversationId = :conversationId AND p.userId = :userId AND p.leftAt IS NULL
        """)
    Optional<ConversationParticipant> findActiveParticipant(
        @Param("conversationId") Long conversationId,
        @Param("userId") Long userId
    );

    @Query("""
        SELECT p FROM ConversationParticipant p
        WHERE p.conversationId = :conversationId AND p.leftAt IS NULL
        """)
    List<ConversationParticipant> findActiveParticipants(@Param("conversationId") Long conversationId);

    @Query("""
        SELECT p.userId FROM ConversationParticipant p
        WHERE p.conversationId = :conversationId AND p.leftAt IS NULL
        """)
    List<Long> findParticipantUserIds(@Param("conversationId") Long conversationId);

    @Query("""
        SELECT p.userId FROM ConversationParticipant p
        WHERE p.conversationId = :conversationId AND p.userId != :excludeUserId AND p.leftAt IS NULL
        """)
    List<Long> findOtherParticipantUserIds(
        @Param("conversationId") Long conversationId,
        @Param("excludeUserId") Long excludeUserId
    );

    @Query("""
        SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
        FROM ConversationParticipant p
        WHERE p.conversationId = :conversationId AND p.userId = :userId AND p.leftAt IS NULL
        """)
    boolean isParticipant(@Param("conversationId") Long conversationId, @Param("userId") Long userId);
}
