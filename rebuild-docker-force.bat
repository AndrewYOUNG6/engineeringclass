@echo off
setlocal EnableDelayedExpansion
cls
echo ========================================
echo   Force Rebuild Docker Containers
echo ========================================
echo.
echo [WARNING] This will force rebuild everything, which is slower.
echo Use rebuild-docker.bat for faster incremental rebuilds.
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

REM Step 1: Stop and remove containers (keep images)
echo [1/4] Stopping and removing containers (keeping images)...
echo Executing: !DC_CMD! -f !COMPOSE_FILE! down --remove-orphans
!DC_CMD! -f !COMPOSE_FILE! down --remove-orphans
if !errorlevel! neq 0 (
    echo [WARN] Non-fatal error during cleanup, continuing...
) else (
    echo [OK] Containers stopped and removed.
)
echo.

REM Step 2: Clean Docker build cache
echo [2/4] Cleaning Docker build cache...
echo This will remove all build cache to ensure a clean rebuild.
docker builder prune -af
if !errorlevel! equ 0 (
    echo [OK] Build cache cleaned.
) else (
    echo [WARN] Cache cleanup had issues, continuing...
)
echo.

REM Step 3: Clean unused images
echo [3/4] Cleaning unused images...
docker image prune -af
if !errorlevel! equ 0 (
    echo [OK] Unused images cleaned.
) else (
    echo [WARN] Image cleanup had issues, continuing...
)
echo.

REM Step 4: Force rebuild and recreate containers
echo [4/4] Force rebuilding and recreating containers...
echo This will rebuild everything from scratch (slower but ensures clean build)...
echo.
!DC_CMD! -f !COMPOSE_FILE! up -d --force-recreate --build
if !errorlevel! neq 0 (
    echo.
    echo ========================================
    echo   [ERROR] Force Rebuild Failed
    echo ========================================
    echo.
    echo Troubleshooting:
    echo   1. Check internet connection.
    echo   2. Ensure Docker Desktop is running.
    echo   3. Check disk space.
    echo   4. Check Docker logs for detailed error messages.
    echo.
    pause
    exit /b 1
)
echo.
echo [OK] Containers force rebuilt and recreated successfully.
echo.

REM Wait for services
echo Waiting for services to initialize (15s)...
timeout /t 15 /nobreak >nul
echo.

REM Check status
echo Checking service status...
!DC_CMD! -f !COMPOSE_FILE! ps
echo.

echo ========================================
echo   Force Rebuild Complete!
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

