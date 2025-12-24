@echo off
chcp 65001 >nul
echo ========================================
echo   简单重建 Docker 容器
echo ========================================
echo.

REM 检查 Docker 是否运行
docker info >nul 2>&1
if errorlevel 1 (
    echo [错误] Docker 未运行，请先启动 Docker Desktop
    pause
    exit /b 1
)

echo [1/3] 停止现有容器...
docker-compose down
echo.

echo [2/3] 重新构建并启动（使用缓存，速度较快）...
docker-compose up -d --build
if errorlevel 1 (
    echo.
    echo [错误] 构建或启动失败
    echo.
    echo 请尝试运行 rebuild-docker.bat 进行完全重建
    echo 或查看详细错误信息：
    echo   docker-compose logs
    echo.
    pause
    exit /b 1
)
echo.

echo ========================================
echo   重建完成！
echo ========================================
echo.
echo 访问地址：http://localhost
echo.
echo 查看日志：docker-compose logs -f
echo.
pause

