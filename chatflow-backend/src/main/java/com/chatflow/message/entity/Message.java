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
@Table(name = "mensajes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message extends BaseEntity {

    @Column(name = "id_conversacion", nullable = false)
    private Long conversationId;

    @Column(name = "id_remitente", nullable = false)
    private Long senderId;

    @Column(name = "contenido", columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_mensaje", nullable = false, length = 10)
    @Builder.Default
    private MessageType type = MessageType.TEXTO;

    @Column(name = "url_archivo", length = 500)
    private String fileUrl;

    @Column(name = "nombre_archivo", length = 255)
    private String fileName;

    @Column(name = "tamano_archivo")
    private Long fileSize;

    @Column(name = "tipo_mime", length = 100)
    private String mimeType;

    @Column(name = "url_miniatura", length = 500)
    private String thumbnailUrl;

    @Column(name = "id_mensaje_respuesta")
    private Long replyToMessageId;

    @Column(name = "id_cliente_mensaje", length = 100)
    private String clientMessageId;

    @Column(name = "duracion_audio")
    private Integer audioDuration;

    @Column(name = "eliminado_para_todos", nullable = false)
    @Builder.Default
    private Boolean deletedForAll = false;
}
