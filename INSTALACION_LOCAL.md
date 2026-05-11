# ChatFlow - Instalacion Local (Sin Docker)

Guia para instalar y ejecutar ChatFlow sin usar Docker, instalando todos los servicios nativamente.

---

## Versiones de Tecnologias

### Backend (Java/Spring)

| Tecnologia | Version | Archivo de referencia |
|------------|---------|----------------------|
| Java | 21 | pom.xml |
| Spring Boot | 3.2.5 | pom.xml |
| Spring Security | 6.2.x | (incluido en Spring Boot) |
| Spring WebSocket | 6.1.x | (incluido en Spring Boot) |
| PostgreSQL Driver | 42.7.x | (incluido en Spring Boot) |
| Flyway | 10.10.0 | pom.xml |
| Lombok | 1.18.32 | pom.xml |
| MapStruct | 1.5.5.Final | pom.xml |
| JJWT (JWT) | 0.12.5 | pom.xml |
| MinIO Client | 8.5.9 | pom.xml |

### Frontend (React/TypeScript)

| Tecnologia | Version | Archivo de referencia |
|------------|---------|----------------------|
| React | 18.3.1 | package.json |
| TypeScript | 5.4.5 | package.json |
| Vite | 5.2.11 | package.json |
| TailwindCSS | 3.4.3 | package.json |
| Zustand | 4.5.2 | package.json |
| TanStack Query | 5.40.0 | package.json |
| React Router | 6.23.1 | package.json |
| React Hook Form | 7.51.4 | package.json |
| Zod | 3.23.8 | package.json |
| Axios | 1.6.8 | package.json |
| STOMP.js | 7.0.0 | package.json |
| SockJS Client | 1.6.1 | package.json |

### Infraestructura

| Servicio | Version Recomendada | Puerto |
|----------|---------------------|--------|
| PostgreSQL | 16.x | 5432 |
| Redis | 7.x | 6379 |
| MinIO | Latest | 9000 (API), 9001 (Console) |

---

## Instalacion en Ubuntu/Linux

### 1. PostgreSQL 16

```bash
# Agregar repositorio oficial
sudo sh -c 'echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" > /etc/apt/sources.list.d/pgdg.list'
wget --quiet -O - https://www.postgresql.org/media/keys/ACCC4CF8.asc | sudo apt-key add -
sudo apt update

# Instalar PostgreSQL 16
sudo apt install postgresql-16 postgresql-contrib-16

# Iniciar servicio
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Crear usuario y base de datos
sudo -u postgres psql << EOF
CREATE USER chatflow WITH PASSWORD 'chatflow123';
CREATE DATABASE chatflow OWNER chatflow;
GRANT ALL PRIVILEGES ON DATABASE chatflow TO chatflow;
\c chatflow
GRANT ALL ON SCHEMA public TO chatflow;
EOF

# Verificar conexion
psql -h localhost -U chatflow -d chatflow -c "SELECT 1"
```

### 2. Redis 7

```bash
# Agregar repositorio oficial
curl -fsSL https://packages.redis.io/gpg | sudo gpg --dearmor -o /usr/share/keyrings/redis-archive-keyring.gpg
echo "deb [signed-by=/usr/share/keyrings/redis-archive-keyring.gpg] https://packages.redis.io/deb $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/redis.list
sudo apt update

# Instalar Redis
sudo apt install redis

# Iniciar servicio
sudo systemctl start redis-server
sudo systemctl enable redis-server

# Verificar
redis-cli ping
# Debe responder: PONG
```

### 3. MinIO

```bash
# Descargar binario
wget https://dl.min.io/server/minio/release/linux-amd64/minio
chmod +x minio
sudo mv minio /usr/local/bin/

# Crear directorio de datos
mkdir -p ~/minio-data

# Ejecutar MinIO (en terminal separada o como servicio)
MINIO_ROOT_USER=chatflow MINIO_ROOT_PASSWORD=chatflow123 \
  minio server ~/minio-data --address ":9000" --console-address ":9001"
```

**Crear como servicio systemd (opcional):**

```bash
sudo tee /etc/systemd/system/minio.service << EOF
[Unit]
Description=MinIO Object Storage
After=network.target

[Service]
User=$USER
Environment="MINIO_ROOT_USER=chatflow"
Environment="MINIO_ROOT_PASSWORD=chatflow123"
ExecStart=/usr/local/bin/minio server $HOME/minio-data --address ":9000" --console-address ":9001"
Restart=always

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl start minio
sudo systemctl enable minio
```

**Crear buckets:**
1. Abrir http://localhost:9001
2. Login: chatflow / chatflow123
3. Buckets > Create Bucket > `chatflow-files`
4. Buckets > Create Bucket > `chatflow-thumbnails`

---

## Instalacion en Windows

### 1. PostgreSQL 16

**Descargar:** https://www.postgresql.org/download/windows/

1. Ejecutar instalador EDB
2. Seleccionar componentes:
   - PostgreSQL Server
   - pgAdmin 4
   - Command Line Tools
3. Directorio de datos: `C:\Program Files\PostgreSQL\16\data`
4. Password superusuario: (anotar)
5. Puerto: **5432** (dejar por defecto)
6. Locale: Spanish, Spain o Default
7. Completar instalacion

**Crear base de datos:**

Abrir pgAdmin 4 o SQL Shell (psql):

```sql
-- Si usas psql, primero conectar:
-- Server: localhost
-- Database: postgres
-- Port: 5432
-- Username: postgres
-- Password: (la que pusiste)

CREATE USER chatflow WITH PASSWORD 'chatflow123';
CREATE DATABASE chatflow OWNER chatflow;
GRANT ALL PRIVILEGES ON DATABASE chatflow TO chatflow;
\c chatflow
GRANT ALL ON SCHEMA public TO chatflow;
```

### 2. Redis (Memurai)

**Descargar:** https://www.memurai.com/get-memurai

1. Ejecutar instalador
2. Aceptar configuracion por defecto
3. Se instala como servicio Windows
4. Puerto: **6379**
6379
**Verificar:**
```cmd
redis-cli ping
:: Debe responder: PONG
```

**Alternativa - Redis via WSL2:**
```powershell
# PowerShell como Administrador
wsl --install -d Ubuntu

# Reiniciar PC, luego en terminal Ubuntu:
sudo apt update
sudo apt install redis-server
sudo service redis-server start
uname -a
sudo service redis-server status
redis-cli ping

entra en ubuntu 
abel_gomez@DESKTOP-U3410ND:~$ sudo service redis-server start
[sudo] password for abel_gomez:
abel_gomez@DESKTOP-U3410ND:~$ redis-cli ping
PONG
abel_gomez@DESKTOP-U3410ND:~$

# Redis estara disponible en localhost:6379
```

### 3. MinIO

**Descargar:** https://dl.min.io/server/minio/release/windows-amd64/minio.exe

1. Crear carpeta: `C:\minio`
2. Mover `minio.exe` a `C:\minio\`
3. Crear carpeta datos: `C:\minio\data`

docker run -d --name minio-chatflow -e MINIO_ROOT_USER=chatflow -e MINIO_ROOT_PASSWORD=chatflow123 -p 9000:9000 -p 9001:9001 minio/minio server /data --console-address ":9001"

inicra secion despues de crar docker 
 user: chatflow
pass: chatflow123

**Ejecutar MinIO:**

Crear archivo `C:\minio\start-minio.bat`:
```batch
@echo off
set MINIO_ROOT_USER=chatflow
set MINIO_ROOT_PASSWORD=chatflow123
C:\minio\minio.exe server C:\minio\data --address ":9000" --console-address ":9001"
```

Doble clic en `start-minio.bat` para iniciar.

**Crear buckets:**
1. Abrir http://localhost:9001
2. Login: chatflow / chatflow123
3. Buckets > Create Bucket > `chatflow-files`
4. Buckets > Create Bucket > `chatflow-thumbnails`

para los archicos que aprescan  dentro de la terminal ejecutar cuando minio esta levantado en docker 
docker exec -it minio-chatflow sh 
y ejeuctra estos  
 mc alias set local http://localhost:9000 chatflow chatflow123
mc anonymous set download local/chatflow-files
mc anonymous set download local/chatflow-thumbnails

---

## Configuracion del Backend

Editar `chatflow-backend/src/main/resources/application.properties`:

```properties
# ============================================
# CONFIGURACION PARA INSTALACION LOCAL
# ============================================

# -- Servidor --
server.port=8090

# -- Base de datos PostgreSQL (LOCAL) --
spring.datasource.url=jdbc:postgresql://localhost:5432/chatflow
spring.datasource.username=chatflow
spring.datasource.password=chatflow123
spring.datasource.driver-class-name=org.postgresql.Driver

# -- Redis (LOCAL) --
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=3000ms

# -- MinIO (LOCAL) --
chatflow.minio.endpoint=http://localhost:9000
chatflow.minio.access-key=chatflow
chatflow.minio.secret-key=chatflow123
chatflow.minio.bucket-files=chatflow-files
chatflow.minio.bucket-thumbnails=chatflow-thumbnails
```

---

## Ejecutar la Aplicacion

### Ubuntu/Linux

**Terminal 1 - Backend:**
```bash
cd chatflow/chatflow-backend
mvn spring-boot:run
```

**Terminal 2 - Frontend:**
```bash
cd chatflow/chatflow-ui
npm install  # Solo primera vez
npm run dev
```

### Windows

**CMD/PowerShell 1 - Backend:**
```cmd
cd chatflow\chatflow-backend
mvn spring-boot:run
```

**CMD/PowerShell 2 - Frontend:**
```cmd
cd chatflow\chatflow-ui
npm install
npm run dev
```

---

## Script de Inicio Local (Windows)

Crear `start-local.bat` en la raiz del proyecto:

```batch
@echo off
title ChatFlow - Inicio Local
color 0A

echo ========================================
echo    ChatFlow - Inicio Local (sin Docker)
echo ========================================
echo.

echo [INFO] Verificar que estos servicios esten corriendo:
echo   - PostgreSQL en puerto 5432
echo   - Redis/Memurai en puerto 6379
echo   - MinIO en puerto 9000
echo.
pause

echo.
echo [1/2] Iniciando Backend Spring Boot...
cd chatflow-backend
start "ChatFlow Backend" cmd /k "mvn spring-boot:run"
cd ..

echo Esperando que el backend inicie (20 segundos)...
timeout /t 20 /nobreak > nul

echo.
echo [2/2] Iniciando Frontend React...
cd chatflow-ui
start "ChatFlow Frontend" cmd /k "npm run dev"
cd ..

echo.
echo ========================================
echo    ChatFlow Iniciado Correctamente
echo ========================================
echo.
echo   Frontend: http://localhost:5173
echo   Backend:  http://localhost:8090
echo   MinIO:    http://localhost:9001
echo.
echo   Usuarios de prueba:
echo   - juan.perez / Password123
echo   - maria.garcia / Password123
echo   - carlos.lopez / Password123
echo   - ana.martinez / Password123
echo.
pause
```

---

## Script de Inicio Local (Linux)

Crear `start-local.sh` en la raiz del proyecto:

```bash
#!/bin/bash

echo "========================================"
echo "   ChatFlow - Inicio Local (sin Docker)"
echo "========================================"
echo

# Verificar servicios
echo "[CHECK] Verificando PostgreSQL..."
pg_isready -h localhost -p 5432 || { echo "ERROR: PostgreSQL no esta corriendo"; exit 1; }

echo "[CHECK] Verificando Redis..."
redis-cli ping > /dev/null 2>&1 || { echo "ERROR: Redis no esta corriendo"; exit 1; }

echo "[CHECK] Verificando MinIO..."
curl -s http://localhost:9000/minio/health/live > /dev/null 2>&1 || echo "WARN: MinIO podria no estar corriendo"

echo
echo "[1/2] Iniciando Backend..."
cd chatflow-backend
mvn spring-boot:run &
BACKEND_PID=$!
cd ..

echo "Esperando backend (20 segundos)..."
sleep 20

echo
echo "[2/2] Iniciando Frontend..."
cd chatflow-ui
npm run dev &
FRONTEND_PID=$!
cd ..

echo
echo "========================================"
echo "   ChatFlow Iniciado"
echo "========================================"
echo
echo "  Frontend: http://localhost:5173"
echo "  Backend:  http://localhost:8090"
echo
echo "  Para detener: kill $BACKEND_PID $FRONTEND_PID"
echo

wait
```

---

## Verificacion de Puertos

### Linux
```bash
# Ver que esta usando cada puerto
sudo lsof -i :5432  # PostgreSQL
sudo lsof -i :6379  # Redis
sudo lsof -i :9000  # MinIO
sudo lsof -i :8090  # Backend
sudo lsof -i :5173  # Frontend
```

### Windows
```cmd
netstat -ano | findstr :5432
netstat -ano | findstr :6379
netstat -ano | findstr :9000
netstat -ano | findstr :8090
netstat -ano | findstr :5173
```

---

## Comparacion: Docker vs Local

| Aspecto | Docker | Local |
|---------|--------|-------|
| Instalacion | 1 comando | Instalar cada servicio |
| Puertos PostgreSQL | 5433 | 5432 |
| Puertos MinIO | 9100/9101 | 9000/9001 |
| Inicio | docker-compose up | Iniciar cada servicio |
| Limpieza | docker-compose down | Desinstalar cada uno |
| Recursos | Usa mas RAM | Mas ligero |
| Persistencia | En volumes | En disco local |

---

## Troubleshooting

### PostgreSQL no conecta
```bash
# Linux - Ver estado
sudo systemctl status postgresql

# Windows - Verificar servicio
services.msc  # Buscar "postgresql-x64-16"
```

### Redis no conecta
```bash
# Linux
sudo systemctl status redis-server

# Windows (Memurai)
services.msc  # Buscar "Memurai"
```

### MinIO no conecta
- Verificar que el proceso este corriendo
- Verificar que los buckets existan
- Verificar credenciales en application.properties

### Error "Port already in use"
```bash
# Linux - Matar proceso en puerto
sudo fuser -k 8090/tcp

# Windows
netstat -ano | findstr :8090
taskkill /PID <numero> /F
```
