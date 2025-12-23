# 研途 - 计算机专业考研辅助平台打包脚本
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  研途 - 计算机专业考研辅助平台" -ForegroundColor Cyan
Write-Host "  项目打包脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 设置打包文件名
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$packageName = "研途-计算机专业考研辅助平台_$timestamp.zip"

Write-Host "[1/5] 清理临时文件..." -ForegroundColor Yellow
# 删除临时文件
Get-ChildItem -Path "Backend\computerscience" -Filter "*.class" -Recurse -ErrorAction SilentlyContinue | Remove-Item -Force
Get-ChildItem -Path "Backend\computerscience" -Filter "*.log" -Recurse -ErrorAction SilentlyContinue | Remove-Item -Force
Get-ChildItem -Path "Backend\computerscience" -Filter "build_*.txt" -ErrorAction SilentlyContinue | Remove-Item -Force
Get-ChildItem -Path "Backend\computerscience" -Filter "compile_log.txt" -ErrorAction SilentlyContinue | Remove-Item -Force
Get-ChildItem -Path "Backend\computerscience" -Filter "debug_log.txt" -ErrorAction SilentlyContinue | Remove-Item -Force
Get-ChildItem -Path "Backend\computerscience" -Filter "full_log.txt" -ErrorAction SilentlyContinue | Remove-Item -Force
Get-ChildItem -Path "Backend\computerscience" -Filter "temp_*.txt" -ErrorAction SilentlyContinue | Remove-Item -Force

Write-Host "[2/5] 创建临时打包目录..." -ForegroundColor Yellow
$tempDir = "package_temp"
if (Test-Path $tempDir) {
    Remove-Item -Path $tempDir -Recurse -Force
}
New-Item -ItemType Directory -Path $tempDir | Out-Null

Write-Host "[3/5] 复制项目文件..." -ForegroundColor Yellow

# 复制根目录文件
$rootFiles = @(
    "docker-compose.prod.yml",
    "docker-compose.yml",
    "启动项目.bat",
    "启动项目.sh",
    "README-启动说明.md",
    "给老师的启动说明.txt",
    "环境变量配置说明.txt",
    "项目打包说明.md",
    "env.example",
    ".env.prod"
)

foreach ($file in $rootFiles) {
    if (Test-Path $file) {
        Copy-Item -Path $file -Destination $tempDir -Force
    }
}

# 复制后端目录
$backendSrc = "Backend\computerscience\src"
$backendFiles = @(
    "Backend\computerscience\pom.xml",
    "Backend\computerscience\Dockerfile",
    "Backend\computerscience\.dockerignore"
)

if (Test-Path $backendSrc) {
    Copy-Item -Path $backendSrc -Destination "$tempDir\Backend\computerscience\src" -Recurse -Force
}

foreach ($file in $backendFiles) {
    if (Test-Path $file) {
        $destDir = "$tempDir\Backend\computerscience"
        if (-not (Test-Path $destDir)) {
            New-Item -ItemType Directory -Path $destDir -Force | Out-Null
        }
        Copy-Item -Path $file -Destination $destDir -Force
    }
}

# 复制后端配置文件
Get-ChildItem -Path "Backend\computerscience" -Filter "*.yml" -ErrorAction SilentlyContinue | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination "$tempDir\Backend\computerscience\" -Force
}
Get-ChildItem -Path "Backend\computerscience" -Filter "*.properties" -ErrorAction SilentlyContinue | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination "$tempDir\Backend\computerscience\" -Force
}
Get-ChildItem -Path "Backend\computerscience" -Filter "*.md" -ErrorAction SilentlyContinue | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination "$tempDir\Backend\computerscience\" -Force
}
Get-ChildItem -Path "Backend\computerscience" -Filter "*.template" -ErrorAction SilentlyContinue | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination "$tempDir\Backend\computerscience\" -Force
}

# 复制后端其他文件
Get-ChildItem -Path "Backend" -Filter "*.md" -ErrorAction SilentlyContinue | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination "$tempDir\Backend\" -Force
}
Get-ChildItem -Path "Backend" -Filter "*.sh" -ErrorAction SilentlyContinue | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination "$tempDir\Backend\" -Force
}

# 复制前端目录
$frontSrc = "Front\src"
$frontPublic = "Front\public"
$frontFiles = @(
    "Front\package.json",
    "Front\package-lock.json",
    "Front\Dockerfile",
    "Front\nginx.conf",
    "Front\vite.config.js",
    "Front\eslint.config.js",
    "Front\index.html",
    "Front\main.js",
    "Front\.dockerignore"
)

if (Test-Path $frontSrc) {
    Copy-Item -Path $frontSrc -Destination "$tempDir\Front\src" -Recurse -Force
}
if (Test-Path $frontPublic) {
    Copy-Item -Path $frontPublic -Destination "$tempDir\Front\public" -Recurse -Force
}

foreach ($file in $frontFiles) {
    if (Test-Path $file) {
        $destDir = "$tempDir\Front"
        if (-not (Test-Path $destDir)) {
            New-Item -ItemType Directory -Path $destDir -Force | Out-Null
        }
        Copy-Item -Path $file -Destination $destDir -Force
    }
}

# 复制前端 loginAndregister 目录
if (Test-Path "Front\loginAndregister") {
    Copy-Item -Path "Front\loginAndregister" -Destination "$tempDir\Front\loginAndregister" -Recurse -Force
}

# 复制 nginx 配置
if (Test-Path "nginx") {
    Copy-Item -Path "nginx" -Destination "$tempDir\nginx" -Recurse -Force
    # 清理日志文件
    if (Test-Path "$tempDir\nginx\logs") {
        Get-ChildItem -Path "$tempDir\nginx\logs" -Filter "*.log" -ErrorAction SilentlyContinue | Remove-Item -Force
    }
}

# 复制文档目录
if (Test-Path "DOC") {
    Copy-Item -Path "DOC" -Destination "$tempDir\DOC" -Recurse -Force
}

# 复制 Frontend 目录
if (Test-Path "Frontend") {
    Copy-Item -Path "Frontend" -Destination "$tempDir\Frontend" -Recurse -Force
}

# 复制其他 markdown 文件
Get-ChildItem -Path "." -Filter "*.md" -ErrorAction SilentlyContinue | ForEach-Object {
    if ($_.Name -ne "README-启动说明.md" -and $_.Name -ne "项目打包说明.md") {
        Copy-Item -Path $_.FullName -Destination $tempDir -Force
    }
}

Write-Host "[4/5] 创建排除文件说明..." -ForegroundColor Yellow
$excludeInfo = @"
打包排除文件说明
================

以下文件/目录已被排除，不会包含在打包文件中：

- Backend/computerscience/target/ (Maven 构建产物)
- Backend/computerscience/logs/ (日志文件)
- Backend/computerscience/data/ (数据库文件)
- Backend/computerscience/upload/ (上传文件)
- Backend/computerscience/*.class (编译后的类文件)
- Backend/computerscience/*.log (日志文件)
- Backend/computerscience/build_*.txt (构建日志)
- Backend/computerscience/CheckTiDB*.java (测试文件)
- Backend/computerscience/Test*.java (测试文件)
- Front/node_modules/ (前端依赖，会在 Docker 中安装)
- Front/dist/ (前端构建产物，会在 Docker 中构建)
- nginx/logs/*.log (Nginx 日志)
- .git/ (Git 版本控制)
- .idea/, .vscode/ (IDE 配置)
- *.iml (IDE 项目文件)
- .DS_Store, Thumbs.db (系统文件)

这些文件在 Docker 构建时会自动生成，不需要包含在打包文件中。
"@
$excludeInfo | Out-File -FilePath "$tempDir\打包排除文件说明.txt" -Encoding UTF8

Write-Host "[5/5] 压缩打包..." -ForegroundColor Yellow
Compress-Archive -Path "$tempDir\*" -DestinationPath $packageName -Force

if ($LASTEXITCODE -eq 0 -or $?) {
    # 清理临时目录
    Remove-Item -Path $tempDir -Recurse -Force
    
    $fileSize = (Get-Item $packageName).Length
    $fileSizeMB = [math]::Round($fileSize / 1MB, 2)
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  打包完成！" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "打包文件: $packageName" -ForegroundColor Cyan
    Write-Host "文件位置: $(Get-Location)\$packageName" -ForegroundColor Cyan
    Write-Host "文件大小: $fileSizeMB MB ($fileSize 字节)" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "打包内容:" -ForegroundColor Yellow
    Write-Host "  - 所有源代码"
    Write-Host "  - Docker 配置文件"
    Write-Host "  - 启动脚本"
    Write-Host "  - 项目文档"
    Write-Host ""
    Write-Host "已排除:" -ForegroundColor Yellow
    Write-Host "  - node_modules/ (前端依赖，会在 Docker 中安装)"
    Write-Host "  - target/ (后端构建产物，会在 Docker 中构建)"
    Write-Host "  - logs/ (日志文件)"
    Write-Host "  - .git/ (Git 版本控制)"
    Write-Host "  - 临时文件和测试文件"
    Write-Host ""
} else {
    Write-Host "[错误] 压缩失败！" -ForegroundColor Red
    exit 1
}


