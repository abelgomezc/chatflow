# ChatFlow - Sistema de Mensajeria en Tiempo Real

Sistema de chat en tiempo real tipo WhatsApp Web, desarrollado con **Spring Boot 3** y **React 18**.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green)
![React](https://img.shields.io/badge/React-18-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-purple)

---

## Caracteristicas

### Mensajeria
- Chat en tiempo real (WebSocket + STOMP)
- Envio de imagenes y archivos (hasta 50MB)
- Mensajes de voz con grabacion desde navegador
- Indicador "escribiendo..."
- Reacciones con emojis
- Confirmacion de lectura

### Usuarios
- Autenticacion JWT (access + refresh token)
- Persistencia de sesion (no se pierde al refrescar)
- Avatares con iniciales coloreadas por defecto
- Sistema de amigos (solicitudes, aceptar, bloquear)
- Presencia online/offline en tiempo real

### Interfaz
- Modo claro/oscuro
- Responsive design
- Previsualización de imagenes
- Reproductor de audio integrado

---

## Arquitectura

```
┌─────────────────────────────────────────────────────────────────┐
│                         FRONTEND                                 │
│  React 18 + TypeScript + Vite + TailwindCSS + Zustand           │
│  Puerto: 5173                                                    │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP/WebSocket
┌────────────────────────────▼────────────────────────────────────┐
│                         BACKEND                                  │
│  Spring Boot 3.2.5 + Java 21 (Virtual Threads)                  │
│  Puerto: 8090                                                    │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐               │
│  │ REST API    │ │ WebSocket   │ │ JWT Auth    │               │
│  │ Controllers │ │ STOMP+SockJS│ │ Filter      │               │
│  └─────────────┘ └─────────────┘ └─────────────┘               │
└────────┬────────────────┬────────────────┬─────────────────────┘
         │                │                │
┌────────▼────────┐ ┌─────▼─────┐ ┌───────▼───────┐
│  PostgreSQL 16  │ │   Redis   │ │     MinIO     │
│  Base de datos  │ │   Cache   │ │  Archivos S3  │
│  Puerto: 5433   │ │  :6379    │ │  :9100/:9101  │
└─────────────────┘ └───────────┘ └───────────────┘
```

---

## Por que Docker?

**Docker NO es obligatorio**. La aplicacion se conecta a PostgreSQL, Redis y MinIO por TCP/IP.
No importa si estan en Docker o instalados localmente.

### Ventajas de usar Docker:
| Ventaja | Descripcion |
|---------|-------------|
| Instalacion rapida | Un comando levanta todo |
| Aislamiento | No contamina tu sistema |
| Portabilidad | Misma config en cualquier PC |
| Facil limpieza | Eliminas contenedor y listo |
| Consistencia | Misma version siempre |

### Alternativa SIN Docker:
Puedes instalar los servicios nativamente:

```bash
# Ubuntu - Instalar PostgreSQL
sudo apt install postgresql postgresql-contrib
sudo -u postgres createuser chatflow -P  # password: chatflow123
sudo -u postgres createdb chatflow -O chatflow

# Ubuntu - Instalar Redis
sudo apt install redis-server
sudo systemctl enable redis-server

# MinIO - Descargar binario
wget https://dl.min.io/server/minio/release/linux-amd64/minio
chmod +x minio
./minio server ~/minio-data --address ":9100" --console-address ":9101"
```

Luego ajusta `application.properties`:
```properties
# Cambiar puerto si usas PostgreSQL local (5432 en vez de 5433)
spring.datasource.url=jdbc:postgresql://localhost:5432/chatflow
```

---

## Requisitos Previos

### Ubuntu/Linux

```bash
# Java 21
sudo apt install openjdk-21-jdk

# Node.js 20+
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install nodejs

# Maven
sudo apt install maven

# Docker (opcional pero recomendado)
sudo apt install docker.io docker-compose
sudo usermod -aG docker $USER
# Cerrar sesion y volver a entrar

# Redis (si no usas Docker)
sudo apt install redis-server
sudo systemctl enable redis-server
```

### Windows

1. **Java 21**: [Adoptium](https://adoptium.net/)
   - Instalar y agregar a PATH
   - Verificar: `java -version`

2. **Node.js 20+**: [nodejs.org](https://nodejs.org/)
   - Verificar: `node -v` y `npm -v`

3. **Maven**: [maven.apache.org](https://maven.apache.org/download.cgi)
   - Extraer y agregar `bin` a PATH
   - Verificar: `mvn -v`

4. **Docker Desktop**: [docker.com](https://www.docker.com/products/docker-desktop/)
   - Habilitar WSL2 durante instalacion
   - Verificar: `docker --version`

---

## Instalacion

### 1. Clonar/Extraer el proyecto

```bash
# Desde git
git clone <url> chatflow
cd chatflow

# Desde ZIP
unzip chatflow.zip
cd chatflow
```

### 2. Instalar dependencias del Frontend

```bash
cd chatflow-ui
npm install
cd ..
```

### 3. Compilar Backend (opcional)

```bash
cd chatflow-backend
mvn clean package -DskipTests
cd ..
```

---

## Levantar el Sistema

### Ubuntu/Linux

```bash
# Dar permisos (solo primera vez)
chmod +x start-chatflow.sh stop-chatflow.sh

# Iniciar todo
./start-chatflow.sh

# Detener todo
./stop-chatflow.sh
```

### Windows (CMD o PowerShell)

```cmd
:: Iniciar todo
start-chatflow.bat

:: Detener todo
stop-chatflow.bat
```

---

## URLs y Credenciales

| Servicio | URL | Descripcion |
|----------|-----|-------------|
| Frontend | http://localhost:5173 | Aplicacion web |
| Backend API | http://localhost:8090 | REST API |
| MinIO Console | http://localhost:9101 | Administrar archivos |

### Usuarios de Prueba

| Usuario | Contrasena | Nombre |
|---------|------------|--------|
| juan.perez | Password123 | Juan Perez |
| maria.garcia | Password123 | Maria Garcia |
| carlos.lopez | Password123 | Carlos Lopez |
| ana.martinez | Password123 | Ana Martinez |

### Credenciales de Servicios

| Servicio | Usuario | Contrasena |
|----------|---------|------------|
| PostgreSQL | chatflow | chatflow123 |
| MinIO | chatflow | chatflow123 |

---

## Estructura del Proyecto

```
chatflow/
├── chatflow-backend/           # Spring Boot Backend
│   ├── src/main/java/com/chatflow/
│   │   ├── auth/              # Autenticacion JWT
│   │   ├── user/              # Usuarios y perfiles
│   │   ├── friend/            # Sistema de amigos
│   │   ├── message/           # Mensajes y conversaciones
│   │   ├── file/              # Subida de archivos
│   │   ├── presence/          # Online/Offline
│   │   ├── websocket/         # Configuracion WebSocket
│   │   └── common/            # Entidades base, excepciones
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/      # Migraciones Flyway
│   └── pom.xml
│
├── chatflow-ui/                # React Frontend
│   ├── src/
│   │   ├── api/               # Clientes HTTP
│   │   ├── components/        # Componentes reutilizables
│   │   ├── hooks/             # Custom hooks (useAuth, useWebSocket...)
│   │   ├── pages/             # Paginas (Chat, Login, Settings...)
│   │   ├── store/             # Zustand stores
│   │   ├── types/             # TypeScript interfaces
│   │   └── utils/             # Utilidades
│   ├── package.json
│   └── vite.config.ts
│
├── docker-compose.yml          # Servicios Docker
├── start-chatflow.sh           # Script inicio Linux
├── stop-chatflow.sh            # Script parar Linux
├── start-chatflow.bat          # Script inicio Windows
├── stop-chatflow.bat           # Script parar Windows
└── README.md
```

---

## Puertos Utilizados

| Puerto | Servicio | Modificable en |
|--------|----------|----------------|
| 5173 | Frontend (Vite) | vite.config.ts |
| 8090 | Backend (Spring Boot) | application.properties |
| 5433 | PostgreSQL (Docker) | docker-compose.yml |
| 6379 | Redis | application.properties |
| 9100 | MinIO API | docker-compose.yml |
| 9101 | MinIO Console | docker-compose.yml |

---

## Base de Datos

### Tablas Principales

| Tabla | Descripcion |
|-------|-------------|
| usuarios | Usuarios del sistema |
| tokens_refresco | JWT refresh tokens |
| amistades | Relaciones de amistad |
| conversaciones | Chats (directos/grupos) |
| participantes_conversacion | Miembros de cada chat |
| mensajes | Mensajes enviados |
| lecturas_mensaje | Confirmaciones de lectura |
| reacciones_mensaje | Emojis en mensajes |

### Migraciones Flyway

```
V1__init_usuarios_auth.sql      - Usuarios y tokens
V2__amistades.sql               - Sistema de amigos
V3__conversaciones_mensajes.sql - Chats y mensajes
V4__procedimientos.sql          - Stored procedures
V5__datos_iniciales.sql         - Usuarios de prueba
V6__audio_reacciones.sql        - Audio y reacciones
V7__fix_reacciones.sql          - Correcciones
```

---

## WebSocket - Endpoints

### Conexion
```javascript
const socket = new SockJS('http://localhost:8090/ws');
const client = Stomp.over(socket);
client.connect({ Authorization: 'Bearer ' + token }, onConnect);
```

### Topicos (Suscripciones)

| Topico | Descripcion |
|--------|-------------|
| `/topic/conversation/{id}` | Nuevos mensajes |
| `/topic/conversation/{id}/typing` | Indicador escribiendo |
| `/topic/conversation/{id}/read` | Confirmaciones lectura |
| `/topic/conversation/{id}/reactions` | Reacciones emoji |
| `/topic/user/{id}/presence` | Online/Offline |

### Destinos (Enviar)

| Destino | Descripcion |
|---------|-------------|
| `/app/chat.send` | Enviar mensaje |
| `/app/chat.typing` | Notificar escribiendo |
| `/app/chat.read` | Marcar como leido |
| `/app/chat.reaction` | Agregar reaccion |
| `/app/chat.reaction.remove` | Quitar reaccion |

---

## API REST - Endpoints Principales

### Autenticacion
```
POST /api/v1/auth/register    - Registrar usuario
POST /api/v1/auth/login       - Iniciar sesion
POST /api/v1/auth/refresh     - Refrescar token
POST /api/v1/auth/logout      - Cerrar sesion
```

### Usuarios
```
GET  /api/v1/users/me         - Perfil actual
PUT  /api/v1/users/me         - Actualizar perfil
GET  /api/v1/users/search     - Buscar usuarios
```

### Conversaciones
```
GET  /api/v1/conversations                    - Listar chats
POST /api/v1/conversations/direct/{userId}    - Crear chat directo
GET  /api/v1/conversations/{id}/messages      - Obtener mensajes
```

### Archivos
```
POST /api/v1/files/upload     - Subir archivo
```

---

## Solucion de Problemas

### Error: "Puerto en uso"
```bash
# Linux
sudo lsof -i :PUERTO
sudo kill -9 PID

# Windows
netstat -ano | findstr :PUERTO
taskkill /PID NUMERO /F
```

### Error: "Docker no encontrado"
- Instalar Docker y asegurar que este corriendo
- Windows: Abrir Docker Desktop antes de ejecutar

### Error: "Java no encontrado"
```bash
java -version  # Debe mostrar Java 21
```

### Error: "CORS" en navegador
- Verificar que el backend este corriendo en puerto 8090
- El proxy de Vite redirige `/api` automaticamente

### Backend no inicia
```bash
# Ver logs
tail -f /tmp/chatflow-backend.log  # Linux
type %TEMP%\chatflow-backend.log   # Windows
```

### Base de datos no conecta
```bash
# Verificar PostgreSQL
docker ps  # Debe mostrar contenedor postgres
docker logs chatflow-postgres  # Ver errores
```

---

## Desarrollo

### Backend con Hot Reload
```bash
cd chatflow-backend
mvn spring-boot:run
```

### Frontend con Hot Reload
```bash
cd chatflow-ui
npm run dev
```

### Ejecutar tests
```bash
# Backend
cd chatflow-backend
mvn test

# Frontend
cd chatflow-ui
npm run test
```

---

## Tecnologias y Versiones

### Backend (pom.xml)
| Tecnologia | Version Exacta | Uso |
|------------|----------------|-----|
| Java | 21 | Lenguaje + Virtual Threads |
| Spring Boot | 3.2.5 | Framework web |
| Spring Security | 6.2.x | Autenticacion |
| Spring WebSocket | 6.1.x | Tiempo real |
| PostgreSQL | 16 | Base de datos |
| Redis | 7.x | Cache/Presencia |
| MinIO Client | 8.5.9 | Almacenamiento S3 |
| Flyway | 10.10.0 | Migraciones DB |
| Lombok | 1.18.32 | Reducir boilerplate |
| MapStruct | 1.5.5.Final | DTO mapping |
| JJWT | 0.12.5 | Tokens JWT |

### Frontend (package.json)
| Tecnologia | Version Exacta | Uso |
|------------|----------------|-----|
| React | 18.3.1 | UI Library |
| TypeScript | 5.4.5 | Tipado estatico |
| Vite | 5.2.11 | Build tool |
| TailwindCSS | 3.4.3 | Estilos |
| Zustand | 4.5.2 | Estado global |
| TanStack Query | 5.40.0 | Cache servidor |
| React Router | 6.23.1 | Navegacion |
| React Hook Form | 7.51.4 | Formularios |
| Zod | 3.23.8 | Validacion |
| Axios | 1.6.8 | HTTP client |
| STOMP.js | 7.0.0 | WebSocket STOMP |
| SockJS Client | 1.6.1 | WebSocket fallback |

### Infraestructura
| Servicio | Version | Puerto Docker | Puerto Local |
|----------|---------|---------------|--------------|
| PostgreSQL | 16 | 5433 | 5432 |
| Redis | 7.x | 6379 | 6379 |
| MinIO | Latest | 9100/9101 | 9000/9001 |

> **Nota:** Para instalacion local sin Docker, ver [INSTALACION_LOCAL.md](./INSTALACION_LOCAL.md)

---

## Licencia

Proyecto personal para portafolio.

---

## Autor

Abel Gomez
# chatflow
