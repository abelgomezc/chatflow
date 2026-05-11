#!/bin/bash
# ============================================
# ChatFlow - Script de Inicio
# ============================================

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

echo ""
echo "==========================================="
echo "       ChatFlow - Iniciando Sistema        "
echo "==========================================="
echo ""

# Verificar Docker
if ! docker info > /dev/null 2>&1; then
    echo "ERROR: Docker no esta corriendo. Inicialo primero."
    exit 1
fi

# 1. Iniciar PostgreSQL
echo "[1/5] Iniciando PostgreSQL..."
if docker ps -a --format '{{.Names}}' | grep -q '^chatflow-postgres$'; then
    docker start chatflow-postgres > /dev/null 2>&1 || true
else
    docker run -d \
        --name chatflow-postgres \
        -e POSTGRES_USER=chatflow \
        -e POSTGRES_PASSWORD=chatflow123 \
        -e POSTGRES_DB=chatflow \
        -p 5433:5432 \
        postgres:16-alpine > /dev/null
fi
echo "       PostgreSQL: OK (puerto 5433)"

# 2. Iniciar MinIO
echo "[2/5] Iniciando MinIO..."
if docker ps -a --format '{{.Names}}' | grep -q '^minio-chatflow$'; then
    docker start minio-chatflow > /dev/null 2>&1 || true
else
    mkdir -p ~/minio-data
    docker run -d \
        --name minio-chatflow \
        -e MINIO_ROOT_USER=chatflow \
        -e MINIO_ROOT_PASSWORD=chatflow123 \
        -p 9100:9000 \
        -p 9101:9001 \
        -v ~/minio-data:/data \
        minio/minio server /data --console-address ":9001" > /dev/null
fi
echo "       MinIO: OK (puertos 9100/9101)"

# 3. Verificar Redis
echo "[3/5] Verificando Redis..."
if redis-cli ping > /dev/null 2>&1; then
    echo "       Redis: OK (puerto 6379)"
else
    echo "       Redis: NO DISPONIBLE - Intentando iniciar..."
    sudo systemctl start redis-server 2>/dev/null || echo "       ADVERTENCIA: No se pudo iniciar Redis"
fi

# Esperar que los servicios esten listos
sleep 3

# 4. Crear buckets en MinIO si no existen
echo "[4/5] Configurando MinIO buckets..."
docker run --rm --network host --entrypoint sh minio/mc -c '
mc alias set myminio http://localhost:9100 chatflow chatflow123 2>/dev/null && \
mc mb myminio/chatflow-files --ignore-existing 2>/dev/null && \
mc mb myminio/chatflow-thumbnails --ignore-existing 2>/dev/null && \
mc anonymous set download myminio/chatflow-files 2>/dev/null && \
mc anonymous set download myminio/chatflow-thumbnails 2>/dev/null
' > /dev/null 2>&1 || true
echo "       Buckets: OK"

# 5. Iniciar Backend
echo "[5/5] Iniciando Backend Spring Boot..."
cd "$PROJECT_DIR/chatflow-backend"
nohup mvn spring-boot:run -q > /tmp/chatflow-backend.log 2>&1 &
BACKEND_PID=$!
echo "       Backend iniciando (PID: $BACKEND_PID)..."

# Esperar backend
echo ""
echo "Esperando que el backend este listo..."
for i in {1..60}; do
    if curl -s http://localhost:8090/actuator/health > /dev/null 2>&1; then
        echo "Backend listo!"
        break
    fi
    sleep 2
    echo -n "."
done
echo ""

# Verificar backend
if ! curl -s http://localhost:8090/actuator/health > /dev/null 2>&1; then
    echo "ADVERTENCIA: Backend puede no estar listo. Ver: tail -f /tmp/chatflow-backend.log"
fi

# Iniciar Frontend
echo "Iniciando Frontend React..."
cd "$PROJECT_DIR/chatflow-ui"
npm install --silent 2>/dev/null || true
nohup npm run dev > /tmp/chatflow-frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend iniciando (PID: $FRONTEND_PID)..."

sleep 3

echo ""
echo "==========================================="
echo "       ChatFlow Iniciado Exitosamente      "
echo "==========================================="
echo ""
echo "  URLs:"
echo "    Frontend:  http://localhost:5173"
echo "    Backend:   http://localhost:8090"
echo "    MinIO:     http://localhost:9101"
echo ""
echo "  Credenciales de prueba:"
echo "    Usuario:   juan.perez"
echo "    Password:  Password123"
echo ""
echo "  Logs:"
echo "    Backend:   tail -f /tmp/chatflow-backend.log"
echo "    Frontend:  tail -f /tmp/chatflow-frontend.log"
echo ""
echo "  Para detener: ./stop-chatflow.sh"
echo "==========================================="
