@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

echo ===========================================
echo        ChatFlow - Iniciando Sistema
echo ===========================================
echo.

REM Verificar Docker
docker --version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker no encontrado. Instala Docker Desktop.
    echo         https://www.docker.com/products/docker-desktop/
    pause
    exit /b 1
)

REM Verificar que Docker Desktop esté corriendo
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop no esta corriendo.
    echo         Abre Docker Desktop y espera a que inicie.
    pause
    exit /b 1
)

REM Verificar Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java no encontrado. Instala Java 21.
    pause
    exit /b 1
)

REM Verificar Node
node -v >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Node.js no encontrado. Instala Node.js 20+.
    pause
    exit /b 1
)

echo [1/5] Iniciando PostgreSQL...
docker ps -a --filter "name=chatflow-postgres" --format "{{.Names}}" | findstr /c:"chatflow-postgres" >nul
if errorlevel 1 (
    echo        Creando contenedor PostgreSQL...
    docker run -d --name chatflow-postgres ^
        -e POSTGRES_USER=chatflow ^
        -e POSTGRES_PASSWORD=chatflow123 ^
        -e POSTGRES_DB=chatflow ^
        -p 5433:5432 ^
        postgres:16-alpine
) else (
    docker start chatflow-postgres >nul 2>&1
)

REM Esperar PostgreSQL
:wait_pg
timeout /t 2 /nobreak >nul
docker exec chatflow-postgres pg_isready -U chatflow >nul 2>&1
if errorlevel 1 goto wait_pg
echo        PostgreSQL: OK (puerto 5433)

echo [2/5] Iniciando MinIO...
docker ps -a --filter "name=minio-chatflow" --format "{{.Names}}" | findstr /c:"minio-chatflow" >nul
if errorlevel 1 (
    echo        Creando contenedor MinIO...
    if not exist "%USERPROFILE%\minio-data" mkdir "%USERPROFILE%\minio-data"
    docker run -d --name minio-chatflow ^
        -p 9100:9000 ^
        -p 9101:9001 ^
        -e MINIO_ROOT_USER=chatflow ^
        -e MINIO_ROOT_PASSWORD=chatflow123 ^
        -v "%USERPROFILE%\minio-data:/data" ^
        minio/minio server /data --console-address ":9001"
) else (
    docker start minio-chatflow >nul 2>&1
)
timeout /t 3 /nobreak >nul
echo        MinIO: OK (puertos 9100/9101)

echo [3/5] Verificando Redis...
REM Intentar conectar a Redis nativo
redis-cli ping >nul 2>&1
if errorlevel 1 (
    echo        Redis no detectado, iniciando en Docker...
    docker ps -a --filter "name=chatflow-redis" --format "{{.Names}}" | findstr /c:"chatflow-redis" >nul
    if errorlevel 1 (
        docker run -d --name chatflow-redis -p 6379:6379 redis:7-alpine
    ) else (
        docker start chatflow-redis >nul 2>&1
    )
    timeout /t 2 /nobreak >nul
)
echo        Redis: OK (puerto 6379)

echo [4/5] Configurando MinIO buckets...
docker run --rm --network host --entrypoint sh minio/mc -c "mc alias set myminio http://localhost:9100 chatflow chatflow123 && mc mb myminio/chatflow-files --ignore-existing && mc mb myminio/chatflow-thumbnails --ignore-existing && mc anonymous set download myminio/chatflow-files && mc anonymous set download myminio/chatflow-thumbnails" >nul 2>&1
echo        Buckets: OK

echo [5/5] Iniciando Backend Spring Boot...
cd /d "%~dp0chatflow-backend"

REM Compilar si no existe el JAR
if not exist "target\chatflow-backend-0.0.1-SNAPSHOT.jar" (
    echo        Compilando backend (primera vez)...
    call mvn clean package -DskipTests -q
)

REM Iniciar backend en nueva ventana
start "ChatFlow Backend" /min cmd /c "java -jar target\chatflow-backend-0.0.1-SNAPSHOT.jar > %TEMP%\chatflow-backend.log 2>&1"
echo        Backend iniciando...

REM Esperar que el backend esté listo
echo.
echo Esperando que el backend este listo...
:wait_backend
timeout /t 2 /nobreak >nul
curl -s http://localhost:8090/actuator/health >nul 2>&1
if errorlevel 1 (
    echo|set /p=.
    goto wait_backend
)
echo.
echo Backend listo!

echo.
echo Iniciando Frontend React...
cd /d "%~dp0chatflow-ui"

REM Instalar dependencias si no existen
if not exist "node_modules" (
    echo        Instalando dependencias npm...
    call npm install
)

REM Iniciar frontend en nueva ventana
start "ChatFlow Frontend" /min cmd /c "npm run dev > %TEMP%\chatflow-frontend.log 2>&1"
echo        Frontend iniciando...

timeout /t 5 /nobreak >nul

echo.
echo ===========================================
echo        ChatFlow Iniciado Exitosamente
echo ===========================================
echo.
echo   URLs:
echo     Frontend:  http://localhost:5173
echo     Backend:   http://localhost:8090
echo     MinIO:     http://localhost:9101
echo.
echo   Credenciales de prueba:
echo     Usuario:   juan.perez
echo     Password:  Password123
echo.
echo   Logs:
echo     Backend:   %TEMP%\chatflow-backend.log
echo     Frontend:  %TEMP%\chatflow-frontend.log
echo.
echo   Para detener: stop-chatflow.bat
echo ===========================================
echo.

REM Abrir navegador
start http://localhost:5173

pause
