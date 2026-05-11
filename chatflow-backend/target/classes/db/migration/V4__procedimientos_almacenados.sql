-- ================================================================
-- ChatFlow - Migracion V4: Procedimientos Almacenados PL/pgSQL
-- ================================================================

-- ================================================================
-- FUNCION: Obtener o crear conversacion directa entre dos usuarios
-- Si ya existe una conversacion DIRECTA entre usuario_a y usuario_b la retorna
-- Si no existe, la crea e inserta ambos como participantes
-- ================================================================
CREATE OR REPLACE FUNCTION fn_obtener_o_crear_conversacion_directa(
    p_id_usuario_a BIGINT,
    p_id_usuario_b BIGINT
) RETURNS BIGINT AS $$
DECLARE
    v_id_conversacion BIGINT;
BEGIN
    -- Buscar conversacion directa existente entre los dos usuarios
    SELECT c.id INTO v_id_conversacion
    FROM conversaciones c
    INNER JOIN participantes_conversacion pa ON pa.id_conversacion = c.id AND pa.id_usuario = p_id_usuario_a
    INNER JOIN participantes_conversacion pb ON pb.id_conversacion = c.id AND pb.id_usuario = p_id_usuario_b
    WHERE c.tipo = 'DIRECTA'
      AND pa.fecha_salida IS NULL
      AND pb.fecha_salida IS NULL
    LIMIT 1;

    -- Si no existe, crear nueva conversacion
    IF v_id_conversacion IS NULL THEN
        -- Crear la conversacion
        INSERT INTO conversaciones (tipo, fecha_creacion, fecha_actualizacion)
        VALUES ('DIRECTA', NOW(), NOW())
        RETURNING id INTO v_id_conversacion;

        -- Agregar participante A
        INSERT INTO participantes_conversacion (id_conversacion, id_usuario, rol, fecha_ingreso, fecha_creacion, fecha_actualizacion)
        VALUES (v_id_conversacion, p_id_usuario_a, 'MIEMBRO', NOW(), NOW(), NOW());

        -- Agregar participante B
        INSERT INTO participantes_conversacion (id_conversacion, id_usuario, rol, fecha_ingreso, fecha_creacion, fecha_actualizacion)
        VALUES (v_id_conversacion, p_id_usuario_b, 'MIEMBRO', NOW(), NOW(), NOW());
    END IF;

    RETURN v_id_conversacion;
END;
$$ LANGUAGE plpgsql;

-- ================================================================
-- PROCEDIMIENTO: Marcar todos los mensajes no leidos como leidos
-- ================================================================
CREATE OR REPLACE PROCEDURE sp_marcar_conversacion_leida(
    p_id_conversacion BIGINT,
    p_id_usuario BIGINT
)
LANGUAGE plpgsql AS $$
BEGIN
    -- Insertar registros de lectura para mensajes que no tienen
    INSERT INTO lecturas_mensaje (id_mensaje, id_usuario, fecha_lectura)
    SELECT m.id, p_id_usuario, NOW()
    FROM mensajes m
    WHERE m.id_conversacion = p_id_conversacion
      AND m.id_remitente != p_id_usuario
      AND NOT EXISTS (
          SELECT 1 FROM lecturas_mensaje lm
          WHERE lm.id_mensaje = m.id AND lm.id_usuario = p_id_usuario
      );
END;
$$;

-- ================================================================
-- FUNCION: Obtener conversaciones de un usuario con ultimo mensaje
-- y conteo de mensajes no leidos
-- ================================================================
CREATE OR REPLACE FUNCTION fn_obtener_conversaciones_usuario(p_id_usuario BIGINT)
RETURNS TABLE(
    id_conversacion         BIGINT,
    tipo_conversacion       VARCHAR,
    nombre_mostrar          VARCHAR,
    avatar_mostrar          VARCHAR,
    ultimo_mensaje          TEXT,
    tipo_ultimo_mensaje     VARCHAR,
    fecha_ultimo_mensaje    TIMESTAMP,
    mensajes_no_leidos      BIGINT,
    id_otro_usuario         BIGINT,
    id_remitente_ultimo     BIGINT
) AS $$
BEGIN
    RETURN QUERY
    WITH conversaciones_usuario AS (
        -- Obtener todas las conversaciones donde participa el usuario
        SELECT pc.id_conversacion
        FROM participantes_conversacion pc
        WHERE pc.id_usuario = p_id_usuario
          AND pc.fecha_salida IS NULL
    ),
    ultimo_mensaje_por_conv AS (
        -- Obtener el ultimo mensaje de cada conversacion
        SELECT DISTINCT ON (m.id_conversacion)
            m.id_conversacion,
            m.contenido,
            m.tipo_mensaje,
            m.fecha_creacion,
            m.id_remitente
        FROM mensajes m
        WHERE m.id_conversacion IN (SELECT id_conversacion FROM conversaciones_usuario)
          AND m.eliminado_para_todos = FALSE
        ORDER BY m.id_conversacion, m.fecha_creacion DESC
    ),
    no_leidos AS (
        -- Contar mensajes no leidos por conversacion
        SELECT
            m.id_conversacion,
            COUNT(*) as cantidad
        FROM mensajes m
        WHERE m.id_conversacion IN (SELECT id_conversacion FROM conversaciones_usuario)
          AND m.id_remitente != p_id_usuario
          AND m.eliminado_para_todos = FALSE
          AND NOT EXISTS (
              SELECT 1 FROM lecturas_mensaje lm
              WHERE lm.id_mensaje = m.id AND lm.id_usuario = p_id_usuario
          )
        GROUP BY m.id_conversacion
    ),
    otro_usuario AS (
        -- Para conversaciones directas, obtener el otro usuario
        SELECT
            pc.id_conversacion,
            pc.id_usuario as id_otro,
            u.nombre_completo,
            u.url_avatar
        FROM participantes_conversacion pc
        INNER JOIN usuarios u ON u.id = pc.id_usuario
        WHERE pc.id_conversacion IN (
            SELECT cu.id_conversacion
            FROM conversaciones_usuario cu
            INNER JOIN conversaciones c ON c.id = cu.id_conversacion
            WHERE c.tipo = 'DIRECTA'
        )
        AND pc.id_usuario != p_id_usuario
        AND pc.fecha_salida IS NULL
    )
    SELECT
        c.id as id_conversacion,
        c.tipo as tipo_conversacion,
        COALESCE(c.nombre, ou.nombre_completo)::VARCHAR as nombre_mostrar,
        COALESCE(c.url_avatar, ou.url_avatar)::VARCHAR as avatar_mostrar,
        um.contenido as ultimo_mensaje,
        um.tipo_mensaje as tipo_ultimo_mensaje,
        um.fecha_creacion as fecha_ultimo_mensaje,
        COALESCE(nl.cantidad, 0) as mensajes_no_leidos,
        ou.id_otro as id_otro_usuario,
        um.id_remitente as id_remitente_ultimo
    FROM conversaciones c
    INNER JOIN conversaciones_usuario cu ON cu.id_conversacion = c.id
    LEFT JOIN ultimo_mensaje_por_conv um ON um.id_conversacion = c.id
    LEFT JOIN no_leidos nl ON nl.id_conversacion = c.id
    LEFT JOIN otro_usuario ou ON ou.id_conversacion = c.id
    ORDER BY um.fecha_creacion DESC NULLS LAST;
END;
$$ LANGUAGE plpgsql;

-- ================================================================
-- FUNCION: Verificar si dos usuarios son amigos (estado ACEPTADA)
-- ================================================================
CREATE OR REPLACE FUNCTION fn_son_amigos(
    p_id_usuario_a BIGINT,
    p_id_usuario_b BIGINT
) RETURNS BOOLEAN AS $$
DECLARE
    v_existe BOOLEAN;
BEGIN
    SELECT EXISTS(
        SELECT 1 FROM amistades
        WHERE estado = 'ACEPTADA'
          AND (
              (id_solicitante = p_id_usuario_a AND id_destinatario = p_id_usuario_b)
              OR
              (id_solicitante = p_id_usuario_b AND id_destinatario = p_id_usuario_a)
          )
    ) INTO v_existe;

    RETURN v_existe;
END;
$$ LANGUAGE plpgsql;

-- ================================================================
-- FUNCION: Verificar si un usuario esta bloqueado
-- ================================================================
CREATE OR REPLACE FUNCTION fn_esta_bloqueado(
    p_id_usuario BIGINT,
    p_id_otro_usuario BIGINT
) RETURNS BOOLEAN AS $$
DECLARE
    v_bloqueado BOOLEAN;
BEGIN
    SELECT EXISTS(
        SELECT 1 FROM amistades
        WHERE estado = 'BLOQUEADA'
          AND (
              (id_solicitante = p_id_usuario AND id_destinatario = p_id_otro_usuario)
              OR
              (id_solicitante = p_id_otro_usuario AND id_destinatario = p_id_usuario)
          )
    ) INTO v_bloqueado;

    RETURN v_bloqueado;
END;
$$ LANGUAGE plpgsql;

-- ================================================================
-- TRIGGER: Actualizar fecha_actualizacion automaticamente
-- ================================================================
CREATE OR REPLACE FUNCTION trg_actualizar_fecha()
RETURNS TRIGGER AS $$
BEGIN
    NEW.fecha_actualizacion = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Aplicar trigger a todas las tablas con fecha_actualizacion
CREATE TRIGGER trg_usuarios_fecha
    BEFORE UPDATE ON usuarios
    FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();

CREATE TRIGGER trg_amistades_fecha
    BEFORE UPDATE ON amistades
    FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();

CREATE TRIGGER trg_conversaciones_fecha
    BEFORE UPDATE ON conversaciones
    FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();

CREATE TRIGGER trg_participantes_fecha
    BEFORE UPDATE ON participantes_conversacion
    FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();

CREATE TRIGGER trg_mensajes_fecha
    BEFORE UPDATE ON mensajes
    FOR EACH ROW EXECUTE FUNCTION trg_actualizar_fecha();
