package com.chatflow.message.repository;

import com.chatflow.message.entity.MessageReaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageReactionRepository extends JpaRepository<MessageReaction, Long> {

    List<MessageReaction> findByMessageId(Long messageId);

    @Query("""
        SELECT r FROM MessageReaction r
        WHERE r.messageId IN :messageIds
        """)
    List<MessageReaction> findByMessageIdIn(@Param("messageIds") List<Long> messageIds);

    Optional<MessageReaction> findByMessageIdAndUserIdAndEmoji(Long messageId, Long userId, String emoji);

    void deleteByMessageIdAndUserIdAndEmoji(Long messageId, Long userId, String emoji);

    @Query("""
        SELECT COUNT(r) FROM MessageReaction r
        WHERE r.messageId = :messageId AND r.emoji = :emoji
        """)
    long countByMessageIdAndEmoji(@Param("messageId") Long messageId, @Param("emoji") String emoji);
}
