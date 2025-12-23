#!/bin/bash
echo "正在停止所有服务..."
docker-compose -f docker-compose.demo.yml down
echo "服务已停止"

