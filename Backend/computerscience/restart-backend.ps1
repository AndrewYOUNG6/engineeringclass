# 重启后端服务脚本
Write-Host "=== 后端服务重启脚本 ===" -ForegroundColor Cyan
Write-Host ""

# 1. 停止运行在8082端口的进程
Write-Host "步骤 1: 正在停止运行在 8082 端口的进程..." -ForegroundColor Yellow
$connections = Get-NetTCPConnection -LocalPort 8082 -ErrorAction SilentlyContinue
if ($connections) {
    $processIds = $connections | Select-Object -ExpandProperty OwningProcess -Unique
    foreach ($processId in $processIds) {
        if ($processId) {
            Write-Host "  找到进程 PID: $processId，正在停止..." -ForegroundColor Yellow
            Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
        }
    }
    Start-Sleep -Seconds 2
    Write-Host "  进程已停止" -ForegroundColor Green
} else {
    Write-Host "  未找到运行在 8082 端口的进程" -ForegroundColor Green
}

# 2. 清理 target 目录
Write-Host ""
Write-Host "步骤 2: 正在清理 target 目录..." -ForegroundColor Yellow
if (Test-Path "target") {
    Remove-Item -Path "target" -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "  target 目录已清理" -ForegroundColor Green
} else {
    Write-Host "  target 目录不存在" -ForegroundColor Green
}

# 3. 编译项目
Write-Host ""
Write-Host "步骤 3: 正在编译项目..." -ForegroundColor Yellow
mvn compile -q

if ($LASTEXITCODE -eq 0) {
    Write-Host "  编译成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "步骤 4: 启动服务..." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "正在启动后端服务..." -ForegroundColor Cyan
    Write-Host "使用配置文件: tidb-prod" -ForegroundColor Gray
    Write-Host ""
    
    # 启动服务
    mvn spring-boot:run "-Dspring.profiles.active=tidb-prod"
} else {
    Write-Host ""
    Write-Host "编译失败，请检查错误信息" -ForegroundColor Red
    Write-Host ""
    Write-Host "如果编译失败，请手动执行以下命令：" -ForegroundColor Yellow
    Write-Host "  mvn clean compile" -ForegroundColor Cyan
    Write-Host '  mvn spring-boot:run "-Dspring.profiles.active=tidb-prod"' -ForegroundColor Cyan
}
