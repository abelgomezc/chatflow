# ChatFlow - Guia Completa de Instalacion y Despliegue Local

Sistema de mensajeria en tiempo real tipo WhatsApp Web.

## Tabla de Contenidos

1. [Tecnologias y Versiones](#tecnologias-y-versiones)
2. [Arquitectura](#arquitectura)
3. [Requisitos Previos](#requisitos-previos)
4. [Instalacion en Ubuntu/Debian](#instalacion-en-ubuntudebian)
5. [Instalacion en Windows](#instalacion-en-windows)
6. [Iniciar el Proyecto](#iniciar-el-proyecto)
7. [Detener el Proyecto](#detener-el-proyecto)
8. [Contenedores Docker](#contenedores-docker)
9. [Usuarios de Prueba](#usuarios-de-prueba)
10. [Endpoints de la API](#endpoints-de-la-api)
11. [Solucion de Problemas](#solucion-de-problemas)

---

## Tecnologias y Versiones

### Backend
| Tecnologia | Version | Descripcion |
|------------|---------|-------------|
| Java | 21 | JDK con Virtual Threads |
| Spring Boot | 3.2.5 | Framework principal |
| Spring Security | 6.x | Autenticacion JWT |
| Spring WebSocket | 6.x | STOMP + SockJS |
| Spring Data JPA | 3.2.x | ORM con Hibernate |
| Flyway | 10.10.0 | Migraciones de BD |
| PostgreSQL Driver | 42.7.x | Conector JDBC |
| Redis (Lettuce) | 6.3.x | Cliente Redis |
| MinIO SDK | 8.5.9 | Cliente S3 |
| JJWT | 0.12.5 | Tokens JWT |
| Lombok | 1.18.32 | Reduccion de boilerplate |
| MapStruct | 1.5.5 | Mapeo de DTOs |

### Frontend
| Tecnologia | Version | Descripcion |
|------------|---------|-------------|
| React | 18.3.1 | UI Library |
| TypeScript | 5.4.x | Tipado estatico |
| Vite | 5.4.x | Build tool |
| TailwindCSS | 3.4.x | Estilos CSS |
| Zustand | 4.5.2 | Estado global |
| TanStack Query | 5.40.0 | Server state |
| @stomp/stompjs | 7.0.0 | Cliente STOMP |
| sockjs-client | 1.6.1 | WebSocket fallback |
| react-hook-form | 7.51.x | Formularios |
| zod | 3.23.8 | Validacion |
| axios | 1.6.8 | HTTP client |
| react-hot-toast | 2.4.x | Notificaciones |

### Infraestructura
| Servicio | Version | Puerto | Descripcion |
|----------|---------|--------|-------------|
| PostgreSQL | 16 | 5433 | Base de datos (Docker) |
| Redis | 6.x / 7.x | 6379 | Cache y presencia |
| MinIO | Latest | 9100/9101 | Almacenamiento S3 (Docker) |

---

## Arquitectura

```
+------------------+     +------------------+     +------------------+
|                  |     |                  |     |                  |
|  React Frontend  |<--->|  Spring Backend  |<--->|   PostgreSQL     |
|  (localhost:5173)|     |  (localhost:8090)|     |   (Docker:5433)  |
|                  |     |                  |     |                  |
+------------------+     +--------+---------+     +------------------+
                                 |
                    +------------+------------+
                    |            |            |
              +-----v----+ +-----v----+ +-----v----+
              |          | |          | |          |
              |  Redis   | |  MinIO   | | WebSocket|
              |  :6379   | | :9100/01 | |  /ws     |
              |          | |          | |          |
              +----------+ +----------+ +----------+
```

---

## Requisitos Previos

### Software Necesario
- Docker y Docker Compose
- Node.js 20+
- Java 21+
- Maven 3.6+ (o usar el wrapper incluido)
- Redis 6+ (instalado nativamente o via Docker)

---

## Instalacion en Ubuntu/Debian

### 1. Instalar Java 21

```bash
sudo apt update
sudo apt install -y openjdk-21-jdk
java -version
```

### 2. Instalar Node.js 20

```bash
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install -y nodejs
node -v && npm -v
```

### 3. Instalar Docker

```bash
# Instalar Docker
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER

# Reiniciar sesion o ejecutar
newgrp docker

# Verificar
docker --version
```

### 4. Instalar Redis (nativo)

```bash
sudo apt install -y redis-server
sudo systemctl start redis-server
sudo systemctl enable redis-server
redis-cli ping  # Debe responder PONG
```

### 5. Clonar y Configurar el Proyecto

```bash
cd /home/uservdi/Repositories
# Si no existe, clonar el repositorio
# git clone <url> chatflow

cd chatflow
```

---

## Instalacion en Windows

### 1. Instalar Java 21

1. Descargar OpenJDK 21 de https://adoptium.net/
2. Ejecutar instalador
3. Verificar: `java -version`

### 2. Instalar Node.js 20

1. Descargar de https://nodejs.org/
2. Ejecutar instalador
3. Verificar: `node -v && npm -v`

### 3. Instalar Docker Desktop

1. Descargar de https://www.docker.com/products/docker-desktop/
2. Instalar y reiniciar
3. Habilitar WSL2 si se solicita

### 4. Instalar Redis

**Opcion A: Memurai (recomendado)**
- Descargar de https://www.memurai.com/
- Instalar como servicio

**Opcion B: Redis en Docker**
```powershell
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

---

## Iniciar el Proyecto

### Paso 1: Iniciar Contenedores Docker

```bash
# PostgreSQL (puerto 5433 para evitar conflictos)
docker run -d \
  --name chatflow-postgres \
  -e POSTGRES_USER=chatflow \
  -e POSTGRES_PASSWORD=chatflow123 \
  -e POSTGRES_DB=chatflow \
  -p 5433:5432 \
  postgres:16-alpine

# MinIO (S3 compatible)
docker run -d \
  --name minio-chatflow \
  -e MINIO_ROOT_USER=chatflow \
  -e MINIO_ROOT_PASSWORD=chatflow123 \
  -p 9100:9000 \
  -p 9101:9001 \
  -v ~/minio-data:/data \
  minio/minio server /data --console-address ":9001"

# Esperar que inicien
sleep 5

# Crear buckets en MinIO
docker run --rm --network host minio/mc alias set chatflow http://localhost:9100 chatflow chatflow123
docker run --rm --network host minio/mc mb chatflow/chatflow-files --ignore-existing
docker run --rm --network host minio/mc mb chatflow/chatflow-thumbnails --ignore-existing
docker run --rm --network host minio/mc anonymous set public chatflow/chatflow-files
docker run --rm --network host minio/mc anonymous set public chatflow/chatflow-thumbnails
```

### Paso 2: Verificar Redis

```bash
redis-cli ping
# Debe responder: PONG
```

### Paso 3: Iniciar Backend

```bash
cd /home/uservdi/Repositories/chatflow/chatflow-backend

# Compilar y ejecutar
mvn spring-boot:run

# O en background:
nohup mvn spring-boot:run > /tmp/chatflow-backend.log 2>&1 &

# Verificar que inicio (esperar ~30 segundos)
curl http://localhost:8090/actuator/health
```

### Paso 4: Iniciar Frontend

```bash
cd /home/uservdi/Repositories/chatflow/chatflow-ui

# Instalar dependencias (solo la primera vez)
npm install

# Iniciar servidor de desarrollo
npm run dev

# O en background:
nohup npm run dev > /tmp/chatflow-frontend.log 2>&1 &
```

### Paso 5: Acceder a la Aplicacion

- **Frontend**: http://localhost:5173
- **Backend API**: http://localhost:8090
- **MinIO Console**: http://localhost:9101 (chatflow/chatflow123)

---

## Detener el Proyecto

### Detener Frontend

```bash
# Si esta en foreground: Ctrl+C

# Si esta en background:
pkill -f "vite"
# o
pkill -f "npm run dev"
```

### Detener Backend

```bash
# Si esta en foreground: Ctrl+C

# Si esta en background:
pkill -f "spring-boot:run"
# o
pkill -f "chatflow-backend"
```

### Detener Contenedores Docker

```bash
# Detener
docker stop chatflow-postgres minio-chatflow

# Detener y eliminar
docker rm -f chatflow-postgres minio-chatflow

# Ver contenedores activos
docker ps
```

### Detener Redis (si es nativo)

```bash
sudo systemctl stop redis-server
```

### Detener Todo (Script)

```bash
#!/bin/bash
echo "Deteniendo ChatFlow..."

# Frontend
pkill -f "vite" 2>/dev/null

# Backend
pkill -f "spring-boot:run" 2>/dev/null

# Docker containers
docker stop chatflow-postgres minio-chatflow 2>/dev/null

echo "ChatFlow detenido."
```

---

## Contenedores Docker

### Contenedores Creados para ChatFlow

| Nombre | Imagen | Puertos | Proposito |
|--------|--------|---------|-----------|
| `chatflow-postgres` | postgres:16-alpine | 5433:5432 | Base de datos principal |
| `minio-chatflow` | minio/minio | 9100:9000, 9101:9001 | Almacenamiento de archivos |

### Comandos Utiles Docker

```bash
# Ver contenedores de ChatFlow
docker ps -a | grep chatflow

# Ver logs de PostgreSQL
docker logs chatflow-postgres

# Ver logs de MinIO
docker logs minio-chatflow

# Conectarse a PostgreSQL
docker exec -it chatflow-postgres psql -U chatflow -d chatflow

# Reiniciar contenedores
docker restart chatflow-postgres minio-chatflow

# Eliminar todo y empezar de cero
docker rm -f chatflow-postgres minio-chatflow
rm -rf ~/minio-data
```

### Volumenes y Datos

| Contenedor | Volumen | Ubicacion Host |
|------------|---------|----------------|
| minio-chatflow | /data | ~/minio-data |
| chatflow-postgres | PostgreSQL data | Docker volume interno |

---

## Usuarios de Prueba

Las migraciones Flyway crean estos usuarios de prueba:

| Usuario | Contrasena | Email |
|---------|------------|-------|
| juan.perez | Password123 | juan@chatflow.com |
| maria.garcia | Password123 | maria@chatflow.com |
| carlos.lopez | Password123 | carlos@chatflow.com |
| ana.martinez | Password123 | ana@chatflow.com |

**Nota**: La contrasena tiene P mayuscula.

---

## Endpoints de la API

### Autenticacion
| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| POST | /api/v1/auth/register | Registrar usuario |
| POST | /api/v1/auth/login | Iniciar sesion |
| POST | /api/v1/auth/refresh | Refrescar token |
| POST | /api/v1/auth/logout | Cerrar sesion |

### Usuarios
| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | /api/v1/usuarios/yo | Obtener perfil |
| PUT | /api/v1/usuarios/yo | Actualizar perfil |
| PUT | /api/v1/usuarios/yo/avatar | Actualizar avatar |
| GET | /api/v1/usuarios/buscar | Buscar usuarios |

### Amigos
| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | /api/v1/friends | Listar amigos |
| POST | /api/v1/friends/request/{userId} | Enviar solicitud |
| POST | /api/v1/friends/accept/{userId} | Aceptar solicitud |
| DELETE | /api/v1/friends/{userId} | Eliminar amigo |

### Conversaciones
| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | /api/v1/conversations | Listar conversaciones |
| POST | /api/v1/conversations/direct/{userId} | Crear chat directo |
| GET | /api/v1/conversations/{id}/messages | Obtener mensajes |

### Archivos
| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| POST | /api/v1/files/upload | Subir archivo |

### WebSocket
| Destino | Descripcion |
|---------|-------------|
| /app/chat.send | Enviar mensaje |
| /app/chat.typing | Indicador de escritura |
| /app/chat.read | Marcar como leido |
| /topic/conversation/{id} | Suscripcion a chat |

---

## Solucion de Problemas

### Error: Puerto en uso

```bash
# Ver que proceso usa el puerto
sudo lsof -i :8090
sudo lsof -i :5173
sudo lsof -i :5433

# Matar proceso
sudo kill -9 <PID>
```

### Error: Docker container ya existe

```bash
# Eliminar container existente
docker rm -f chatflow-postgres
docker rm -f minio-chatflow

# Volver a crear
# (ejecutar comandos de docker run)
```

### Error: Conexion a PostgreSQL rechazada

```bash
# Verificar que el container esta corriendo
docker ps | grep chatflow-postgres

# Ver logs del container
docker logs chatflow-postgres

# Reiniciar container
docker restart chatflow-postgres
```

### Error: Redis connection refused

```bash
# Verificar Redis
redis-cli ping

# Si no responde, iniciar Redis
sudo systemctl start redis-server
```

### Error: WebSocket desconectandose constantemente

- Verificar que el backend este corriendo
- Verificar la consola del navegador para errores
- Limpiar cache del navegador (Ctrl+Shift+Delete)

### Error: Archivos no se suben

```bash
# Verificar MinIO
curl http://localhost:9100/minio/health/live

# Verificar buckets existen
docker run --rm --network host minio/mc ls chatflow/
```

### Logs Utiles

```bash
# Backend logs
tail -f /tmp/chatflow-backend.log

# Frontend logs
tail -f /tmp/chatflow-frontend.log

# PostgreSQL logs
docker logs -f chatflow-postgres

# MinIO logs
docker logs -f minio-chatflow
```

---

## Scripts de Inicio Rapido

### start-chatflow.sh (Linux/macOS)

```bash
#!/bin/bash
set -e

echo "=== Iniciando ChatFlow ==="

# Verificar Docker
if ! docker info > /dev/null 2>&1; then
    echo "Error: Docker no esta corriendo"
    exit 1
fi

# Iniciar containers
echo "Iniciando PostgreSQL..."
docker start chatflow-postgres 2>/dev/null || \
docker run -d --name chatflow-postgres \
  -e POSTGRES_USER=chatflow \
  -e POSTGRES_PASSWORD=chatflow123 \
  -e POSTGRES_DB=chatflow \
  -p 5433:5432 postgres:16-alpine

echo "Iniciando MinIO..."
docker start minio-chatflow 2>/dev/null || \
docker run -d --name minio-chatflow \
  -e MINIO_ROOT_USER=chatflow \
  -e MINIO_ROOT_PASSWORD=chatflow123 \
  -p 9100:9000 -p 9101:9001 \
  -v ~/minio-data:/data \
  minio/minio server /data --console-address ":9001"

# Verificar Redis
if ! redis-cli ping > /dev/null 2>&1; then
    echo "Iniciando Redis..."
    sudo systemctl start redis-server
fi

sleep 3

# Iniciar Backend
echo "Iniciando Backend..."
cd /home/uservdi/Repositories/chatflow/chatflow-backend
nohup mvn spring-boot:run > /tmp/chatflow-backend.log 2>&1 &

# Esperar backend
echo "Esperando backend..."
until curl -s http://localhost:8090/actuator/health > /dev/null; do
    sleep 2
done

# Iniciar Frontend
echo "Iniciando Frontend..."
cd /home/uservdi/Repositories/chatflow/chatflow-ui
nohup npm run dev > /tmp/chatflow-frontend.log 2>&1 &

sleep 3

echo ""
echo "=== ChatFlow Iniciado ==="
echo "Frontend: http://localhost:5173"
echo "Backend:  http://localhost:8090"
echo "MinIO:    http://localhost:9101"
echo ""
echo "Usuario: juan.perez / Password123"
```

### stop-chatflow.sh (Linux/macOS)

```bash
#!/bin/bash
echo "=== Deteniendo ChatFlow ==="

pkill -f "vite" 2>/dev/null && echo "Frontend detenido"
pkill -f "spring-boot:run" 2>/dev/null && echo "Backend detenido"
docker stop chatflow-postgres minio-chatflow 2>/dev/null && echo "Containers detenidos"

echo "=== ChatFlow Detenido ==="
```

---

## Estructura del Proyecto

```
chatflow/
├── chatflow-backend/
│   ├── src/main/java/com/chatflow/
│   │   ├── ChatFlowApplication.java
│   │   ├── auth/          # JWT, Login, Register
│   │   ├── user/          # Perfil, Settings
│   │   ├── friend/        # Amistades
│   │   ├── message/       # Mensajes, Conversaciones
│   │   ├── file/          # Upload MinIO
│   │   ├── presence/      # Online/Offline Redis
│   │   ├── websocket/     # STOMP Config
│   │   └── common/        # BaseEntity, Excepciones
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/  # Flyway SQL
│   └── pom.xml
│
├── chatflow-ui/
│   ├── src/
│   │   ├── api/           # Axios services
│   │   ├── components/ui/ # Button, Input, Avatar
│   │   ├── hooks/         # useAuth, useWebSocket
│   │   ├── pages/         # Login, Chat, Friends
│   │   ├── store/         # Zustand stores
│   │   ├── types/         # TypeScript interfaces
│   │   └── utils/         # Helpers
│   ├── package.json
│   ├── vite.config.ts
│   └── tailwind.config.js
│
├── SETUP_LOCAL.md         # Esta documentacion
├── start-all.sh           # Script inicio Linux
└── start-all.ps1          # Script inicio Windows
```

---


