# 研途项目 - 离线部署说明

## 📦 部署包概述

本离线部署包包含项目运行所需的所有Docker镜像和配置文件，支持在**完全断网**的环境下部署。

## 🎯 部署前准备

### 必需软件
- **Docker Desktop for Windows**
  - 下载地址: https://www.docker.com/products/docker-desktop/
  - 版本要求: 20.10 或更高
  - 可通过离线安装包安装

### 系统要求
- **操作系统**: Windows 10/11（64位）
- **内存**: 至少4GB可用内存
- **磁盘空间**: 至少5GB可用空间
- **端口**: 确保以下端口未被占用
  - 8080 (Nginx/前端)
  - 8081 (后端API)
  - 6379 (Redis)
  - 9000 (SonarQube，可选)

## 📝 部署步骤

### 步骤1: 制作离线部署包（在有网络的机器上）

1. 打开命令提示符，进入项目目录
2. 运行打包脚本：
   ```cmd
   package-offline.bat
   ```
3. 等待打包完成（约5-10分钟）
4. 在上级目录找到生成的压缩包：
   ```
   研途项目-离线部署包-vYYYYMMDD_HHMMSS.zip
   ```

### 步骤2: 部署到目标机器（可以断网）

1. **安装Docker Desktop**（如未安装）
   - 使用离线安装包或在线安装
   - 安装后启动Docker Desktop
   - 等待Docker完全启动（系统托盘有Docker图标）

2. **解压部署包**
   - 将压缩包复制到目标机器
   - 解压到任意目录，例如：`C:\Deploy\研途项目`

3. **运行部署脚本**
   - 进入 `software` 目录
   - 双击运行 `rebuild-restart.bat`
   - 等待镜像加载和服务启动（约3-5分钟）

4. **验证部署**
   - 打开浏览器访问: http://localhost:8080
   - 确认前端页面可以正常显示

## 📂 文件结构

```
研途项目-离线部署包-vYYYYMMDD_HHMMSS/
├── README.txt                    # 快速入门说明
├── software/                     # 项目文件
│   ├── docker-compose.yml        # Docker编排配置
│   ├── .env.example              # 环境变量示例
│   ├── rebuild-restart.bat       # 部署脚本
│   ├── stop.bat                  # 停止脚本
│   └── nginx/                    # Nginx配置
│       ├── nginx.conf
│       └── conf.d/
└── docker-images/               # Docker镜像（约2-3GB）
    ├── backend.tar              # 后端服务镜像
    ├── frontend.tar             # 前端服务镜像
    ├── nginx.tar                # Nginx镜像
    ├── redis.tar                # Redis缓存镜像
    ├── postgres.tar             # PostgreSQL镜像
    └── sonarqube.tar            # SonarQube镜像
```

## 🔧 常用操作

### 启动服务
```cmd
cd software
rebuild-restart.bat
```

### 停止服务
```cmd
cd software
stop.bat
```

或手动执行：
```cmd
docker-compose down
```

### 查看服务状态
```cmd
docker-compose ps
```

### 查看日志
```cmd
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f backend
docker-compose logs -f frontend
```

### 重启服务
```cmd
docker-compose restart
```

### 重启特定服务
```cmd
docker-compose restart backend
docker-compose restart frontend
```

## 🌐 访问地址

部署成功后，可通过以下地址访问：

- **前端页面**: http://localhost:8080
- **后端API**: http://localhost:8081
- **SonarQube**: http://localhost:9000 (初始账号: admin/admin)

## ⚠️ 故障排除

### 问题1: Docker未启动
**症状**: 运行脚本提示 "Docker未运行"

**解决方案**:
1. 检查系统托盘是否有Docker图标
2. 启动 Docker Desktop
3. 等待Docker完全启动（图标不再闪烁）
4. 重新运行部署脚本

### 问题2: 端口被占用
**症状**: 启动失败，提示端口已被使用

**解决方案**:
1. 查找占用端口的程序：
   ```cmd
   netstat -ano | findstr :8080
   ```
2. 结束占用端口的进程，或
3. 修改 `docker-compose.yml` 更改端口映射：
   ```yaml
   nginx:
     ports:
       - "9090:80"  # 将8080改为9090
   ```

### 问题3: 镜像加载失败
**症状**: 提示镜像加载失败

**解决方案**:
1. 检查 `docker-images` 目录是否存在
2. 检查tar文件是否完整（未损坏）
3. 确保磁盘空间充足
4. 尝试手动加载镜像：
   ```cmd
   docker load -i ..\docker-images\backend.tar
   ```

### 问题4: 服务无法访问
**症状**: 服务启动成功但无法访问

**解决方案**:
1. 检查防火墙设置，允许Docker访问
2. 确认服务已完全启动：
   ```cmd
   docker-compose ps
   ```
3. 等待1-2分钟让服务完全初始化
4. 检查日志查找错误：
   ```cmd
   docker-compose logs
   ```

### 问题5: 后端数据库连接失败
**症状**: 后端日志显示数据库连接错误

**说明**: 本项目使用TiDB Cloud云数据库，需要网络连接。如果是完全离线环境，数据库功能可能受限。

**解决方案**:
- 离线环境下，可以配置本地MySQL数据库替代
- 修改 `.env` 文件中的数据库配置

## 🔐 安全建议

1. **修改默认密码**: 部署后及时修改SonarQube默认密码
2. **环境变量**: 生产环境建议配置 `.env` 文件，设置安全的密钥
3. **防火墙**: 配置防火墙规则，只允许必要的端口访问
4. **更新**: 定期更新Docker镜像和依赖包

## 📊 性能优化

系统已内置以下性能优化：

1. **Redis缓存**: 试卷列表等数据自动缓存
2. **轻量级DTO**: 避免N+1查询问题
3. **连接池**: 数据库连接池优化
4. **静态资源**: Nginx缓存静态资源

预期性能指标：
- 试卷列表首次加载: 200-500ms
- 试卷列表缓存命中: <50ms
- 页面加载时间: <2秒

## 🆘 技术支持

如遇到其他问题，请：
1. 查看 `docker-compose logs` 获取详细日志
2. 检查Docker Desktop是否正常运行
3. 联系开发团队获取支持

## 📝 更新日志

### 版本特性
- ✅ 完全离线部署支持
- ✅ Docker容器化部署
- ✅ Redis缓存优化
- ✅ 自动健康检查
- ✅ 一键启动/停止

---

**部署方式**: Docker离线容器化部署  
**技术栈**: Vue 3 + Spring Boot 3 + Redis + TiDB Cloud  
**文档版本**: 2024-12
