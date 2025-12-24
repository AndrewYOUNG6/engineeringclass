@echo off
setlocal EnableDelayedExpansion
cls
echo ========================================
echo   Quick Restart (Offline Friendly)
echo ========================================
echo.

REM Set Docker Compose command
set "DC_CMD=docker-compose"
where docker-compose >nul 2>&1
if !errorlevel! neq 0 (
    where docker >nul 2>&1
    if !errorlevel! equ 0 (
        docker compose version >nul 2>&1
        if !errorlevel! equ 0 (
            set "DC_CMD=docker compose"
        )
    )
)

echo [INFO] Using command: !DC_CMD!
echo.

echo [1/2] Stopping containers...
!DC_CMD! stop
echo.

echo [2/2] Rebuilding and Starting (using cache)...
echo This will use local cached images if available.
echo.
!DC_CMD! up -d --build

if !errorlevel! neq 0 (
    echo.
    echo [ERROR] Failed to start.
    pause
    exit /b 1
)

echo.
echo ========================================
echo   Update Complete!
echo ========================================
echo.
echo Access URLs:
echo   - Frontend: http://localhost
echo   - Backend:  http://localhost:8081
echo.
pause
endlocal
