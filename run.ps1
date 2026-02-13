# run.ps1
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Draw.io Selenium Tests Launcher" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Docker
Write-Host "[1/4] Checking Docker..." -ForegroundColor Yellow
try {
    $dockerVersion = docker --version 2>&1
    Write-Host "[OK] $dockerVersion" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Docker not found" -ForegroundColor Red
    pause
    exit 1
}

# Check Maven
Write-Host "[2/4] Checking Maven..." -ForegroundColor Yellow
try {
    $mavenVersion = mvn --version 2>&1 | Select-Object -First 1
    Write-Host "[OK] $mavenVersion" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Maven not found" -ForegroundColor Red
    pause
    exit 1
}

# Stop old containers
Write-Host "[3/4] Starting Draw.io container..." -ForegroundColor Yellow
docker-compose down -v 2>&1 | Out-Null
docker-compose up -d --build
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Failed to start Draw.io" -ForegroundColor Red
    docker-compose logs drawio
    pause
    exit 1
}

# Wait for Draw.io
Write-Host "[4/4] Waiting for Draw.io..." -ForegroundColor Yellow
$maxRetries = 45
$retryCount = 0

while ($retryCount -lt $maxRetries) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            Write-Host "[OK] Draw.io is ready!" -ForegroundColor Green
            break
        }
    } catch {
        $retryCount++
        Write-Host "   Waiting... ($retryCount/$maxRetries)" -ForegroundColor Gray
        Start-Sleep -Seconds 2
    }
}

if ($retryCount -eq $maxRetries) {
    Write-Host "[ERROR] Draw.io failed to start" -ForegroundColor Red
    docker-compose logs drawio --tail=50
    docker-compose down -v
    pause
    exit 1
}

# Run tests with WebDriverManager (no Selenium container needed!)
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Running Tests (local ChromeDriver)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Устанавливаем переменные окружения (тест читает из них)
$env:DRAWIO_URL = "http://localhost:8080"
$env:CI = "false"

# КРИТИЧЕСКОЕ ИСПРАВЛЕНИЕ: заключаем параметры в ОДИНАРНЫЕ кавычки для корректной передачи в PowerShell
#mvn clean test '-Ddrawio.url=http://localhost:8080' '-Dmaven.wagon.http.ssl.insecure=true' '-Dmaven.wagon.http.ssl.allowall=true'
mvn '-Dmaven.wagon.http.ssl.insecure=true' '-Dmaven.wagon.http.ssl.allowall=true' '-Dmaven.wagon.http.ssl.ignore.validity.dates=true' clean test '-Ddrawio.url=http://localhost:8080'
$exitCode = $LASTEXITCODE

Write-Host ""
if ($exitCode -eq 0) {
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "   [SUCCESS] All tests passed!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
} else {
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "   [FAILED] Tests failed (exit code: $exitCode)" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "Check reports in target\surefire-reports\" -ForegroundColor Yellow

    # Показываем логи ошибок
    if (Test-Path "target\surefire-reports") {
        Get-ChildItem "target\surefire-reports\*.txt" -ErrorAction SilentlyContinue | ForEach-Object {
            Write-Host "`n--- Test Report: $($_.Name) ---" -ForegroundColor Yellow
            Get-Content $_.FullName -Tail 20
        }
    }
}

# Cleanup
Write-Host ""
Write-Host "[CLEANUP] Stopping containers..." -ForegroundColor Yellow
docker-compose down -v 2>&1 | Out-Null
Write-Host "[OK] Done" -ForegroundColor Green

if ($exitCode -ne 0) {
    pause
    exit $exitCode
}