@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cls
echo ========================================
echo   研途项目 - 离线部署包打包脚本
echo ========================================
echo.

REM 设置变量
set "SOURCE_DIR=%~dp0"
set "OUTPUT_DIR=%SOURCE_DIR%.."
for /f "tokens=2 delims==" %%I in ('wmic os get localdatetime /value') do set datetime=%%I
set "TIMESTAMP=%datetime:~0,8%_%datetime:~8,6%"
set "PACKAGE_NAME=研途项目-离线部署包-v%TIMESTAMP%"
set "PACKAGE_PATH=%OUTPUT_DIR%\%PACKAGE_NAME%"
set "ZIP_FILE=%OUTPUT_DIR%\%PACKAGE_NAME%.zip"
set "IMAGES_DIR=%PACKAGE_PATH%\docker-images"

REM 检查Docker
echo [检查] 检查Docker环境...
docker info >nul 2>&1
if !errorlevel! neq 0 (
    echo [错误] Docker未运行，请先启动Docker Desktop
    pause
    exit /b 1
)
echo [成功] Docker运行正常
echo.

REM 步骤1: 清理旧文件
echo [1/6] 清理旧的打包文件...
if exist "%PACKAGE_PATH%" (
    echo   删除旧的打包目录: %PACKAGE_PATH%
    rd /s /q "%PACKAGE_PATH%" 2>nul
)
if exist "%ZIP_FILE%" (
    echo   删除旧的压缩包: %ZIP_FILE%
    del /f /q "%ZIP_FILE%" 2>nul
)
echo.

REM 步骤2: 创建目录结构
echo [2/6] 创建打包目录结构...
mkdir "%PACKAGE_PATH%" 2>nul
mkdir "%PACKAGE_PATH%\software" 2>nul
mkdir "%IMAGES_DIR%" 2>nul
echo   打包目录已创建: %PACKAGE_PATH%
echo.

REM 步骤3: 构建Docker镜像
echo [3/6] 构建Docker镜像...
echo   这可能需要几分钟时间，请耐心等待...
echo.
docker-compose build --no-cache
if !errorlevel! neq 0 (
    echo [错误] Docker镜像构建失败
    pause
    exit /b 1
)
echo [成功] 所有镜像构建完成
echo.

REM 步骤4: 导出Docker镜像
echo [4/6] 导出Docker镜像为tar文件...
echo   这将创建离线部署所需的镜像文件...
echo.

REM 导出必需的镜像
echo   正在导出 backend 镜像...
docker save -o "%IMAGES_DIR%\backend.tar" software-backend:latest
if !errorlevel! equ 0 (echo     ✓ backend.tar 已导出) else (echo     ✗ backend.tar 导出失败)

echo   正在导出 frontend 镜像...
docker save -o "%IMAGES_DIR%\frontend.tar" software-frontend:latest
if !errorlevel! equ 0 (echo     ✓ frontend.tar 已导出) else (echo     ✗ frontend.tar 导出失败)

echo   正在导出 nginx 镜像...
docker save -o "%IMAGES_DIR%\nginx.tar" nginx:latest
if !errorlevel! equ 0 (echo     ✓ nginx.tar 已导出) else (echo     ✗ nginx.tar 导出失败)

echo   正在导出 redis 镜像...
docker save -o "%IMAGES_DIR%\redis.tar" redis:6.2-alpine
if !errorlevel! equ 0 (echo     ✓ redis.tar 已导出) else (echo     ✗ redis.tar 导出失败)

echo   正在导出 postgres 镜像...
docker save -o "%IMAGES_DIR%\postgres.tar" postgres:15-alpine
if !errorlevel! equ 0 (echo     ✓ postgres.tar 已导出) else (echo     ✗ postgres.tar 导出失败)

echo   正在导出 sonarqube 镜像...
docker save -o "%IMAGES_DIR%\sonarqube.tar" sonarqube:community
if !errorlevel! equ 0 (echo     ✓ sonarqube.tar 已导出) else (echo     ✗ sonarqube.tar 导出失败)

echo.
echo [成功] 所有Docker镜像已导出
echo.

REM 步骤5: 复制项目文件
echo [5/6] 复制项目文件...

REM 复制Docker配置
echo   复制Docker配置文件...
copy "%SOURCE_DIR%docker-compose.yml" "%PACKAGE_PATH%\software\" >nul && echo     ✓ docker-compose.yml
copy "%SOURCE_DIR%.env" "%PACKAGE_PATH%\software\.env.example" >nul 2>&1
if not exist "%SOURCE_DIR%.env" (
    copy "%SOURCE_DIR%env.example" "%PACKAGE_PATH%\software\.env.example" >nul 2>&1
)
echo     ✓ .env.example

REM 复制部署脚本
echo   复制部署脚本...
copy "%SOURCE_DIR%rebuild-restart.bat" "%PACKAGE_PATH%\software\" >nul && echo     ✓ rebuild-restart.bat
copy "%SOURCE_DIR%rebuild-restart.sh" "%PACKAGE_PATH%\software\" >nul 2>&1 && echo     ✓ rebuild-restart.sh
copy "%SOURCE_DIR%stop.bat" "%PACKAGE_PATH%\software\" >nul 2>&1 && echo     ✓ stop.bat
copy "%SOURCE_DIR%stop.sh" "%PACKAGE_PATH%\software\" >nul 2>&1 && echo     ✓ stop.sh

REM 复制nginx配置
echo   复制Nginx配置...
xcopy "%SOURCE_DIR%nginx" "%PACKAGE_PATH%\software\nginx\" /E /I /H /Y >nul && echo     ✓ nginx\

REM 复制说明文档
echo   复制文档...
copy "%SOURCE_DIR%README-部署说明.md" "%PACKAGE_PATH%\software\" >nul 2>&1 && echo     ✓ README-部署说明.md
copy "%SOURCE_DIR%README-离线部署.md" "%PACKAGE_PATH%\" >nul 2>&1 && echo     ✓ README-离线部署.md

echo.

REM 步骤6: 创建说明文件
echo [6/6] 创建部署说明...
(
echo # 研途项目 - 离线部署包
echo.
echo ## 📦 部署包说明
echo.
echo 本压缩包包含项目运行所需的所有Docker镜像和配置文件，可在**完全断网**的环境下部署。
echo.
echo ## 📋 文件清单
echo.
echo ```
echo 研途项目-离线部署包-v%TIMESTAMP%/
echo ├── software/              # 项目文件
echo │   ├── docker-compose.yml    # Docker编排配置
echo │   ├── .env.example          # 环境变量示例
echo │   ├── rebuild-restart.bat   # Windows部署脚本
echo │   ├── rebuild-restart.sh    # Linux/Mac部署脚本
echo │   ├── stop.bat              # Windows停止脚本
echo │   ├── stop.sh               # Linux/Mac停止脚本
echo │   └── nginx/                # Nginx配置
echo └── docker-images/        # Docker镜像文件（约2-3GB）
echo     ├── backend.tar
echo     ├── frontend.tar
echo     ├── nginx.tar
echo     ├── redis.tar
echo     ├── postgres.tar
echo     └── sonarqube.tar
echo ```
echo.
echo ## 🚀 快速部署（Windows）
echo.
echo 1. **解压压缩包**到任意目录
echo 2. **确保Docker Desktop已安装并运行**
echo 3. 进入software目录
echo 4. **双击运行** `rebuild-restart.bat`
echo 5. 等待服务启动（首次约3-5分钟）
echo 6. 访问 **http://localhost:8080**
echo.
echo ## 🐧 快速部署（Linux/Mac）
echo.
echo ```bash
echo # 1. 解压压缩包
echo unzip 研途项目-离线部署包-v%TIMESTAMP%.zip
echo.
echo # 2. 进入目录
echo cd software
echo.
echo # 3. 添加执行权限
echo chmod +x rebuild-restart.sh
echo.
echo # 4. 运行部署脚本
echo ./rebuild-restart.sh
echo.
echo # 5. 访问系统
echo # http://localhost:8080
echo ```
echo.
echo ## ⚙️ 系统要求
echo.
echo - **Docker**: 需要预先安装Docker Desktop（Windows/Mac）或Docker Engine（Linux）
echo - **磁盘空间**: 至少5GB可用空间
echo - **内存**: 建议4GB以上
echo - **端口**: 确保8080、8081、6379、9000端口未被占用
echo.
echo ## 📊 服务说明
echo.
echo 部署完成后，以下服务将启动：
echo.
echo - **前端服务**: http://localhost:8080
echo - **后端API**: http://localhost:8081
echo - **Redis缓存**: localhost:6379
echo - **SonarQube**: http://localhost:9000 （可选，代码质量分析）
echo.
echo ## 🛠️ 故障排除
echo.
echo ### Docker未启动
echo - Windows: 检查系统托盘是否有Docker图标
echo - Linux: 运行 `sudo systemctl status docker`
echo.
echo ### 端口被占用
echo 修改 `docker-compose.yml` 中的端口映射：
echo ```yaml
echo nginx:
echo   ports:
echo     - "9090:80"  # 将8080改为其他端口
echo ```
echo.
echo ### 镜像加载失败
echo 确保docker-images目录中的tar文件完整且未损坏
echo.
echo ## 📝 环境变量配置（可选）
echo.
echo 如需自定义配置：
echo 1. 复制 `.env.example` 为 `.env`
echo 2. 修改配置项
echo 3. 重启服务: `docker-compose restart`
echo.
echo ## 🔧 技术栈
echo.
echo - **前端**: Vue 3 + Vite + Element Plus
echo - **后端**: Spring Boot 3 + MyBatis Plus
echo - **数据库**: TiDB Cloud（云端）
echo - **缓存**: Redis
echo - **容器**: Docker + Docker Compose
echo.
echo ## 📞 技术支持
echo.
echo 如有问题，请联系开发团队。
echo.
echo ---
echo **打包时间**: %TIMESTAMP%
echo **部署方式**: 离线Docker容器化部署
) > "%PACKAGE_PATH%\README.txt"
echo   说明文件已创建
echo.

REM 压缩打包
echo [7/7] 压缩打包文件...
echo   正在压缩，这可能需要几分钟...
powershell -Command "Compress-Archive -Path '%PACKAGE_PATH%' -DestinationPath '%ZIP_FILE%' -Force" 2>nul

if exist "%ZIP_FILE%" (
    echo.
    echo ========================================
    echo   🎉 打包完成！
    echo ========================================
    echo.
    echo 压缩包位置: %ZIP_FILE%
    echo.
    
    REM 获取文件大小
    for %%A in ("%ZIP_FILE%") do (
        set /a FILE_SIZE_MB=%%~zA / 1048576
    )
    echo 文件大小: !FILE_SIZE_MB! MB
    echo.
    
    echo 清理临时目录...
    rd /s /q "%PACKAGE_PATH%" 2>nul
    
    echo.
    echo ✓ 离线部署包打包完成！
    echo.
    echo 📦 使用说明:
    echo 1. 将压缩包发给其他用户
    echo 2. 解压后进入software目录
    echo 3. 运行 rebuild-restart.bat（Windows）或 ./rebuild-restart.sh（Linux/Mac）
    echo 4. 访问 http://localhost:8080
    echo.
    echo 💡 提示: 部署机器需要预先安装Docker，但不需要联网！
) else (
    echo.
    echo [错误] 压缩失败
    echo 打包目录已保留在: %PACKAGE_PATH%
)

echo.
pause
