#!/bin/bash

# ChatFlow - Script de inicio para desarrollo
# Uso: ./start-all.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

echo -e "${CYAN}"
echo "========================================="
echo "       ChatFlow - Inicio de Servicios    "
echo "========================================="
echo -e "${NC}"

# Verificar PostgreSQL
echo -e "${YELLOW}Verificando PostgreSQL...${NC}"
if pg_isready -q 2>/dev/null; then
    echo -e "${GREEN}PostgreSQL esta corriendo${NC}"
else
    echo -e "${RED}PostgreSQL no esta corriendo. Intentando iniciar...${NC}"
    sudo systemctl start postgresql 2>/dev/null || echo -e "${RED}No se pudo iniciar PostgreSQL automaticamente${NC}"
fi

# Verificar Redis
echo -e "${YELLOW}Verificando Redis...${NC}"
if redis-cli ping > /dev/null 2>&1; then
    echo -e "${GREEN}Redis esta corriendo${NC}"
else
    echo -e "${RED}Redis no esta corriendo. Intentando iniciar...${NC}"
    sudo systemctl start redis-server 2>/dev/null || echo -e "${RED}No se pudo iniciar Redis automaticamente${NC}"
fi

# Verificar MinIO
echo -e "${YELLOW}Verificando MinIO...${NC}"
if curl -s http://localhost:9100/minio/health/live > /dev/null 2>&1; then
    echo -e "${GREEN}MinIO esta corriendo${NC}"
else
    echo -e "${YELLOW}MinIO no esta corriendo. Asegurate de iniciarlo manualmente o como servicio.${NC}"
    echo -e "${YELLOW}Comando: MINIO_ROOT_USER=chatflow MINIO_ROOT_PASSWORD=chatflow123 minio server ~/minio-data --address ':9100' --console-address ':9101'${NC}"
fi

echo ""

# Funcion para limpiar al salir
cleanup() {
    echo ""
    echo -e "${YELLOW}Deteniendo servicios...${NC}"
    if [ ! -z "$BACKEND_PID" ]; then
        kill $BACKEND_PID 2>/dev/null || true
    fi
    if [ ! -z "$FRONTEND_PID" ]; then
        kill $FRONTEND_PID 2>/dev/null || true
    fi
    echo -e "${GREEN}Servicios detenidos${NC}"
    exit 0
}

trap cleanup SIGINT SIGTERM

# Iniciar Backend
echo -e "${CYAN}Iniciando Backend Spring Boot...${NC}"
cd chatflow-backend
if [ -f "./mvnw" ]; then
    chmod +x ./mvnw
    ./mvnw spring-boot:run -q &
else
    mvn spring-boot:run -q &
fi
BACKEND_PID=$!
cd ..

# Esperar a que el backend este listo
echo -e "${YELLOW}Esperando a que el backend inicie (puede tardar unos segundos)...${NC}"
MAX_WAIT=120
WAIT_COUNT=0
while ! curl -s http://localhost:8090/actuator/health > /dev/null 2>&1; do
    sleep 2
    WAIT_COUNT=$((WAIT_COUNT + 2))
    if [ $WAIT_COUNT -ge $MAX_WAIT ]; then
        echo -e "${RED}Timeout esperando al backend. Verifica los logs.${NC}"
        break
    fi
    echo -n "."
done
echo ""
echo -e "${GREEN}Backend iniciado en http://localhost:8090${NC}"

# Iniciar Frontend
echo -e "${CYAN}Iniciando Frontend React...${NC}"
cd chatflow-ui
npm run dev &
FRONTEND_PID=$!
cd ..

# Esperar un momento para que Vite inicie
sleep 3

echo ""
echo -e "${GREEN}=========================================${NC}"
echo -e "${GREEN}       ChatFlow iniciado con exito!      ${NC}"
echo -e "${GREEN}=========================================${NC}"
echo ""
echo -e "  ${CYAN}Frontend:${NC}  http://localhost:5173"
echo -e "  ${CYAN}Backend:${NC}   http://localhost:8090"
echo -e "  ${CYAN}MinIO:${NC}     http://localhost:9101"
echo ""
echo -e "  ${YELLOW}Usuarios de prueba:${NC}"
echo -e "    - jperez / password123"
echo -e "    - mgarcia / password123"
echo ""
echo -e "${YELLOW}Presiona Ctrl+C para detener todos los servicios${NC}"
echo ""

# Esperar a que terminen los procesos
wait
