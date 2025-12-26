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

REM Step 1: Stop and remove containers (keep images)
echo [1/3] Stopping and removing containers (keeping images)...
echo Executing: !DC_CMD! -f !COMPOSE_FILE! down --remove-orphans
!DC_CMD! -f !COMPOSE_FILE! down --remove-orphans
if !errorlevel! neq 0 (
    echo [WARN] Non-fatal error during cleanup, continuing...
) else (
    echo [OK] Containers stopped and removed.
)
echo.

REM Step 2: Recreate containers (fast rebuild with cache)
echo [2/3] Recreating containers...
echo This will rebuild only if source code changed (using Docker cache)...
echo.
!DC_CMD! -f !COMPOSE_FILE! up -d --build
if !errorlevel! neq 0 (
    echo.
    echo ========================================
    echo   [ERROR] Container Recreation Failed
    echo ========================================
    echo.
    echo Troubleshooting:
    echo   1. Check internet connection.
    echo   2. Ensure Docker Desktop is running.
    echo   3. Check disk space.
    echo   4. Try cleaning Docker build cache:
    echo      docker builder prune -af
    echo      docker image prune -af
    echo      Then run rebuild-docker-force.bat for a force rebuild.
    echo.
    pause
    exit /b 1
)
echo.
echo [OK] Containers recreated successfully.
echo.

REM Step 3: Wait for services
echo [3/3] Waiting for services to initialize (15s)...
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
