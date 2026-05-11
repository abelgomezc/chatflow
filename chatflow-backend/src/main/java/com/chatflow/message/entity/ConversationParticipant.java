package com.chatflow.message.entity;

import com.chatflow.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "participantes_conversacion")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationParticipant extends BaseEntity {

    @Column(name = "id_conversacion", nullable = false)
    private Long conversationId;

    @Column(name = "id_usuario", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 10)
    @Builder.Default
    private ParticipantRole role = ParticipantRole.MIEMBRO;

    @Column(name = "fecha_ingreso", nullable = false)
    @Builder.Default
    private LocalDateTime joinedAt = LocalDateTime.now();

    @Column(name = "fecha_salida")
    private LocalDateTime leftAt;

    @Column(name = "silenciado", nullable = false)
    @Builder.Default
    private Boolean muted = false;
}
