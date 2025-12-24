@echo off
setlocal EnableDelayedExpansion
cls
echo ========================================
echo   Rebuild and Start Docker Containers
echo ========================================
echo.

REM Set Docker Compose command
set "DC_CMD=docker-compose"

REM Check for docker-compose
where docker-compose >nul 2>&1
if !errorlevel! equ 0 goto CheckDockerRunning

REM Check for docker compose (v2)
where docker >nul 2>&1
if !errorlevel! equ 0 (
    docker compose version >nul 2>&1
    if !errorlevel! equ 0 (
        set "DC_CMD=docker compose"
        goto CheckDockerRunning
    )
)

echo [ERROR] docker-compose or docker command not found.
echo Please install Docker Desktop.
pause
exit /b 1

:CheckDockerRunning
echo [INFO] Using command: !DC_CMD!
echo.
echo [CHECK] Checking Docker status...
docker info >nul 2>&1
if !errorlevel! neq 0 (
    echo [ERROR] Docker is not running.
    echo Please start Docker Desktop and wait for it to be ready.
    echo.
    pause
    exit /b 1
)
echo [OK] Docker is running.
echo.

REM Check docker-compose.yml
if not exist docker-compose.yml (
    echo [ERROR] docker-compose.yml not found.
    echo Please run this script from the project root.
    echo.
    pause
    exit /b 1
)

REM Step 1: Clean up
echo [1/3] Stopping containers and cleaning up images...
echo Executing: !DC_CMD! down --rmi local --remove-orphans
!DC_CMD! down --rmi local --remove-orphans
if !errorlevel! neq 0 (
    echo [WARN] Non-fatal error during cleanup, continuing...
) else (
    echo [OK] Cleanup complete.
)
echo.

REM Step 2: Rebuild
echo [2/3] Rebuilding images (no cache)...
echo This may take a few minutes...
echo.
!DC_CMD! build --no-cache
if !errorlevel! neq 0 (
    echo.
    echo ========================================
    echo   [ERROR] Build Failed
    echo ========================================
    echo.
    echo Troubleshooting:
    echo   1. Check internet connection.
    echo   2. Ensure Docker Desktop is running.
    echo   3. Check disk space.
    echo.
    pause
    exit /b 1
)
echo.
echo [OK] Build successful.
echo.

REM Step 3: Start services
echo [3/3] Starting services...
!DC_CMD! up -d
if !errorlevel! neq 0 (
    echo.
    echo ========================================
    echo   [ERROR] Startup Failed
    echo ========================================
    echo.
    pause
    exit /b 1
)
echo [OK] Services started.
echo.

REM Wait for services
echo Waiting for services to initialize (15s)...
timeout /t 15 /nobreak >nul
echo.

REM Check status
echo Checking service status...
!DC_CMD! ps
echo.

echo ========================================
echo   Deployment Complete!
echo ========================================
echo.
echo Access URLs:
echo   - Frontend: http://localhost
echo   - Backend:  http://localhost:8081
echo.
echo Press any key to exit...
pause >nul
endlocal
