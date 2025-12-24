@echo off
chcp 65001 >nul
echo ========================================
echo   快速重建 Docker 容器（保留缓存）
echo ========================================
echo.

echo [1/3] 停止现有容器...
docker-compose down
echo.

echo [2/3] 重新构建并启动（使用缓存）...
docker-compose up -d --build
if %errorlevel% neq 0 (
    echo [错误] 构建或启动失败
    pause
    exit 1
)
echo.

echo ========================================
echo   重建完成！
echo ========================================
echo.
echo 访问地址：http://localhost
echo.
pause

