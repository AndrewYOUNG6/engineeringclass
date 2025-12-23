# 研途 - 计算机专业考研辅助平台

## 一键启动指南

本项目已配置为 Docker 容器化部署，您可以通过以下方式一键启动整个项目。

### 📋 前置要求

1. **安装 Docker Desktop**（Windows/Mac）或 **Docker Engine**（Linux）
   - Windows/Mac: 下载并安装 [Docker Desktop](https://www.docker.com/products/docker-desktop)
   - Linux: 参考 [Docker 官方安装指南](https://docs.docker.com/get-docker/)

2. **确保 Docker 正在运行**
   - Windows/Mac: 启动 Docker Desktop 应用
   - Linux: 运行 `sudo systemctl start docker`

### 🚀 快速启动

#### Windows 系统

1. 双击运行 `启动项目.bat` 文件
2. 等待所有服务启动完成（首次启动需要下载镜像和构建，可能需要 5-10 分钟）
3. 在浏览器中访问 `http://localhost`

#### Linux/Mac 系统

1. 打开终端，进入项目目录
2. 给启动脚本添加执行权限：
   ```bash
   chmod +x 启动项目.sh
   ```
3. 运行启动脚本：
   ```bash
   ./启动项目.sh
   ```
4. 等待所有服务启动完成
5. 在浏览器中访问 `http://localhost`

### 📝 手动启动（可选）

如果您想手动控制启动过程，可以使用以下命令：

```bash
# 使用生产环境配置启动
docker-compose -f docker-compose.prod.yml up -d --build

# 查看服务状态
docker-compose -f docker-compose.prod.yml ps

# 查看日志
docker-compose -f docker-compose.prod.yml logs -f

# 停止服务
docker-compose -f docker-compose.prod.yml down
```

### ⚙️ 环境配置

项目首次启动时会自动从 `.env.prod` 创建 `.env` 文件。如果需要修改配置：

1. 编辑 `.env` 文件（如果不存在，复制 `.env.prod` 创建）
2. 主要配置项：
   - `SPRING_PROFILES_ACTIVE`: Spring 配置文件（默认: tidb-prod）
   - `CLOUD_STORAGE_TYPE`: 存储类型（cos 或 local）
   - `COS_*`: 腾讯云 COS 配置（如果使用云存储）

**注意**: 数据库配置在 `Backend/computerscience/src/main/resources/application-tidb-prod.yml` 中，使用的是 TiDB Cloud 云数据库，无需本地安装数据库。

### 🌐 服务访问地址

启动成功后，可以通过以下地址访问：

- **前端页面**: http://localhost
- **后端 API**: http://localhost/api
- **后端直接访问**: http://localhost:8081

### 📦 项目架构

项目包含以下服务：

1. **前端服务** (frontend)
   - 基于 Vue.js 3 + Vite
   - 使用 Nginx 提供静态文件服务

2. **后端服务** (backend)
   - Spring Boot 2.7.18
   - Java 17
   - 端口: 8080（容器内）/ 8081（宿主机）

3. **Redis 服务** (redis)
   - 用于缓存和会话存储
   - 端口: 6379

4. **Nginx 反向代理** (nginx)
   - 统一入口，路由前端和后端请求
   - 端口: 80

### 🔧 常见问题

#### 1. 端口被占用

如果 80 端口或 8081 端口被占用，可以修改 `docker-compose.prod.yml` 中的端口映射：

```yaml
nginx:
  ports:
    - "8080:80"  # 改为其他端口，如 8080

backend:
  ports:
    - "8082:8080"  # 改为其他端口，如 8082
```

#### 2. 服务启动失败

- 检查 Docker 是否正常运行
- 查看日志: `docker-compose -f docker-compose.prod.yml logs [服务名]`
- 确保有足够的磁盘空间（至少 5GB）
- 确保网络连接正常（首次启动需要下载镜像）

#### 3. 前端无法访问后端 API

- 检查 Nginx 配置是否正确
- 查看 Nginx 日志: `docker-compose -f docker-compose.prod.yml logs nginx`
- 确认后端服务已正常启动: `docker-compose -f docker-compose.prod.yml ps`

#### 4. 数据库连接失败

- 确认 `application-tidb-prod.yml` 中的数据库配置正确
- 检查网络连接（TiDB Cloud 需要外网访问）
- 查看后端日志: `docker-compose -f docker-compose.prod.yml logs backend`

### 📊 查看服务状态

```bash
# 查看所有服务状态
docker-compose -f docker-compose.prod.yml ps

# 查看特定服务日志
docker-compose -f docker-compose.prod.yml logs -f backend
docker-compose -f docker-compose.prod.yml logs -f frontend
docker-compose -f docker-compose.prod.yml logs -f nginx
docker-compose -f docker-compose.prod.yml logs -f redis
```

### 🛑 停止服务

```bash
# 停止所有服务（保留数据）
docker-compose -f docker-compose.prod.yml stop

# 停止并删除容器（保留数据卷）
docker-compose -f docker-compose.prod.yml down

# 停止并删除容器和数据卷（谨慎使用）
docker-compose -f docker-compose.prod.yml down -v
```

### 📁 数据持久化

以下数据会被持久化保存：

- Redis 数据: `redis-data` volume
- 上传的文件: `upload-files` volume
- 临时文件: `upload-temp` volume

### 🔄 更新项目

如果需要更新项目代码：

1. 停止服务: `docker-compose -f docker-compose.prod.yml down`
2. 更新代码
3. 重新启动: `docker-compose -f docker-compose.prod.yml up -d --build`

### 📞 技术支持

如有问题，请查看：
- 项目文档: `DOC/` 目录
- API 文档: `DOC/完整API设计文档.md`
- 日志文件: `Backend/computerscience/logs/` 和 `nginx/logs/`

---

**祝您使用愉快！** 🎉


