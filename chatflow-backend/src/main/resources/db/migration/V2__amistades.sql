-- ================================================================
-- ChatFlow - Migracion V2: Amistades
-- Estados: PENDIENTE, ACEPTADA, BLOQUEADA, RECHAZADA
-- ================================================================

CREATE TABLE amistades (
    id                  BIGSERIAL PRIMARY KEY,
    id_solicitante      BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    id_destinatario     BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    estado              VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
                            CHECK (estado IN ('PENDIENTE', 'ACEPTADA', 'BLOQUEADA', 'RECHAZADA')),
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Restriccion: no puede haber duplicados en cualquier direccion
    CONSTRAINT uq_amistad UNIQUE (id_solicitante, id_destinatario),

    -- Restriccion: no puedes ser amigo de ti mismo
    CONSTRAINT sin_auto_amistad CHECK (id_solicitante != id_destinatario)
);

-- Indices para busquedas de amigos
CREATE INDEX idx_amistades_solicitante ON amistades(id_solicitante);
CREATE INDEX idx_amistades_destinatario ON amistades(id_destinatario);
CREATE INDEX idx_amistades_estado ON amistades(estado);

-- Indice compuesto para buscar amistades de un usuario en cualquier direccion
CREATE INDEX idx_amistades_usuario ON amistades(id_solicitante, id_destinatario, estado);
