-- ================================================================
-- ChatFlow - Migracion V7: Fix tabla reacciones_mensaje
-- ================================================================

-- Agregar columna fecha_actualizacion a reacciones_mensaje
ALTER TABLE reacciones_mensaje
ADD COLUMN IF NOT EXISTS fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW();
