<#
.SYNOPSIS
    Levanta o detiene los 4 microservicios de Belmonte Backend con un solo comando.
.EXAMPLE
    .\start-all.ps1          # Compila los bootJar y levanta los 4 microservicios en segundo plano
    .\start-all.ps1 -Stop    # Detiene cualquier instancia activa en los puertos 8080..8083
#>
param(
    [switch]$Stop,
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"
$BackendDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $BackendDir

$Servicios = @(
    @{ Nombre = "auth-users-service";     Puerto = 8081 },
    @{ Nombre = "notificaciones-service"; Puerto = 8083 },
    @{ Nombre = "viajes-service";         Puerto = 8082 },
    @{ Nombre = "api-gateway";            Puerto = 8080 }
)

function Stop-BelmonteServices {
    foreach ($svc in $Servicios) {
        $conns = Get-NetTCPConnection -LocalPort $svc.Puerto -State Listen -ErrorAction SilentlyContinue
        foreach ($c in $conns) {
            if ($c.OwningProcess -gt 0) {
                Write-Host "Deteniendo $($svc.Nombre) (PID $($c.OwningProcess), puerto $($svc.Puerto))..." -ForegroundColor Yellow
                Stop-Process -Id $c.OwningProcess -Force -ErrorAction SilentlyContinue
            }
        }
    }
}

if ($Stop) {
    Stop-BelmonteServices
    Write-Host "Todos los microservicios fueron detenidos." -ForegroundColor Green
    exit 0
}

# 1. Verificar que MySQL / XAMPP esté escuchando en el puerto 3306
$mysqlCheck = New-Object System.Net.Sockets.TcpClient
try {
    $async = $mysqlCheck.BeginConnect("127.0.0.1", 3306, $null, $null)
    if (-not $async.AsyncWaitHandle.WaitOne(2000, $false)) {
        throw "Timeout"
    }
    $mysqlCheck.EndConnect($async)
} catch {
    Write-Error "MySQL/XAMPP no responde en 127.0.0.1:3306. Enciende MySQL en XAMPP antes de ejecutar start-all.ps1."
    exit 1
} finally {
    $mysqlCheck.Close()
}

# 2. Liberar puertos previos si había instancias corriendo
Stop-BelmonteServices

# 3. Construir los JAR ejecutables una sola vez (evita levantar 4 daemons de Gradle en paralelo)
if (-not $SkipBuild) {
    Write-Host "Empaquetando microservicios (bootJar)..." -ForegroundColor Cyan
    & .\gradlew.bat :auth-users-service:bootJar :notificaciones-service:bootJar :viajes-service:bootJar :api-gateway:bootJar --no-daemon
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Falló la compilación de los microservicios."
        exit $LASTEXITCODE
    }
}

# 4. Iniciar los 4 microservicios guardando logs en belmonte-backend/logs/
$LogDir = Join-Path $BackendDir "logs"
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null

foreach ($svc in $Servicios) {
    $jar = Get-ChildItem -Path (Join-Path $BackendDir "$($svc.Nombre)\build\libs") -Filter "*.jar" |
        Where-Object { $_.Name -notlike "*-plain.jar" } |
        Select-Object -First 1
    if (-not $jar) {
        Write-Error "No se encontró el ejecutable JAR de $($svc.Nombre)."
        exit 1
    }
    $outLog = Join-Path $LogDir "$($svc.Nombre).out.log"
    $errLog = Join-Path $LogDir "$($svc.Nombre).err.log"
    Write-Host "Iniciando $($svc.Nombre) en puerto $($svc.Puerto)..." -ForegroundColor Cyan
    Start-Process -FilePath "java" `
        -ArgumentList "-jar", "`"$($jar.FullName)`"" `
        -WorkingDirectory $BackendDir `
        -RedirectStandardOutput $outLog `
        -RedirectStandardError $errLog `
        -WindowStyle Hidden | Out-Null
}

# 5. Esperar a que los 4 endpoints /api/v1/health respondan UP
Write-Host "Esperando verificación de salud (/api/v1/health)..." -ForegroundColor Cyan
foreach ($svc in $Servicios) {
    $url = "http://localhost:$($svc.Puerto)/api/v1/health"
    $ok = $false
    for ($i = 0; $i -lt 45; $i++) {
        try {
            $resp = Invoke-RestMethod -Uri $url -TimeoutSec 2 -ErrorAction Stop
            if ($resp.status -eq "UP") {
                $ok = $true
                break
            }
        } catch {
            Start-Sleep -Seconds 1
        }
    }
    if ($ok) {
        Write-Host "  [OK] $($svc.Nombre) -> $url" -ForegroundColor Green
    } else {
        Write-Warning "  [PENDIENTE] $($svc.Nombre) no respondió a tiempo. Revisa logs/$($svc.Nombre).err.log"
    }
}

Write-Host "`nEcosistema Belmonte listo en http://localhost:8080/api/v1/ (Emulador Android: http://10.0.2.2:8080/api/v1/)" -ForegroundColor Green
Write-Host "Para detener todos los servicios ejecuta: .\start-all.ps1 -Stop" -ForegroundColor DarkGray
