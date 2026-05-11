package com.chatflow.message.repository;

import com.chatflow.message.entity.MessageRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageReadRepository extends JpaRepository<MessageRead, Long> {

    @Query("""
        SELECT CASE WHEN COUNT(mr) > 0 THEN true ELSE false END
        FROM MessageRead mr
        WHERE mr.messageId = :messageId AND mr.userId = :userId
        """)
    boolean existsByMessageIdAndUserId(@Param("messageId") Long messageId, @Param("userId") Long userId);

    @Query("""
        SELECT mr.userId FROM MessageRead mr
        WHERE mr.messageId = :messageId
        """)
    List<Long> findUserIdsByMessageId(@Param("messageId") Long messageId);

    @Modifying
    @Query(value = "CALL sp_marcar_conversacion_leida(:conversationId, :userId)", nativeQuery = true)
    void markConversationAsRead(
        @Param("conversationId") Long conversationId,
        @Param("userId") Long userId
    );
}
