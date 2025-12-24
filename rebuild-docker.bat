@echo off
chcp 65001 >nul
echo ========================================
echo   重新构建并启动 Docker 容器
echo ========================================
echo.

echo [1/4] 停止并删除现有容器...
docker-compose down --remove-orphans
if %errorlevel% neq 0 (
    echo 警告: 停止容器时出现错误，继续执行...
)
echo.

echo [2/4] 删除旧的前端和后端镜像...
docker rmi software-frontend software-backend 2>nul
docker rmi computerscience_backend computerscience_frontend 2>nul
echo 镜像清理完成
echo.

echo [3/4] 重新构建镜像（不使用缓存）...
docker-compose build --no-cache
if %errorlevel% neq 0 (
    echo [错误] 构建失败，请检查错误信息
    pause
    exit 1
)
echo.

echo [4/4] 启动所有服务...
docker-compose up -d
if %errorlevel% neq 0 (
    echo [错误] 启动失败，请检查错误信息
    pause
    exit 1
)
echo.

echo ========================================
echo   重新构建完成！
echo ========================================
echo.
echo 访问地址：
echo   - 前端页面: http://localhost
echo   - 后端API: http://localhost:8081
echo.
echo 查看日志：
echo   docker-compose logs -f
echo.
pause

