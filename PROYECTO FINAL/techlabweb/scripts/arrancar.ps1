param(
    [switch]$SinMysql
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot

Write-Host ""
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "  Coffee Avengers - TechLab (Arranque Rapido) " -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan

# 1. Compilar el JAR si aun no existe
$jarPath = Join-Path $projectRoot "target\techlab.jar"
if (-not (Test-Path $jarPath)) {
    Write-Host "[1/4] No existe target\techlab.jar. Compilando y ejecutando pruebas..." -ForegroundColor Yellow
    Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
    & .\mvnw.cmd clean verify
    if ($LASTEXITCODE -ne 0) {
        throw "Error al compilar el proyecto."
    }
} else {
    Write-Host "[1/4] Paquete encontrado: target\techlab.jar" -ForegroundColor Green
}

# 2. Detectar si MySQL/XAMPP esta escuchando en 127.0.0.1:3306
$mysqlActivo = $false
if (-not $SinMysql) {
    try {
        $tcp = New-Object System.Net.Sockets.TcpClient
        $async = $tcp.BeginConnect('127.0.0.1', 3306, $null, $null)
        if ($async.AsyncWaitHandle.WaitOne(800, $false) -and $tcp.Connected) {
            $mysqlActivo = $true
        }
        $tcp.Close()
    } catch {
        $mysqlActivo = $false
    }
}

if ($mysqlActivo) {
    Write-Host "[2/4] MySQL/XAMPP detectado en 127.0.0.1:3306 (se creara 'techlab' automaticamente si no existe)." -ForegroundColor Green
    $dbUser = Read-Host "Usuario MySQL (en XAMPP solo presiona Enter para usar 'root')"
    if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = 'root' }
    $dbSec = Read-Host "Clave MySQL (en XAMPP solo presiona Enter porque es vacia)" -AsSecureString
    $dbPass = [System.Net.NetworkCredential]::new('', $dbSec).Password

    $env:TECHLAB_DB_URL      = 'jdbc:mysql://127.0.0.1:3306/techlab?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
    $env:TECHLAB_DB_USER     = $dbUser
    $env:TECHLAB_DB_PASSWORD = $dbPass
    $env:SPRING_PROFILES_ACTIVE = 'lab'
} else {
    Write-Host "[2/4] MySQL no detectado en puerto 3306 (o modo -SinMysql)." -ForegroundColor Yellow
    Write-Host "      Usando base de datos local portable en .\data\techlab_local (modo MySQL + Flyway V1-V4)." -ForegroundColor Yellow
    $env:SPRING_PROFILES_ACTIVE = 'lab,local'
}

# 3. Solicitar credenciales de laboratorio sin guardarlas en archivos ni Git
function Read-LabPassword([string]$Prompt) {
    while ($true) {
        $sec = Read-Host $Prompt -AsSecureString
        $plain = [System.Net.NetworkCredential]::new('', $sec).Password
        $len = [System.Text.Encoding]::UTF8.GetByteCount($plain)
        if ($len -ge 12 -and $len -le 72) {
            return $plain
        }
        Write-Host "La contrasena debe tener entre 12 y 72 bytes (ejemplo: AdminTechlab2026!). Intenta otra vez." -ForegroundColor Red
    }
}

Write-Host "[3/4] Configura las cuentas de laboratorio (no se guardan en Git):" -ForegroundColor Cyan
$env:TECHLAB_ADMIN_USER       = 'admin'
$env:TECHLAB_STUDENT_USER     = 'estudiante'
$env:TECHLAB_ADMIN_PASSWORD   = Read-LabPassword "Clave para 'admin' (min 12 caracteres)"
$env:TECHLAB_STUDENT_PASSWORD = Read-LabPassword "Clave para 'estudiante' (min 12 caracteres)"

# Clave secreta JWT HS256 generada en memoria (32 bytes en Base64, compatible con PowerShell 5.1 y 7+)
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:TECHLAB_JWT_SECRET_B64 = [Convert]::ToBase64String($bytes)

# 4. Arrancar el JAR
Write-Host ""
Write-Host "[4/4] Iniciando servidor en http://127.0.0.1:8080/coffe ..." -ForegroundColor Green
Write-Host "      Login : http://127.0.0.1:8080/login"
Write-Host "      Perfil: http://127.0.0.1:8080/perfil"
Write-Host "      API   : http://127.0.0.1:8080/api/v1/cafes"
Write-Host "      (Presiona Ctrl+C para detener)" -ForegroundColor DarkGray
Write-Host ""

java -jar $jarPath
