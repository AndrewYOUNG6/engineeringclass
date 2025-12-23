@echo off
chcp 65001 >nul
echo ========================================
echo   研途 - 计算机专业考研辅助平台
echo   一键启动脚本
echo ========================================
echo.

REM 检查 Docker 是否安装
docker --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Docker，请先安装 Docker Desktop
    echo 下载地址: https://www.docker.com/products/docker-desktop
    pause
    exit /b 1
)

REM 检查 Docker 是否运行
docker info >nul 2>&1
if errorlevel 1 (
    echo [错误] Docker 未运行，请先启动 Docker Desktop
    pause
    exit /b 1
)

echo [1/4] 检查环境配置文件...
if not exist .env (
    echo [提示] 未找到 .env 文件，正在从 .env.prod 创建...
    if exist .env.prod (
        copy .env.prod .env >nul
        echo [提示] 已创建 .env 文件，请根据需要修改配置
    ) else (
        echo [警告] 未找到 .env.prod 文件，将使用默认配置
    )
)

REM 检查 docker-compose 命令（支持新版本 docker compose 和旧版本 docker-compose）
docker compose version >nul 2>&1
if errorlevel 1 (
    set COMPOSE_CMD=docker-compose
) else (
    set COMPOSE_CMD=docker compose
)

echo [2/4] 停止并删除旧容器（如果存在）...
%COMPOSE_CMD% -f docker-compose.prod.yml down

echo [3/4] 构建并启动所有服务...
echo 这可能需要几分钟时间，请耐心等待...
%COMPOSE_CMD% -f docker-compose.prod.yml up -d --build

if errorlevel 1 (
    echo [错误] 启动失败，请检查错误信息
    pause
    exit /b 1
)

echo [4/4] 等待服务启动...
timeout /t 10 /nobreak >nul

echo.
echo ========================================
echo   启动完成！
echo ========================================
echo.
echo 服务访问地址:
echo   - 前端页面: http://localhost
echo   - 后端API: http://localhost/api
echo   - 后端直接访问: http://localhost:8081
echo.
echo 查看服务状态: %COMPOSE_CMD% -f docker-compose.prod.yml ps
echo 查看日志: %COMPOSE_CMD% -f docker-compose.prod.yml logs -f
echo 停止服务: %COMPOSE_CMD% -f docker-compose.prod.yml down
echo.
pause

