@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo    Draw.io Selenium Tests Launcher
echo ========================================
echo.

REM Check Docker
echo [1/6] Checking Docker...
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not installed or not in PATH
    echo Please install Docker Desktop from https://www.docker.com/products/docker-desktop
    pause
    exit /b 1
)
echo [OK] Docker found

REM Check Maven
echo [2/6] Checking Maven...
for /f "tokens=*" %%i in ('mvn --version 2^>^&1') do set MAVEN_VERSION=%%i
if "%MAVEN_VERSION%"=="" (
    echo [ERROR] Maven is not installed or not in PATH
    echo Please install Maven from https://maven.apache.org/download.cgi
    pause
    exit /b 1
)
echo [OK] Maven found: %MAVEN_VERSION%

REM Stop old containers
echo [3/6] Stopping old containers...
docker-compose down -v 2>nul
echo [OK] Old containers stopped

REM Build and start Draw.io
echo [4/6] Building and starting Draw.io with plugin...
docker-compose up -d --build drawio
if %errorlevel% neq 0 (
    echo [ERROR] Failed to start Draw.io container
    docker-compose logs drawio
    pause
    exit /b 1
)
echo [OK] Draw.io container started

REM Wait for Draw.io to be ready
echo [5/6] Waiting for Draw.io to be ready...
set MAX_RETRIES=30
set RETRY_COUNT=0

:wait_loop
timeout /t 2 /nobreak >nul
set /a RETRY_COUNT+=1
curl -s http://localhost:8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Draw.io is ready at http://localhost:8080
    goto :ready
)
if %RETRY_COUNT% lss %MAX_RETRIES% (
    echo    Waiting... Attempt !RETRY_COUNT! of !MAX_RETRIES!
    goto :wait_loop
)

echo [ERROR] Draw.io did not start within %MAX_RETRIES% seconds
echo Check logs:
docker-compose logs drawio --tail=50
pause
exit /b 1

:ready
REM Check if plugin is loaded
echo [INFO] Checking plugin installation...
docker exec drawio-comprehension dir /usr/local/tomcat/webapps/draw/plugins/comprehension.js 2>nul >nul
if %errorlevel% equ 0 (
    echo [OK] Plugin comprehension.js found
) else (
    echo [WARNING] Plugin file not found, but continuing...
)

REM Run tests
echo [6/6] Running Selenium tests...
echo.
echo ========================================
echo    Starting Test Execution
echo ========================================
echo.

mvn clean test -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true

set TEST_RESULT=%errorlevel%

echo.
if %TEST_RESULT% equ 0 (
    echo ========================================
    echo    [SUCCESS] All tests passed!
    echo ========================================
) else (
    echo ========================================
    echo    [FAILED] Tests completed with errors
    echo ========================================
    echo Check test reports in target\surefire-reports\
    echo Check screenshots in target\screenshots\
)

REM Stop containers
echo.
echo [CLEANUP] Stopping containers...
docker-compose down -v

echo.
echo ========================================
echo    Test execution completed
echo ========================================

if %TEST_RESULT% neq 0 (
    exit /b %TEST_RESULT%
)

pause