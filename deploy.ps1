# Docker 一键部署脚本 (Windows PowerShell)
# 使用方法: .\deploy.ps1 [start|stop|restart|logs|status|build|clean]

param(
    [Parameter(Position=0)]
    [ValidateSet("start", "stop", "restart", "logs", "status", "build", "clean")]
    [string]$Action = "start"
)

$ErrorActionPreference = "Stop"

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  研途 - 计算机专业考研辅助平台" -ForegroundColor Cyan
Write-Host "  Docker 一键部署脚本" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Docker 是否安装
function Test-Docker {
    try {
        $dockerVersion = docker --version
        Write-Host "Docker 已安装: $dockerVersion" -ForegroundColor Green
        return $true
    } catch {
        Write-Host "Docker 未安装或未启动，请先安装 Docker Desktop" -ForegroundColor Red
        return $false
    }
}

# 检查 Docker Compose 是否安装
function Test-DockerCompose {
    try {
        $composeVersion = docker compose version
        Write-Host "Docker Compose 已安装: $composeVersion" -ForegroundColor Green
        return $true
    } catch {
        Write-Host "Docker Compose 未安装，请先安装 Docker Compose" -ForegroundColor Red
        return $false
    }
}

# 检查环境变量文件
function Test-EnvFile {
    if (-not (Test-Path ".env")) {
        Write-Host "未找到 .env 文件，正在从模板创建..." -ForegroundColor Yellow
        if (Test-Path "env.example") {
            Copy-Item "env.example" ".env"
            Write-Host "已创建 .env 文件，请根据需要修改配置" -ForegroundColor Green
        } else {
            Write-Host "未找到环境变量模板文件（env.example）" -ForegroundColor Yellow
        }
    } else {
        Write-Host "找到 .env 配置文件" -ForegroundColor Green
    }
}

# 创建必要的目录
function Initialize-Directories {
    $directories = @(
        "nginx/logs",
        "nginx/conf.d"
    )
    
    foreach ($dir in $directories) {
        if (-not (Test-Path $dir)) {
            New-Item -ItemType Directory -Path $dir -Force | Out-Null
            Write-Host "创建目录: $dir" -ForegroundColor Green
        }
    }
}

# 启动服务
function Start-Services {
    Write-Host ""
    Write-Host "开始启动服务..." -ForegroundColor Yellow
    Write-Host "这可能需要几分钟时间，请耐心等待..." -ForegroundColor Yellow
    Write-Host ""
    
    docker compose up -d --build
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "服务启动成功！" -ForegroundColor Green
        Write-Host ""
        Write-Host "服务访问地址:" -ForegroundColor Cyan
        Write-Host "  前端: http://localhost" -ForegroundColor White
        Write-Host "  后端 API: http://localhost/api" -ForegroundColor White
        Write-Host "  后端直接访问: http://localhost:8081" -ForegroundColor White
        Write-Host ""
        Write-Host "查看日志: .\deploy.ps1 logs" -ForegroundColor Gray
        Write-Host "查看状态: .\deploy.ps1 status" -ForegroundColor Gray
    } else {
        Write-Host ""
        Write-Host "服务启动失败，请检查错误信息" -ForegroundColor Red
        exit 1
    }
}

# 停止服务
function Stop-Services {
    Write-Host ""
    Write-Host "正在停止服务..." -ForegroundColor Yellow
    docker compose down
    Write-Host "服务已停止" -ForegroundColor Green
}

# 重启服务
function Restart-Services {
    Write-Host ""
    Write-Host "正在重启服务..." -ForegroundColor Yellow
    docker compose restart
    Write-Host "服务已重启" -ForegroundColor Green
}

# 查看日志
function Show-Logs {
    Write-Host ""
    Write-Host "显示服务日志（按 Ctrl+C 退出）..." -ForegroundColor Yellow
    docker compose logs -f
}

# 查看状态
function Show-Status {
    Write-Host ""
    Write-Host "服务状态:" -ForegroundColor Cyan
    docker compose ps
    Write-Host ""
    Write-Host "容器资源使用:" -ForegroundColor Cyan
    docker stats --no-stream
}

# 构建镜像
function Build-Images {
    Write-Host ""
    Write-Host "开始构建镜像..." -ForegroundColor Yellow
    docker compose build --no-cache
    Write-Host "镜像构建完成" -ForegroundColor Green
}

# 清理资源
function Clean-Resources {
    Write-Host ""
    Write-Host "正在清理 Docker 资源..." -ForegroundColor Yellow
    Write-Host "这将删除所有停止的容器、未使用的网络和镜像..." -ForegroundColor Yellow
    
    $confirm = Read-Host "确认清理? (y/N)"
    if ($confirm -eq "y" -or $confirm -eq "Y") {
        docker compose down -v
        docker system prune -f
        Write-Host "清理完成" -ForegroundColor Green
    } else {
        Write-Host "已取消清理操作" -ForegroundColor Yellow
    }
}

# 主流程
Write-Host "检查环境..." -ForegroundColor Yellow
if (-not (Test-Docker)) { exit 1 }
if (-not (Test-DockerCompose)) { exit 1 }
Test-EnvFile
Initialize-Directories
Write-Host ""

# 执行操作
switch ($Action) {
    "start" {
        Start-Services
    }
    "stop" {
        Stop-Services
    }
    "restart" {
        Restart-Services
    }
    "logs" {
        Show-Logs
    }
    "status" {
        Show-Status
    }
    "build" {
        Build-Images
    }
    "clean" {
        Clean-Resources
    }
}

Write-Host ""
Write-Host "完成！" -ForegroundColor Green
