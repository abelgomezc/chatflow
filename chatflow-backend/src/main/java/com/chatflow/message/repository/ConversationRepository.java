package com.chatflow.message.repository;

import com.chatflow.message.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query(value = """
        SELECT c.id FROM conversaciones c
        INNER JOIN participantes_conversacion pa ON pa.id_conversacion = c.id AND pa.id_usuario = :userA
        INNER JOIN participantes_conversacion pb ON pb.id_conversacion = c.id AND pb.id_usuario = :userB
        WHERE c.tipo = 'DIRECTA'
          AND pa.fecha_salida IS NULL
          AND pb.fecha_salida IS NULL
        LIMIT 1
        """, nativeQuery = true)
    Optional<Long> findDirectConversationId(@Param("userA") Long userA, @Param("userB") Long userB);

    @Query(value = "SELECT fn_obtener_o_crear_conversacion_directa(:userA, :userB)", nativeQuery = true)
    Long getOrCreateDirectConversation(@Param("userA") Long userA, @Param("userB") Long userB);

    @Query("""
        SELECT c FROM Conversation c
        WHERE c.id IN (
            SELECT p.conversationId FROM ConversationParticipant p
            WHERE p.userId = :userId AND p.leftAt IS NULL
        )
        """)
    List<Conversation> findAllByUserId(@Param("userId") Long userId);
}
