package com.chatflow.user.entity;

import com.chatflow.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {

    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 30)
    private String username;

    @Column(name = "correo", nullable = false, unique = true)
    private String email;

    @Column(name = "contrasena_hash", nullable = false)
    private String passwordHash;

    @Column(name = "nombre_completo", nullable = false, length = 100)
    private String fullName;

    @Column(name = "biografia", length = 200)
    private String bio;

    @Column(name = "url_avatar", length = 500)
    private String avatarUrl;

    @Column(name = "mensaje_estado", length = 100)
    private String statusMessage;

    @Column(name = "tema", nullable = false, length = 10)
    @Builder.Default
    private String theme = "claro";

    @Column(name = "idioma", nullable = false, length = 5)
    @Builder.Default
    private String language = "es";

    @Column(name = "notificaciones_activas", nullable = false)
    @Builder.Default
    private Boolean notificationsEnabled = true;

    @Column(name = "sonido_activo", nullable = false)
    @Builder.Default
    private Boolean soundEnabled = true;

    @Column(name = "ultima_vez_visto")
    private LocalDateTime lastSeen;

    @Column(name = "correo_verificado", nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean active = true;
}
