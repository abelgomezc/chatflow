-- ================================================================
-- ChatFlow - Migracion V6: Mensajes de Audio y Reacciones
-- ================================================================

-- 1. Agregar tipo AUDIO a mensajes
ALTER TABLE mensajes
DROP CONSTRAINT IF EXISTS mensajes_tipo_mensaje_check;

ALTER TABLE mensajes
ADD CONSTRAINT mensajes_tipo_mensaje_check
CHECK (tipo_mensaje IN ('TEXTO', 'IMAGEN', 'ARCHIVO', 'SISTEMA', 'AUDIO'));

-- 2. Agregar columna duracion para mensajes de audio (en segundos)
ALTER TABLE mensajes ADD COLUMN IF NOT EXISTS duracion_audio INTEGER;

-- 3. Crear tabla de reacciones a mensajes
CREATE TABLE IF NOT EXISTS reacciones_mensaje (
    id              BIGSERIAL PRIMARY KEY,
    id_mensaje      BIGINT NOT NULL REFERENCES mensajes(id) ON DELETE CASCADE,
    id_usuario      BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    emoji           VARCHAR(10) NOT NULL,
    fecha_creacion  TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Un usuario solo puede tener una reaccion del mismo emoji por mensaje
    CONSTRAINT uq_reaccion_mensaje_usuario_emoji UNIQUE (id_mensaje, id_usuario, emoji)
);

-- Indices para reacciones
CREATE INDEX IF NOT EXISTS idx_reacciones_mensaje ON reacciones_mensaje(id_mensaje);
CREATE INDEX IF NOT EXISTS idx_reacciones_usuario ON reacciones_mensaje(id_usuario);
