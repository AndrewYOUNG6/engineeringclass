#!/bin/bash
# Docker 一键部署脚本 (Linux/Mac)
# 使用方法: ./deploy.sh [start|stop|restart|logs|status|build|clean]

set -e

ACTION=${1:-start}

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

echo -e "${CYAN}========================================="
echo -e "  研途 - 计算机专业考研辅助平台"
echo -e "  Docker 一键部署脚本"
echo -e "=========================================${NC}"
echo ""

# 检查 Docker 是否安装
check_docker() {
    if command -v docker &> /dev/null; then
        echo -e "${GREEN}✓ Docker 已安装: $(docker --version)${NC}"
        return 0
    else
        echo -e "${RED}✗ Docker 未安装，请先安装 Docker${NC}"
        return 1
    fi
}

# 检查 Docker Compose 是否安装
check_docker_compose() {
    if docker compose version &> /dev/null; then
        echo -e "${GREEN}✓ Docker Compose 已安装: $(docker compose version)${NC}"
        return 0
    elif command -v docker-compose &> /dev/null; then
        echo -e "${GREEN}✓ Docker Compose 已安装: $(docker-compose --version)${NC}"
        return 0
    else
        echo -e "${RED}✗ Docker Compose 未安装，请先安装 Docker Compose${NC}"
        return 1
    fi
}

# 检查环境变量文件
check_env_file() {
    if [ ! -f ".env" ]; then
        echo -e "${YELLOW}⚠ 未找到 .env 文件，正在从模板创建...${NC}"
        if [ -f "env.example" ]; then
            cp env.example .env
            echo -e "${GREEN}✓ 已创建 .env 文件，请根据需要修改配置${NC}"
        else
            echo -e "${YELLOW}⚠ 未找到环境变量模板文件（env.example）${NC}"
        fi
    else
        echo -e "${GREEN}✓ 找到 .env 配置文件${NC}"
    fi
}

# 创建必要的目录
init_directories() {
    local dirs=(
        "nginx/logs"
        "nginx/conf.d"
    )
    
    for dir in "${dirs[@]}"; do
        if [ ! -d "$dir" ]; then
            mkdir -p "$dir"
            echo -e "${GREEN}✓ 创建目录: $dir${NC}"
        fi
    done
}

# 启动服务
start_services() {
    echo ""
    echo -e "${YELLOW}开始启动服务...${NC}"
    echo -e "${YELLOW}这可能需要几分钟时间，请耐心等待...${NC}"
    echo ""
    
    if docker compose version &> /dev/null; then
        docker compose up -d --build
    else
        docker-compose up -d --build
    fi
    
    if [ $? -eq 0 ]; then
        echo ""
        echo -e "${GREEN}✓ 服务启动成功！${NC}"
        echo ""
        echo -e "${CYAN}服务访问地址:${NC}"
        echo -e "  前端: ${NC}http://localhost"
        echo -e "  后端 API: ${NC}http://localhost/api"
        echo -e "  后端直接访问: ${NC}http://localhost:8081"
        echo ""
        echo -e "${YELLOW}查看日志: ./deploy.sh logs${NC}"
        echo -e "${YELLOW}查看状态: ./deploy.sh status${NC}"
    else
        echo ""
        echo -e "${RED}✗ 服务启动失败，请检查错误信息${NC}"
        exit 1
    fi
}

# 停止服务
stop_services() {
    echo ""
    echo -e "${YELLOW}正在停止服务...${NC}"
    if docker compose version &> /dev/null; then
        docker compose down
    else
        docker-compose down
    fi
    echo -e "${GREEN}✓ 服务已停止${NC}"
}

# 重启服务
restart_services() {
    echo ""
    echo -e "${YELLOW}正在重启服务...${NC}"
    if docker compose version &> /dev/null; then
        docker compose restart
    else
        docker-compose restart
    fi
    echo -e "${GREEN}✓ 服务已重启${NC}"
}

# 查看日志
show_logs() {
    echo ""
    echo -e "${YELLOW}显示服务日志（按 Ctrl+C 退出）...${NC}"
    if docker compose version &> /dev/null; then
        docker compose logs -f
    else
        docker-compose logs -f
    fi
}

# 查看状态
show_status() {
    echo ""
    echo -e "${CYAN}服务状态:${NC}"
    if docker compose version &> /dev/null; then
        docker compose ps
    else
        docker-compose ps
    fi
    echo ""
    echo -e "${CYAN}容器资源使用:${NC}"
    docker stats --no-stream
}

# 构建镜像
build_images() {
    echo ""
    echo -e "${YELLOW}开始构建镜像...${NC}"
    if docker compose version &> /dev/null; then
        docker compose build --no-cache
    else
        docker-compose build --no-cache
    fi
    echo -e "${GREEN}✓ 镜像构建完成${NC}"
}

# 清理资源
clean_resources() {
    echo ""
    echo -e "${YELLOW}正在清理 Docker 资源...${NC}"
    echo -e "${YELLOW}这将删除所有停止的容器、未使用的网络和镜像...${NC}"
    
    read -p "确认清理? (y/N): " confirm
    if [ "$confirm" = "y" ] || [ "$confirm" = "Y" ]; then
        if docker compose version &> /dev/null; then
            docker compose down -v
        else
            docker-compose down -v
        fi
        docker system prune -f
        echo -e "${GREEN}✓ 清理完成${NC}"
    else
        echo -e "${YELLOW}已取消清理操作${NC}"
    fi
}

# 主流程
echo -e "${YELLOW}检查环境...${NC}"
check_docker || exit 1
check_docker_compose || exit 1
check_env_file
init_directories
echo ""

# 执行操作
case "$ACTION" in
    start)
        start_services
        ;;
    stop)
        stop_services
        ;;
    restart)
        restart_services
        ;;
    logs)
        show_logs
        ;;
    status)
        show_status
        ;;
    build)
        build_images
        ;;
    clean)
        clean_resources
        ;;
    *)
        echo -e "${RED}未知操作: $ACTION${NC}"
        echo "使用方法: ./deploy.sh [start|stop|restart|logs|status|build|clean]"
        exit 1
        ;;
esac

echo ""
echo -e "${GREEN}完成！${NC}"

