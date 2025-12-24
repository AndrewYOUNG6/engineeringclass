@echo off
setlocal EnableDelayedExpansion
cls
echo ========================================
echo   Rebuild and Start Docker Containers
echo ========================================
echo.

REM Set Docker Compose command and file
set "DC_CMD=docker-compose"
set "COMPOSE_FILE=docker-compose.demo.yml"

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
echo [INFO] Using compose file: !COMPOSE_FILE!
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

REM Check docker-compose.demo.yml
if not exist !COMPOSE_FILE! (
    echo [ERROR] !COMPOSE_FILE! not found.
    echo Please run this script from the project root.
    echo.
    pause
    exit /b 1
)

REM Check and create .env file
echo [CHECK] Checking environment variables configuration...
if not exist .env (
    echo [INFO] .env file not found, creating from env.example...
    if exist env.example (
        copy env.example .env >nul
        echo [INFO] .env file created. Please modify it with your configuration if needed.
    ) else (
        echo [WARN] env.example file not found, will use default configuration.
    )
) else (
    echo [OK] .env file exists.
)
echo.

REM Step 1: Clean up
echo [1/4] Stopping containers and cleaning up images...
echo Executing: !DC_CMD! -f !COMPOSE_FILE! down --rmi local --remove-orphans
!DC_CMD! -f !COMPOSE_FILE! down --rmi local --remove-orphans
if !errorlevel! neq 0 (
    echo [WARN] Non-fatal error during cleanup, continuing...
) else (
    echo [OK] Cleanup complete.
)
echo.

REM Step 2: Rebuild
echo [2/4] Rebuilding images (no cache)...
echo This may take a few minutes...
echo.
!DC_CMD! -f !COMPOSE_FILE! build --no-cache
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
echo [3/4] Starting services...
!DC_CMD! -f !COMPOSE_FILE! up -d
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
echo [4/4] Waiting for services to initialize (15s)...
timeout /t 15 /nobreak >nul
echo.

REM Check status
echo Checking service status...
!DC_CMD! -f !COMPOSE_FILE! ps
echo.

echo ========================================
echo   Deployment Complete!
echo ========================================
echo.
echo Access URLs:
echo   - Frontend (via Nginx): http://localhost
echo   - Frontend (direct):    http://localhost:3000
echo   - Backend API:          http://localhost/api
echo   - Backend (direct):     http://localhost:8081
echo.
echo Useful commands:
echo   View logs: !DC_CMD! -f !COMPOSE_FILE! logs -f
echo   Stop services: !DC_CMD! -f !COMPOSE_FILE! down
echo.
echo Press any key to exit...
pause >nul
endlocal
