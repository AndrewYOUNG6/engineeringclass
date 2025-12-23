#!/bin/bash

echo "========================================"
echo "  研途 - 计算机专业考研辅助平台"
echo "  一键启动脚本"
echo "========================================"
echo ""

# 检查 Docker 是否安装
if ! command -v docker &> /dev/null; then
    echo "[错误] 未检测到 Docker，请先安装 Docker"
    echo "安装指南: https://docs.docker.com/get-docker/"
    exit 1
fi

# 检查 Docker 是否运行
if ! docker info &> /dev/null; then
    echo "[错误] Docker 未运行，请先启动 Docker 服务"
    echo "启动命令: sudo systemctl start docker (Linux)"
    exit 1
fi

# 检查 docker-compose 是否安装
if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "[错误] 未检测到 docker-compose，请先安装"
    exit 1
fi

# 使用 docker compose (新版本) 或 docker-compose (旧版本)
if docker compose version &> /dev/null; then
    COMPOSE_CMD="docker compose"
else
    COMPOSE_CMD="docker-compose"
fi

echo "[1/4] 检查环境配置文件..."
if [ ! -f .env ]; then
    echo "[提示] 未找到 .env 文件，正在从 .env.prod 创建..."
    if [ -f .env.prod ]; then
        cp .env.prod .env
        echo "[提示] 已创建 .env 文件，请根据需要修改配置"
    else
        echo "[警告] 未找到 .env.prod 文件，将使用默认配置"
    fi
fi

echo "[2/4] 停止并删除旧容器（如果存在）..."
$COMPOSE_CMD -f docker-compose.prod.yml down

echo "[3/4] 构建并启动所有服务..."
echo "这可能需要几分钟时间，请耐心等待..."
$COMPOSE_CMD -f docker-compose.prod.yml up -d --build

if [ $? -ne 0 ]; then
    echo "[错误] 启动失败，请检查错误信息"
    exit 1
fi

echo "[4/4] 等待服务启动..."
sleep 10

echo ""
echo "========================================"
echo "  启动完成！"
echo "========================================"
echo ""
echo "服务访问地址:"
echo "  - 前端页面: http://localhost"
echo "  - 后端API: http://localhost/api"
echo "  - 后端直接访问: http://localhost:8081"
echo ""
echo "查看服务状态: $COMPOSE_CMD -f docker-compose.prod.yml ps"
echo "查看日志: $COMPOSE_CMD -f docker-compose.prod.yml logs -f"
echo "停止服务: $COMPOSE_CMD -f docker-compose.prod.yml down"
echo ""


