#!/bin/bash
# ============================================
# ChatFlow - Script de Detencion
# ============================================

echo ""
echo "==========================================="
echo "       ChatFlow - Deteniendo Sistema       "
echo "==========================================="
echo ""

# 1. Detener Frontend
echo "[1/3] Deteniendo Frontend..."
if pkill -f "vite" 2>/dev/null; then
    echo "       Frontend detenido"
else
    echo "       Frontend no estaba corriendo"
fi

# 2. Detener Backend
echo "[2/3] Deteniendo Backend..."
if pkill -f "spring-boot:run" 2>/dev/null; then
    echo "       Backend detenido"
    sleep 2
fi
# Matar cualquier proceso Java de chatflow
pkill -f "chatflow-backend" 2>/dev/null || true
echo "       Backend detenido"

# 3. Detener contenedores Docker
echo "[3/3] Deteniendo contenedores Docker..."
if docker stop chatflow-postgres minio-chatflow 2>/dev/null; then
    echo "       Contenedores detenidos"
else
    echo "       Contenedores no estaban corriendo"
fi

echo ""
echo "==========================================="
echo "       ChatFlow Detenido Completamente     "
echo "==========================================="
echo ""
echo "  Para eliminar datos permanentemente:"
echo "    docker rm -f chatflow-postgres minio-chatflow"
echo "    rm -rf ~/minio-data"
echo ""
echo "  Para reiniciar: ./start-chatflow.sh"
echo "==========================================="
