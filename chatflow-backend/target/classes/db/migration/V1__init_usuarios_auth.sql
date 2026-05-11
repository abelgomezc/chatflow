-- ================================================================
-- ChatFlow - Migracion V1: Usuarios y Autenticacion
-- REGLA DE IDs: Todos los IDs son BIGSERIAL (Long en Java)
-- REGLA DE COLUMNAS: Nombres en espanol en todas las tablas
-- ================================================================

-- Tabla principal de usuarios
CREATE TABLE usuarios (
    id                      BIGSERIAL PRIMARY KEY,
    nombre_usuario          VARCHAR(30) NOT NULL UNIQUE,
    correo                  VARCHAR(255) NOT NULL UNIQUE,
    contrasena_hash         VARCHAR(255) NOT NULL,
    nombre_completo         VARCHAR(100) NOT NULL,
    biografia               VARCHAR(200),
    url_avatar              VARCHAR(500),
    mensaje_estado          VARCHAR(100),
    tema                    VARCHAR(10) NOT NULL DEFAULT 'claro'
                                CHECK (tema IN ('claro', 'oscuro', 'sistema')),
    idioma                  VARCHAR(5) NOT NULL DEFAULT 'es',
    notificaciones_activas  BOOLEAN NOT NULL DEFAULT TRUE,
    sonido_activo           BOOLEAN NOT NULL DEFAULT TRUE,
    ultima_vez_visto        TIMESTAMP,
    correo_verificado       BOOLEAN NOT NULL DEFAULT FALSE,
    activo                  BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion          TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion     TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Tokens de refresco (para JWT rotation)
CREATE TABLE tokens_refresco (
    id                  BIGSERIAL PRIMARY KEY,
    id_usuario          BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    token               VARCHAR(500) NOT NULL UNIQUE,
    fecha_expiracion    TIMESTAMP NOT NULL,
    revocado            BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Indices para busquedas frecuentes
CREATE INDEX idx_usuarios_correo ON usuarios(correo);
CREATE INDEX idx_usuarios_nombre_usuario ON usuarios(nombre_usuario);
CREATE INDEX idx_usuarios_nombre_completo ON usuarios(nombre_completo);
CREATE INDEX idx_usuarios_activo ON usuarios(activo);

CREATE INDEX idx_tokens_refresco_token ON tokens_refresco(token);
CREATE INDEX idx_tokens_refresco_usuario ON tokens_refresco(id_usuario);
CREATE INDEX idx_tokens_refresco_expiracion ON tokens_refresco(fecha_expiracion);
