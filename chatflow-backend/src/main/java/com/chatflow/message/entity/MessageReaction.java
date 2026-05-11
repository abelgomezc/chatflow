package com.chatflow.message.entity;

import com.chatflow.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reacciones_mensaje")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageReaction extends BaseEntity {

    @Column(name = "id_mensaje", nullable = false)
    private Long messageId;

    @Column(name = "id_usuario", nullable = false)
    private Long userId;

    @Column(name = "emoji", nullable = false, length = 10)
    private String emoji;
}
