-- ================================================================
-- ChatFlow - Migracion V5: Datos Iniciales de Prueba
-- 4 usuarios con amistades y conversaciones de ejemplo
-- Contrasena para todos: "password123" (hash BCrypt)
-- ================================================================

-- Insertar usuarios de prueba
-- Password: password123 (BCrypt hash con strength 12)
INSERT INTO usuarios (nombre_usuario, correo, contrasena_hash, nombre_completo, biografia, mensaje_estado, tema)
VALUES
    ('juan.perez', 'juan@chatflow.com',
     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G4HBvqPJvK.Kwe',
     'Juan Perez', 'Desarrollador de software', 'Disponible', 'claro'),

    ('maria.garcia', 'maria@chatflow.com',
     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G4HBvqPJvK.Kwe',
     'Maria Garcia', 'Disenadora UX/UI', 'En reunion', 'oscuro'),

    ('carlos.lopez', 'carlos@chatflow.com',
     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G4HBvqPJvK.Kwe',
     'Carlos Lopez', 'Product Manager', 'Trabajando desde casa', 'sistema'),

    ('ana.martinez', 'ana@chatflow.com',
     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G4HBvqPJvK.Kwe',
     'Ana Martinez', 'QA Engineer', 'Almorzando', 'claro');

-- Crear amistades entre usuarios
-- Juan (1) es amigo de Maria (2) y Carlos (3)
INSERT INTO amistades (id_solicitante, id_destinatario, estado)
VALUES
    (1, 2, 'ACEPTADA'),
    (1, 3, 'ACEPTADA'),
    (2, 3, 'ACEPTADA'),
    (3, 4, 'ACEPTADA'),
    (4, 1, 'PENDIENTE');  -- Ana envio solicitud a Juan (pendiente)

-- Crear conversacion directa entre Juan y Maria
INSERT INTO conversaciones (tipo) VALUES ('DIRECTA');

INSERT INTO participantes_conversacion (id_conversacion, id_usuario, rol)
VALUES
    (1, 1, 'MIEMBRO'),
    (1, 2, 'MIEMBRO');

-- Insertar mensajes de ejemplo en la conversacion
INSERT INTO mensajes (id_conversacion, id_remitente, contenido, tipo_mensaje)
VALUES
    (1, 1, 'Hola Maria! Como estas?', 'TEXTO'),
    (1, 2, 'Hola Juan! Todo bien, trabajando en el nuevo diseno. Tu que tal?', 'TEXTO'),
    (1, 1, 'Muy bien! Estoy terminando el modulo de chat', 'TEXTO'),
    (1, 2, 'Genial! Cuando lo tengas listo me avisas para probarlo', 'TEXTO'),
    (1, 1, 'Perfecto! Te escribo mas tarde', 'TEXTO');

-- Marcar algunos mensajes como leidos
INSERT INTO lecturas_mensaje (id_mensaje, id_usuario)
VALUES
    (1, 2),
    (2, 1),
    (3, 2),
    (4, 1);
-- El mensaje 5 queda sin leer por Maria

-- Crear conversacion directa entre Juan y Carlos
INSERT INTO conversaciones (tipo) VALUES ('DIRECTA');

INSERT INTO participantes_conversacion (id_conversacion, id_usuario, rol)
VALUES
    (2, 1, 'MIEMBRO'),
    (2, 3, 'MIEMBRO');

INSERT INTO mensajes (id_conversacion, id_remitente, contenido, tipo_mensaje)
VALUES
    (2, 3, 'Hey Juan, tenemos reunion manana a las 10', 'TEXTO'),
    (2, 1, 'Perfecto, ahi estare', 'TEXTO');

-- Crear un grupo de ejemplo
INSERT INTO conversaciones (tipo, nombre, descripcion, id_creador)
VALUES ('GRUPO', 'Equipo de Desarrollo', 'Grupo para coordinar el proyecto ChatFlow', 1);

INSERT INTO participantes_conversacion (id_conversacion, id_usuario, rol)
VALUES
    (3, 1, 'ADMIN'),
    (3, 2, 'MIEMBRO'),
    (3, 3, 'MIEMBRO');

INSERT INTO mensajes (id_conversacion, id_remitente, contenido, tipo_mensaje)
VALUES
    (3, 1, 'Bienvenidos al grupo del equipo!', 'SISTEMA'),
    (3, 2, 'Gracias por agregarme!', 'TEXTO'),
    (3, 3, 'Excelente, ahora podemos coordinar mejor', 'TEXTO');
