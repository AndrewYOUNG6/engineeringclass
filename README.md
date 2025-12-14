# 研途 - 计算机专业考研辅助平台

## 🚀 Docker 一键部署

### 快速开始

#### Windows 用户

```powershell
# 1. 进入项目目录
cd C:\Users\zcl\Desktop\ruangong\gitee\software

# 2. 一键启动
.\deploy.ps1 start
```

#### Linux/Mac 用户

```bash
# 1. 进入项目目录
cd /path/to/software

# 2. 赋予执行权限（首次需要）
chmod +x deploy.sh

# 3. 一键启动
./deploy.sh start
```

### 部署命令

| 操作 | Windows | Linux/Mac |
|------|---------|-----------|
| 启动服务 | `.\deploy.ps1 start` | `./deploy.sh start` |
| 停止服务 | `.\deploy.ps1 stop` | `./deploy.sh stop` |
| 重启服务 | `.\deploy.ps1 restart` | `./deploy.sh restart` |
| 查看日志 | `.\deploy.ps1 logs` | `./deploy.sh logs` |
| 查看状态 | `.\deploy.ps1 status` | `./deploy.sh status` |
| 重新构建 | `.\deploy.ps1 build` | `./deploy.sh build` |
| 清理资源 | `.\deploy.ps1 clean` | `./deploy.sh clean` |

### 访问地址

部署成功后，访问以下地址：

- **前端应用**: http://localhost
- **后端 API**: http://localhost/api
- **后端直接访问**: http://localhost:8081

### 环境配置

首次部署前，脚本会自动从 `env.example` 创建 `.env` 文件。如需配置云存储等，请编辑 `.env` 文件。

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+

### 项目结构

```
software/
├── Backend/              # 后端服务（Spring Boot）
│   └── computerscience/
├── Front/                # 前端服务（Vue.js）
├── nginx/                # Nginx 配置
├── docker-compose.yml    # Docker Compose 配置
├── deploy.ps1           # Windows 部署脚本
├── deploy.sh            # Linux/Mac 部署脚本
└── env.example          # 环境变量模板
```

### 服务架构

- **Redis**: 缓存服务（端口 6379）
- **Backend**: Spring Boot 后端服务（端口 8081）
- **Frontend**: Vue.js 前端应用
- **Nginx**: 反向代理服务器（端口 80）

### 故障排查

查看详细部署文档：
- 📖 [快速开始指南](./快速开始.md)
- 📖 [详细部署步骤](./部署步骤.md)

### 更多信息

- 项目文档: 查看 `DOC/` 目录
- API 文档: 查看 `API设计文档.md`

---

**祝部署顺利！** 🎉

