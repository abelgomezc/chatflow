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

@Entity
@Table(name = "conversaciones")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 10)
    private ConversationType type;

    @Column(name = "nombre", length = 100)
    private String name;

    @Column(name = "url_avatar", length = 500)
    private String avatarUrl;

    @Column(name = "descripcion", length = 500)
    private String description;

    @Column(name = "id_creador")
    private Long creatorId;
}
