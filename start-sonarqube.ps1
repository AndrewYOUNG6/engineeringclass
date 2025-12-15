# SonarQube 快速启动脚本 (PowerShell)
# 用于启动SonarQube代码质量分析服务

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  SonarQube 启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查Docker是否运行
Write-Host "[1/4] 检查Docker状态..." -ForegroundColor Yellow
try {
    docker ps | Out-Null
    Write-Host "✓ Docker 正在运行" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker 未运行，请先启动Docker Desktop" -ForegroundColor Red
    exit 1
}

# 启动PostgreSQL数据库
Write-Host ""
Write-Host "[2/4] 启动SonarQube数据库..." -ForegroundColor Yellow
docker-compose up -d sonarqube-db
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ 数据库启动成功" -ForegroundColor Green
} else {
    Write-Host "✗ 数据库启动失败" -ForegroundColor Red
    exit 1
}

# 等待数据库就绪
Write-Host ""
Write-Host "[3/4] 等待数据库就绪（10秒）..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# 启动SonarQube
Write-Host ""
Write-Host "[4/4] 启动SonarQube服务..." -ForegroundColor Yellow
docker-compose up -d sonarqube
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ SonarQube 启动成功" -ForegroundColor Green
} else {
    Write-Host "✗ SonarQube 启动失败" -ForegroundColor Red
    exit 1
}

# 显示服务状态
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  服务状态" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
docker-compose ps sonarqube-db sonarqube

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  访问信息" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "SonarQube URL: http://localhost:9000" -ForegroundColor Green
Write-Host "默认用户名: admin" -ForegroundColor Green
Write-Host "默认密码: admin" -ForegroundColor Green
Write-Host ""
Write-Host "提示: SonarQube首次启动需要1-2分钟初始化" -ForegroundColor Yellow
Write-Host "查看启动日志: docker-compose logs -f sonarqube" -ForegroundColor Yellow
Write-Host ""

# 询问是否查看日志
$viewLogs = Read-Host "是否查看启动日志? (y/n)"
if ($viewLogs -eq "y" -or $viewLogs -eq "Y") {
    Write-Host ""
    Write-Host "查看日志中... (按 Ctrl+C 退出)" -ForegroundColor Yellow
    docker-compose logs -f sonarqube
}


