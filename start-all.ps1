# ChatFlow - Script de inicio para Windows
# Uso: .\start-all.ps1

$ErrorActionPreference = "Continue"

Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "       ChatFlow - Inicio de Servicios    " -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

# Verificar si el backend existe
if (-not (Test-Path "chatflow-backend\pom.xml")) {
    Write-Host "Error: No se encuentra el proyecto backend" -ForegroundColor Red
    exit 1
}

# Verificar si el frontend existe
if (-not (Test-Path "chatflow-ui\package.json")) {
    Write-Host "Error: No se encuentra el proyecto frontend" -ForegroundColor Red
    exit 1
}

# Verificar PostgreSQL
Write-Host "Verificando PostgreSQL..." -ForegroundColor Yellow
try {
    $pgStatus = pg_isready 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "PostgreSQL esta corriendo" -ForegroundColor Green
    } else {
        Write-Host "PostgreSQL no responde. Asegurate de que este iniciado." -ForegroundColor Red
    }
} catch {
    Write-Host "No se pudo verificar PostgreSQL" -ForegroundColor Yellow
}

# Verificar Redis
Write-Host "Verificando Redis..." -ForegroundColor Yellow
try {
    $redisResponse = redis-cli ping 2>$null
    if ($redisResponse -eq "PONG") {
        Write-Host "Redis esta corriendo" -ForegroundColor Green
    } else {
        Write-Host "Redis no responde. Asegurate de que este iniciado." -ForegroundColor Red
    }
} catch {
    Write-Host "No se pudo verificar Redis" -ForegroundColor Yellow
}

# Verificar MinIO
Write-Host "Verificando MinIO..." -ForegroundColor Yellow
try {
    $minioResponse = Invoke-WebRequest -Uri "http://localhost:9100/minio/health/live" -UseBasicParsing -TimeoutSec 5 -ErrorAction SilentlyContinue
    if ($minioResponse.StatusCode -eq 200) {
        Write-Host "MinIO esta corriendo" -ForegroundColor Green
    }
} catch {
    Write-Host "MinIO no esta corriendo. Inicialo manualmente." -ForegroundColor Yellow
}

Write-Host ""

# Iniciar Backend
Write-Host "Iniciando Backend Spring Boot..." -ForegroundColor Cyan
$backendProcess = Start-Process -FilePath "cmd.exe" -ArgumentList "/c cd chatflow-backend && mvnw.cmd spring-boot:run" -PassThru -WindowStyle Normal

# Esperar a que el backend inicie
Write-Host "Esperando a que el backend inicie..." -ForegroundColor Yellow
$maxWait = 60
$waited = 0
do {
    Start-Sleep -Seconds 2
    $waited += 2
    Write-Host "." -NoNewline
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8090/actuator/health" -UseBasicParsing -TimeoutSec 2 -ErrorAction SilentlyContinue
        if ($response.StatusCode -eq 200) {
            break
        }
    } catch {}
} while ($waited -lt $maxWait)

Write-Host ""
Write-Host "Backend iniciado en http://localhost:8090" -ForegroundColor Green

# Iniciar Frontend
Write-Host "Iniciando Frontend React..." -ForegroundColor Cyan
$frontendProcess = Start-Process -FilePath "cmd.exe" -ArgumentList "/c cd chatflow-ui && npm run dev" -PassThru -WindowStyle Normal

# Esperar un momento
Start-Sleep -Seconds 3

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "       ChatFlow iniciado con exito!      " -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""
Write-Host "  Frontend:  http://localhost:5173" -ForegroundColor Cyan
Write-Host "  Backend:   http://localhost:8090" -ForegroundColor Cyan
Write-Host "  MinIO:     http://localhost:9101" -ForegroundColor Cyan
Write-Host ""
Write-Host "  Usuarios de prueba:" -ForegroundColor Yellow
Write-Host "    - jperez / password123"
Write-Host "    - mgarcia / password123"
Write-Host ""
Write-Host "Presiona cualquier tecla para detener los servicios..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

# Detener procesos
Write-Host ""
Write-Host "Deteniendo servicios..." -ForegroundColor Yellow

if ($backendProcess -and !$backendProcess.HasExited) {
    Stop-Process -Id $backendProcess.Id -Force -ErrorAction SilentlyContinue
}
if ($frontendProcess -and !$frontendProcess.HasExited) {
    Stop-Process -Id $frontendProcess.Id -Force -ErrorAction SilentlyContinue
}

# Matar procesos de Java y Node relacionados
Get-Process -Name "java" -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like "*chatflow*" } | Stop-Process -Force -ErrorAction SilentlyContinue
Get-Process -Name "node" -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like "*chatflow*" } | Stop-Process -Force -ErrorAction SilentlyContinue

Write-Host "Servicios detenidos" -ForegroundColor Green
