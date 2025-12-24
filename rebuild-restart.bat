@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cls
echo ========================================
echo   研途项目 - 离线部署脚本
echo ========================================
echo.

REM 设置变量
set "SCRIPT_DIR=%~dp0"
set "IMAGES_DIR=%SCRIPT_DIR%..\docker-images"

REM 检查Docker
echo [检查] 检查Docker环境...
docker info >nul 2>&1
if !errorlevel! neq 0 (
    echo.
    echo ========================================
    echo   [错误] Docker未运行
    echo ========================================
    echo.
    echo 请先启动Docker Desktop，然后重新运行此脚本。
    echo.
    echo Windows用户:
    echo   - 检查系统托盘是否有Docker图标
    echo   - 启动Docker Desktop并等待其完全启动
    echo.
    pause
    exit /b 1
)
echo [成功] Docker运行正常
echo.

REM 检查镜像目录
if not exist "%IMAGES_DIR%" (
    echo [警告] 未找到docker-images目录
    echo.
    echo 如果这是在线部署，将直接构建镜像。
    echo 如果这是离线部署，请确保docker-images目录存在。
    echo.
    set "OFFLINE_MODE=0"
) else (
    echo [检测] 发现docker-images目录，使用离线部署模式
    set "OFFLINE_MODE=1"
)
echo.

REM 步骤1: 停止旧服务
echo [1/4] 停止现有服务...
docker-compose down 2>nul
echo [完成] 旧服务已停止
echo.

if "%OFFLINE_MODE%"=="1" (
    REM 离线模式：加载镜像
    echo [2/4] 加载Docker镜像（离线模式）...
    echo   这可能需要几分钟时间，请耐心等待...
    echo.
    
    if exist "%IMAGES_DIR%\backend.tar" (
        echo   正在加载 backend 镜像...
        docker load -i "%IMAGES_DIR%\backend.tar"
        if !errorlevel! equ 0 (echo     ✓ backend 镜像加载成功) else (echo     ✗ backend 镜像加载失败)
    )
    
    if exist "%IMAGES_DIR%\frontend.tar" (
        echo   正在加载 frontend 镜像...
        docker load -i "%IMAGES_DIR%\frontend.tar"
        if !errorlevel! equ 0 (echo     ✓ frontend 镜像加载成功) else (echo     ✗ frontend 镜像加载失败)
    )
    
    if exist "%IMAGES_DIR%\nginx.tar" (
        echo   正在加载 nginx 镜像...
        docker load -i "%IMAGES_DIR%\nginx.tar"
        if !errorlevel! equ 0 (echo     ✓ nginx 镜像加载成功) else (echo     ✗ nginx 镜像加载失败)
    )
    
    if exist "%IMAGES_DIR%\redis.tar" (
        echo   正在加载 redis 镜像...
        docker load -i "%IMAGES_DIR%\redis.tar"
        if !errorlevel! equ 0 (echo     ✓ redis 镜像加载成功) else (echo     ✗ redis 镜像加载失败)
    )
    
    if exist "%IMAGES_DIR%\postgres.tar" (
        echo   正在加载 postgres 镜像...
        docker load -i "%IMAGES_DIR%\postgres.tar"
        if !errorlevel! equ 0 (echo     ✓ postgres 镜像加载成功) else (echo     ✗ postgres 镜像加载失败)
    )
    
    if exist "%IMAGES_DIR%\sonarqube.tar" (
        echo   正在加载 sonarqube 镜像...
        docker load -i "%IMAGES_DIR%\sonarqube.tar"
        if !errorlevel! equ 0 (echo     ✓ sonarqube 镜像加载成功) else (echo     ✗ sonarqube 镜像加载失败)
    )
    
    echo.
    echo [成功] 所有镜像加载完成
    echo.
    
    REM 跳过构建步骤
    echo [3/4] 跳过构建（使用已加载的镜像）...
    echo.
) else (
    REM 在线模式：构建镜像
    echo [2/4] 检查镜像...
    echo   在线模式：将从源代码构建镜像
    echo.
    
    echo [3/4] 构建Docker镜像...
    echo   这可能需要几分钟时间...
    echo.
    docker-compose build
    if !errorlevel! neq 0 (
        echo.
        echo ========================================
        echo   [错误] 镜像构建失败
        echo ========================================
        echo.
        echo 故障排除:
        echo   1. 检查网络连接
        echo   2. 查看错误日志
        echo   3. 尝试重新运行脚本
        echo.
        pause
        exit /b 1
    )
    echo [成功] 镜像构建完成
    echo.
)

REM 步骤4: 启动服务
echo [4/4] 启动服务...
docker-compose up -d
if !errorlevel! neq 0 (
    echo.
    echo ========================================
    echo   [错误] 服务启动失败
    echo ========================================
    echo.
    echo 请检查日志: docker-compose logs
    echo.
    pause
    exit /b 1
)
echo.

REM 等待服务启动
echo [等待] 服务正在初始化，请稍候（15秒）...
timeout /t 15 /nobreak >nul
echo.

REM 检查服务状态
echo [状态] 检查服务运行状态...
echo.
docker-compose ps
echo.

echo ========================================
echo   🎉 部署完成！
echo ========================================
echo.
echo 📊 服务访问地址:
echo   - 前端页面: http://localhost:8080
echo   - 后端API:  http://localhost:8081
echo   - SonarQube: http://localhost:9000 （首次访问需等待几分钟）
echo.
echo 📝 常用命令:
echo   - 查看日志: docker-compose logs -f
echo   - 停止服务: docker-compose down
echo   - 重启服务: docker-compose restart
echo.
echo 💡 提示:
echo   - 首次启动后端需要连接TiDB Cloud数据库
echo   - SonarQube首次启动需要几分钟初始化
echo   - 默认账号密码请查看README文档
echo.

if "%OFFLINE_MODE%"=="1" (
    echo ✅ 离线部署模式: 所有镜像已从本地加载
) else (
    echo ⚠️  在线部署模式: 镜像已从源代码构建
)
echo.

pause
