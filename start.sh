#!/bin/bash

echo "========================================"
echo "  研途 - 计算机专业考研辅助平台"
echo "  一键启动脚本"
echo "========================================"
echo ""

# 检查 Docker 是否运行
if ! docker info > /dev/null 2>&1; then
    echo "[错误] Docker 未运行，请先启动 Docker"
    exit 1
fi

echo "[1/5] 检查 Docker 环境..."
docker --version
docker-compose --version
echo ""

# 检查并创建 .env 文件
echo "[2/5] 检查环境变量配置..."
if [ ! -f .env ]; then
    echo "[提示] .env 文件不存在，正在从 env.example 创建..."
    if [ -f env.example ]; then
        cp env.example .env
        echo "[提示] 已创建 .env 文件，请根据需要修改其中的腾讯云配置"
        echo "[提示] 如果不需要使用腾讯云存储，可以保持默认配置"
    else
        echo "[警告] env.example 文件不存在，将使用默认配置"
    fi
else
    echo "[提示] .env 文件已存在"
fi
echo ""

echo "[3/5] 停止并删除旧容器（如果存在）..."
# 先停止并删除 docker-compose 管理的容器
docker-compose -f docker-compose.demo.yml down --remove-orphans 2>/dev/null
# 强制删除可能存在的冲突容器
docker rm -f yantu-redis yantu-backend yantu-frontend yantu-nginx 2>/dev/null
echo ""

echo "[4/5] 启动所有服务（如果镜像不存在会自动构建）..."
docker-compose -f docker-compose.demo.yml up -d
if [ $? -ne 0 ]; then
    echo "[错误] 启动失败，正在尝试重新构建..."
    docker-compose -f docker-compose.demo.yml up -d --build
    if [ $? -ne 0 ]; then
        echo "[错误] 启动失败，请检查错误信息"
        exit 1
    fi
fi

echo ""
echo "[5/5] 等待服务启动..."
sleep 10

echo ""
echo "========================================"
echo "  启动完成！"
echo "========================================"
echo ""
echo "访问地址："
echo "  - 前端页面（通过Nginx）: http://localhost"
echo "  - 前端直连: http://localhost:3000"
echo "  - 后端API:  http://localhost/api"
echo "  - 后端直连: http://localhost:8081"
echo ""
echo "查看日志："
echo "  docker-compose -f docker-compose.demo.yml logs -f"
echo ""
echo "停止服务："
echo "  docker-compose -f docker-compose.demo.yml down"
echo ""

