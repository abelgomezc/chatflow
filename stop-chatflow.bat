@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

echo ===========================================
echo        ChatFlow - Deteniendo Sistema
echo ===========================================
echo.

echo [1/3] Deteniendo Frontend...
taskkill /FI "WINDOWTITLE eq ChatFlow Frontend*" /F >nul 2>&1
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :5173 ^| findstr LISTENING') do (
    taskkill /PID %%a /F >nul 2>&1
)
echo        Frontend detenido

echo [2/3] Deteniendo Backend...
taskkill /FI "WINDOWTITLE eq ChatFlow Backend*" /F >nul 2>&1
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8090 ^| findstr LISTENING') do (
    taskkill /PID %%a /F >nul 2>&1
)
echo        Backend detenido

echo [3/3] Deteniendo contenedores Docker...
docker stop chatflow-postgres >nul 2>&1
docker stop minio-chatflow >nul 2>&1
docker stop chatflow-redis >nul 2>&1
echo        Contenedores detenidos

echo.
echo ===========================================
echo        ChatFlow Detenido Completamente
echo ===========================================
echo.
echo   Para eliminar datos permanentemente:
echo     docker rm -f chatflow-postgres minio-chatflow chatflow-redis
echo     rmdir /s /q "%USERPROFILE%\minio-data"
echo.
echo   Para reiniciar: start-chatflow.bat
echo ===========================================
echo.

pause
