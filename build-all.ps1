# Script para compilar todos los microservicios
# Ejecutar desde la raíz del proyecto

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Compilando Sistema de Biblioteca" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# Función para verificar si el comando tuvo éxito
function Check-Success {
    param($exitCode, $message)
    if ($exitCode -ne 0) {
        Write-Host "❌ Error: $message" -ForegroundColor Red
        exit 1
    } else {
        Write-Host "✅ $message completado exitosamente" -ForegroundColor Green
    }
}

# 1. Compilar módulos compartidos
Write-Host "📦 Paso 1: Compilando módulos compartidos..." -ForegroundColor Yellow

Write-Host "  - Compilando util..." -ForegroundColor White
Set-Location util
mvn clean install -DskipTests
Check-Success $LASTEXITCODE "util"
Set-Location ..

Write-Host "  - Compilando dto-book..." -ForegroundColor White
Set-Location dto-book
mvn clean install -DskipTests
Check-Success $LASTEXITCODE "dto-book"
Set-Location ..

Write-Host "  - Compilando dto-loan..." -ForegroundColor White
Set-Location dto-loan
mvn clean install -DskipTests
Check-Success $LASTEXITCODE "dto-loan"
Set-Location ..

Write-Host "  - Compilando dto-notification..." -ForegroundColor White
Set-Location dto-notification
mvn clean install -DskipTests
Check-Success $LASTEXITCODE "dto-notification"
Set-Location ..

Write-Host "  - Compilando dto-registration..." -ForegroundColor White
Set-Location dto-registration
mvn clean install -DskipTests
Check-Success $LASTEXITCODE "dto-registration"
Set-Location ..

Write-Host ""

# 2. Compilar Eureka Server
Write-Host "🔍 Paso 2: Compilando Eureka Server..." -ForegroundColor Yellow
Set-Location eureka-server
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force -ErrorAction SilentlyContinue
Check-Success $LASTEXITCODE "eureka-server"
Set-Location ..

Write-Host ""

# 3. Compilar Gateway
Write-Host "🚪 Paso 3: Compilando Gateway..." -ForegroundColor Yellow
Set-Location gateway
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force -ErrorAction SilentlyContinue
Check-Success $LASTEXITCODE "gateway"
Set-Location ..

Write-Host ""

# 4. Compilar Microservicios Core
Write-Host "⚙️  Paso 4: Compilando Microservicios Core..." -ForegroundColor Yellow

Write-Host "  - Compilando ms-book..." -ForegroundColor White
Set-Location ms-book
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force -ErrorAction SilentlyContinue
Check-Success $LASTEXITCODE "ms-book"
Set-Location ..

Write-Host "  - Compilando ms-loan..." -ForegroundColor White
Set-Location ms-loan
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force -ErrorAction SilentlyContinue
Check-Success $LASTEXITCODE "ms-loan"
Set-Location ..

Write-Host "  - Compilando ms-notification..." -ForegroundColor White
Set-Location ms-notification
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force -ErrorAction SilentlyContinue
Check-Success $LASTEXITCODE "ms-notification"
Set-Location ..

Write-Host "  - Compilando ms-registration..." -ForegroundColor White
Set-Location ms-registration
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force -ErrorAction SilentlyContinue
Check-Success $LASTEXITCODE "ms-registration"
Set-Location ..

Write-Host ""

# 5. Compilar Microservicio Compuesto
Write-Host "🎯 Paso 5: Compilando ms-library-composite..." -ForegroundColor Yellow
Set-Location ms-library-composite
mvn clean package -DskipTests
Remove-Item -Path "target/*.jar.original" -Force -ErrorAction SilentlyContinue
Check-Success $LASTEXITCODE "ms-library-composite"
Set-Location ..

Write-Host ""
Write-Host "=====================================" -ForegroundColor Green
Write-Host "✅ Compilación completada exitosamente" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green
Write-Host ""
Write-Host "Para iniciar los servicios con Docker:" -ForegroundColor Cyan
Write-Host "  docker-compose up -d" -ForegroundColor White
Write-Host ""
Write-Host "Para ver los logs:" -ForegroundColor Cyan
Write-Host "  docker-compose logs -f" -ForegroundColor White
Write-Host ""
