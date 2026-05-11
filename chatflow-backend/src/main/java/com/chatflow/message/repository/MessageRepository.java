package com.chatflow.message.repository;

import com.chatflow.message.entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("""
        SELECT m FROM Message m
        WHERE m.conversationId = :conversationId
          AND m.deletedForAll = false
        ORDER BY m.createdAt DESC
        """)
    List<Message> findByConversationIdOrderByCreatedAtDesc(
        @Param("conversationId") Long conversationId,
        Pageable pageable
    );

    @Query("""
        SELECT m FROM Message m
        WHERE m.conversationId = :conversationId
          AND m.id < :cursorId
          AND m.deletedForAll = false
        ORDER BY m.createdAt DESC
        """)
    List<Message> findByConversationIdBeforeCursor(
        @Param("conversationId") Long conversationId,
        @Param("cursorId") Long cursorId,
        Pageable pageable
    );

    @Query("""
        SELECT m FROM Message m
        WHERE m.conversationId = :conversationId
          AND m.deletedForAll = false
        ORDER BY m.createdAt DESC
        LIMIT 1
        """)
    Optional<Message> findLastMessage(@Param("conversationId") Long conversationId);

    @Query("""
        SELECT COUNT(m) FROM Message m
        WHERE m.conversationId = :conversationId
          AND m.senderId != :userId
          AND m.deletedForAll = false
          AND NOT EXISTS (
              SELECT 1 FROM MessageRead mr
              WHERE mr.messageId = m.id AND mr.userId = :userId
          )
        """)
    long countUnreadMessages(
        @Param("conversationId") Long conversationId,
        @Param("userId") Long userId
    );

    Optional<Message> findByClientMessageId(String clientMessageId);

    @Query("""
        SELECT m FROM Message m
        WHERE m.conversationId = :conversationId
          AND m.senderId != :userId
          AND m.deletedForAll = false
          AND NOT EXISTS (
              SELECT 1 FROM MessageRead mr
              WHERE mr.messageId = m.id AND mr.userId = :userId
          )
        """)
    List<Message> findUnreadMessages(
        @Param("conversationId") Long conversationId,
        @Param("userId") Long userId
    );
}
