-- ================================================================
-- ChatFlow - Migracion V3: Conversaciones y Mensajes
-- Tipos de conversacion: DIRECTA (1 a 1), GRUPO
-- Tipos de mensaje: TEXTO, IMAGEN, ARCHIVO, SISTEMA
-- ================================================================

-- Conversaciones (directas 1 a 1 y grupos)
CREATE TABLE conversaciones (
    id                  BIGSERIAL PRIMARY KEY,
    tipo                VARCHAR(10) NOT NULL CHECK (tipo IN ('DIRECTA', 'GRUPO')),
    nombre              VARCHAR(100),
    url_avatar          VARCHAR(500),
    descripcion         VARCHAR(500),
    id_creador          BIGINT REFERENCES usuarios(id),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Participantes de cada conversacion
CREATE TABLE participantes_conversacion (
    id                  BIGSERIAL PRIMARY KEY,
    id_conversacion     BIGINT NOT NULL REFERENCES conversaciones(id) ON DELETE CASCADE,
    id_usuario          BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    rol                 VARCHAR(10) NOT NULL DEFAULT 'MIEMBRO'
                            CHECK (rol IN ('ADMIN', 'MIEMBRO')),
    fecha_ingreso       TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_salida        TIMESTAMP,
    silenciado          BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Un usuario solo puede estar una vez en cada conversacion
    CONSTRAINT uq_participante UNIQUE (id_conversacion, id_usuario)
);

-- Mensajes
CREATE TABLE mensajes (
    id                      BIGSERIAL PRIMARY KEY,
    id_conversacion         BIGINT NOT NULL REFERENCES conversaciones(id) ON DELETE CASCADE,
    id_remitente            BIGINT NOT NULL REFERENCES usuarios(id),
    contenido               TEXT,
    tipo_mensaje            VARCHAR(10) NOT NULL DEFAULT 'TEXTO'
                                CHECK (tipo_mensaje IN ('TEXTO', 'IMAGEN', 'ARCHIVO', 'SISTEMA')),
    url_archivo             VARCHAR(500),
    nombre_archivo          VARCHAR(255),
    tamano_archivo          BIGINT,
    tipo_mime               VARCHAR(100),
    url_miniatura           VARCHAR(500),
    id_mensaje_respuesta    BIGINT REFERENCES mensajes(id),
    id_cliente_mensaje      VARCHAR(100),
    eliminado_para_todos    BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion          TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion     TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Confirmaciones de lectura (quien leyo que mensaje)
CREATE TABLE lecturas_mensaje (
    id              BIGSERIAL PRIMARY KEY,
    id_mensaje      BIGINT NOT NULL REFERENCES mensajes(id) ON DELETE CASCADE,
    id_usuario      BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    fecha_lectura   TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Un usuario solo puede tener un registro de lectura por mensaje
    CONSTRAINT uq_lectura_mensaje UNIQUE (id_mensaje, id_usuario)
);

-- Indices para performance en consultas de chat
CREATE INDEX idx_conversaciones_tipo ON conversaciones(tipo);
CREATE INDEX idx_conversaciones_creador ON conversaciones(id_creador);

CREATE INDEX idx_participantes_conversacion ON participantes_conversacion(id_conversacion);
CREATE INDEX idx_participantes_usuario ON participantes_conversacion(id_usuario);
CREATE INDEX idx_participantes_activo ON participantes_conversacion(id_conversacion, id_usuario)
    WHERE fecha_salida IS NULL;

-- Indice crucial para obtener mensajes ordenados por fecha (paginacion)
CREATE INDEX idx_mensajes_conversacion_fecha ON mensajes(id_conversacion, fecha_creacion DESC);
CREATE INDEX idx_mensajes_remitente ON mensajes(id_remitente);
CREATE INDEX idx_mensajes_cliente ON mensajes(id_cliente_mensaje) WHERE id_cliente_mensaje IS NOT NULL;

CREATE INDEX idx_lecturas_mensaje ON lecturas_mensaje(id_mensaje);
CREATE INDEX idx_lecturas_usuario ON lecturas_mensaje(id_usuario);
