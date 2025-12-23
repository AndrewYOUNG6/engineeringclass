# 研途 - 计算机专业考研辅助平台

## 项目简介

基于 Spring Boot + Vue.js 的计算机专业考研辅助平台，包含学习资源管理、在线问答、模拟考试等功能。

## 系统要求

- **Docker Desktop**: 已安装并运行
- **操作系统**: Windows 10/11, macOS, 或 Linux
- **内存**: 至少 4GB RAM（推荐 8GB）
- **磁盘空间**: 至少 5GB 可用空间

## 快速启动

### Windows 用户

1. **启动 Docker Desktop**
   - 确保 Docker Desktop 已启动并运行

2. **运行启动脚本**
   - 双击 `start.bat` 文件
   - 等待所有服务启动完成（约 1-2 分钟）

3. **访问系统**
   - 前端页面: http://localhost:3000
   - 后端API: http://localhost/api

### Linux/Mac 用户

1. **确保 Docker 运行**
   ```bash
   docker info
   ```

2. **运行启动脚本**
   ```bash
   chmod +x start.sh
   ./start.sh
   ```

3. **访问系统**
   - 前端页面: http://localhost:3000
   - 后端API: http://localhost/api

## 停止服务

### Windows
双击 `stop.bat` 文件

### Linux/Mac
```bash
./stop.sh
```

## 项目结构

```
software/
├── start.bat / start.sh      # 启动脚本
├── stop.bat / stop.sh        # 停止脚本
├── docker-compose.demo.yml   # Docker Compose 配置
├── env.example               # 环境变量示例
├── Backend/                  # 后端代码（Spring Boot）
│   └── computerscience/
│       ├── src/              # 源代码
│       ├── pom.xml           # Maven 配置
│       └── Dockerfile        # 后端镜像构建文件
├── Front/                    # 前端代码（Vue.js）
│   ├── src/                  # 源代码
│   ├── package.json          # 依赖配置
│   └── Dockerfile            # 前端镜像构建文件
└── nginx/                    # Nginx 配置
    └── nginx.conf            # 反向代理配置
```

## 服务说明

启动后会创建以下 Docker 容器：

- **yantu-redis**: Redis 缓存服务（端口 6379）
- **yantu-backend**: 后端服务（端口 8080）
- **yantu-frontend**: 前端服务（端口 3000）
- **yantu-nginx**: Nginx 反向代理（端口 80）

## 环境配置

首次运行前，系统会自动从 `env.example` 创建 `.env` 文件。

如需使用腾讯云存储，请编辑 `.env` 文件配置以下信息：

```env
TENCENT_SECRET_ID=your_secret_id
TENCENT_SECRET_KEY=your_secret_key
TENCENT_REGION=ap-guangzhou
TENCENT_BUCKET=your_bucket_name
CLOUD_STORAGE_TYPE=cos
```

如不需要云存储，可保持默认配置（使用本地存储）。

## 常见问题

### 1. Docker 未运行
**错误**: `Docker 未运行，请先启动 Docker Desktop`

**解决**: 启动 Docker Desktop 后重新运行启动脚本

### 2. 端口被占用
**错误**: `端口已被占用`

**解决**: 
- 修改 `docker-compose.demo.yml` 中的端口映射
- 或关闭占用端口的其他程序

### 3. 服务启动失败
**解决步骤**:
1. 查看日志: `docker-compose -f docker-compose.demo.yml logs`
2. 检查 Docker Desktop 资源是否充足
3. 尝试重启 Docker Desktop

### 4. 前端无法访问后端
**解决**: 
- 检查 `Front/nginx.conf` 中的 API 代理配置
- 确保后端服务已正常启动

## 查看日志

```bash
# 查看所有服务日志
docker-compose -f docker-compose.demo.yml logs -f

# 查看特定服务日志
docker-compose -f docker-compose.demo.yml logs -f backend
docker-compose -f docker-compose.demo.yml logs -f frontend
```

## 重新构建镜像

如果修改了代码，需要重新构建镜像：

```bash
# 重新构建所有镜像
docker-compose -f docker-compose.demo.yml build

# 重新构建特定服务
docker-compose -f docker-compose.demo.yml build backend
docker-compose -f docker-compose.demo.yml build frontend
```

## 默认账户

系统启动后，需要先注册账户才能使用。

## 技术支持

如遇到问题，请检查：
1. Docker Desktop 是否正常运行
2. 端口是否被占用
3. 系统资源是否充足
4. 查看服务日志排查错误

---

**注意**: 首次启动需要下载和构建镜像，可能需要较长时间，请耐心等待。
