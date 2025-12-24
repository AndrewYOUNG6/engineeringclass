@echo off
chcp 65001 >nul
echo ========================================
echo   研途项目 - 快速打包脚本
echo ========================================
echo.

REM 设置变量
set "SOURCE_DIR=%~dp0"
set "OUTPUT_DIR=%SOURCE_DIR%.."

REM 使用 PowerShell 获取时间戳（替代 wmic）
for /f "tokens=*" %%I in ('powershell -Command "Get-Date -Format \"yyyyMMdd_HHmmss\""') do set TIMESTAMP=%%I

set "PACKAGE_NAME=研途项目-镜像文件-v%TIMESTAMP%"
set "PACKAGE_PATH=%OUTPUT_DIR%\%PACKAGE_NAME%"
set "ZIP_FILE=%OUTPUT_DIR%\%PACKAGE_NAME%.zip"

echo [1/5] 清理旧的打包文件...
if exist "%PACKAGE_PATH%" (
    echo   删除旧的打包目录: %PACKAGE_PATH%
    rd /s /q "%PACKAGE_PATH%" 2>nul
)
if exist "%ZIP_FILE%" (
    echo   删除旧的压缩包: %ZIP_FILE%
    del /f /q "%ZIP_FILE%" 2>nul
)
echo.

echo [2/5] 创建打包目录...
mkdir "%PACKAGE_PATH%" 2>nul
mkdir "%PACKAGE_PATH%\software" 2>nul
echo   打包目录已创建: %PACKAGE_PATH%
echo.

echo [3/5] 复制必要文件...
echo   正在复制文件，请稍候...

REM 复制启动脚本和配置文件
if exist "%SOURCE_DIR%start.bat" (
    copy "%SOURCE_DIR%start.bat" "%PACKAGE_PATH%\software\" >nul 2>&1
    if exist "%PACKAGE_PATH%\software\start.bat" (
        echo     ✓ start.bat
    ) else (
        echo     ✗ start.bat [复制失败]
    )
) else (
    echo     ✗ start.bat [文件不存在]
)

if exist "%SOURCE_DIR%start.sh" (
    copy "%SOURCE_DIR%start.sh" "%PACKAGE_PATH%\software\" >nul 2>&1
    if exist "%PACKAGE_PATH%\software\start.sh" (
        echo     ✓ start.sh
    ) else (
        echo     ✗ start.sh [复制失败]
    )
) else (
    echo     ✗ start.sh [文件不存在]
)

if exist "%SOURCE_DIR%stop.bat" (
    copy "%SOURCE_DIR%stop.bat" "%PACKAGE_PATH%\software\" >nul 2>&1
    if exist "%PACKAGE_PATH%\software\stop.bat" (
        echo     ✓ stop.bat
    ) else (
        echo     ✗ stop.bat [复制失败]
    )
) else (
    echo     ✗ stop.bat [文件不存在]
)

if exist "%SOURCE_DIR%stop.sh" (
    copy "%SOURCE_DIR%stop.sh" "%PACKAGE_PATH%\software\" >nul 2>&1
    if exist "%PACKAGE_PATH%\software\stop.sh" (
        echo     ✓ stop.sh
    ) else (
        echo     ✗ stop.sh [复制失败]
    )
) else (
    echo     ✗ stop.sh [文件不存在]
)

if exist "%SOURCE_DIR%docker-compose.demo.yml" (
    copy "%SOURCE_DIR%docker-compose.demo.yml" "%PACKAGE_PATH%\software\" >nul 2>&1
    if exist "%PACKAGE_PATH%\software\docker-compose.demo.yml" (
        echo     ✓ docker-compose.demo.yml
    ) else (
        echo     ✗ docker-compose.demo.yml [复制失败]
    )
) else (
    echo     ✗ docker-compose.demo.yml [文件不存在]
)

if exist "%SOURCE_DIR%env.example" (
    copy "%SOURCE_DIR%env.example" "%PACKAGE_PATH%\software\" >nul 2>&1
    if exist "%PACKAGE_PATH%\software\env.example" (
        echo     ✓ env.example
    ) else (
        echo     ✗ env.example [复制失败]
    )
) else (
    echo     ✗ env.example [文件不存在]
)

if exist "%SOURCE_DIR%README-部署说明.md" (
    copy "%SOURCE_DIR%README-部署说明.md" "%PACKAGE_PATH%\software\" >nul 2>&1
    if exist "%PACKAGE_PATH%\software\README-部署说明.md" (
        echo     ✓ README-部署说明.md
    ) else (
        echo     ✗ README-部署说明.md [复制失败]
    )
) else (
    echo     ✗ README-部署说明.md [文件不存在]
)

REM 复制后端代码
echo   复制后端代码...
if exist "%SOURCE_DIR%Backend\computerscience\src" (
    xcopy "%SOURCE_DIR%Backend\computerscience\src" "%PACKAGE_PATH%\software\Backend\computerscience\src\" /E /I /H /Y >nul 2>&1 && echo     ✓ Backend\computerscience\src
)
if exist "%SOURCE_DIR%Backend\computerscience\pom.xml" (
    copy "%SOURCE_DIR%Backend\computerscience\pom.xml" "%PACKAGE_PATH%\software\Backend\computerscience\" >nul 2>&1 && echo     ✓ Backend\computerscience\pom.xml
)
if exist "%SOURCE_DIR%Backend\computerscience\Dockerfile" (
    copy "%SOURCE_DIR%Backend\computerscience\Dockerfile" "%PACKAGE_PATH%\software\Backend\computerscience\" >nul 2>&1 && echo     ✓ Backend\computerscience\Dockerfile
)

REM 复制前端代码
echo   复制前端代码...
if exist "%SOURCE_DIR%Front\src" (
    xcopy "%SOURCE_DIR%Front\src" "%PACKAGE_PATH%\software\Front\src\" /E /I /H /Y >nul 2>&1 && echo     ✓ Front\src
)
if exist "%SOURCE_DIR%Front\public" (
    xcopy "%SOURCE_DIR%Front\public" "%PACKAGE_PATH%\software\Front\public\" /E /I /H /Y >nul 2>&1 && echo     ✓ Front\public
)
if exist "%SOURCE_DIR%Front\package.json" (
    copy "%SOURCE_DIR%Front\package.json" "%PACKAGE_PATH%\software\Front\" >nul 2>&1 && echo     ✓ Front\package.json
)
if exist "%SOURCE_DIR%Front\package-lock.json" (
    copy "%SOURCE_DIR%Front\package-lock.json" "%PACKAGE_PATH%\software\Front\" >nul 2>&1 && echo     ✓ Front\package-lock.json
)
if exist "%SOURCE_DIR%Front\Dockerfile" (
    copy "%SOURCE_DIR%Front\Dockerfile" "%PACKAGE_PATH%\software\Front\" >nul 2>&1 && echo     ✓ Front\Dockerfile
)
if exist "%SOURCE_DIR%Front\nginx.conf" (
    copy "%SOURCE_DIR%Front\nginx.conf" "%PACKAGE_PATH%\software\Front\" >nul 2>&1 && echo     ✓ Front\nginx.conf
)
if exist "%SOURCE_DIR%Front\vite.config.js" (
    copy "%SOURCE_DIR%Front\vite.config.js" "%PACKAGE_PATH%\software\Front\" >nul 2>&1 && echo     ✓ Front\vite.config.js
)
if exist "%SOURCE_DIR%Front\index.html" (
    copy "%SOURCE_DIR%Front\index.html" "%PACKAGE_PATH%\software\Front\" >nul 2>&1 && echo     ✓ Front\index.html
)

REM 复制nginx配置
echo   复制Nginx配置...
if exist "%SOURCE_DIR%nginx\nginx.conf" (
    if not exist "%PACKAGE_PATH%\software\nginx" mkdir "%PACKAGE_PATH%\software\nginx" >nul 2>&1
    copy "%SOURCE_DIR%nginx\nginx.conf" "%PACKAGE_PATH%\software\nginx\" >nul 2>&1 && echo     ✓ nginx\nginx.conf
)

echo.

echo [4/5] 创建说明文件...
(
echo # 研途项目 - 镜像文件
echo.
echo ## 文件说明
echo.
echo 本压缩包包含项目运行所需的所有文件。
echo.
echo ## 快速启动
echo.
echo ### Windows 用户
echo 1. 解压本压缩包
echo 2. 确保已安装并启动 Docker Desktop
echo 3. 双击运行 `software\start.bat`
echo 4. 等待服务启动完成（约1-2分钟）
echo 5. 在浏览器中访问 http://localhost:3000
echo.
echo ### Linux/Mac 用户
echo 1. 解压本压缩包
echo 2. 确保已安装 Docker 和 Docker Compose
echo 3. 在终端中执行：
echo
echo    cd software
echo    chmod +x start.sh
echo    ./start.sh
echo    echo 4. 等待服务启动完成
echo 5. 在浏览器中访问 http://localhost:3000
echo.
echo ## 文件结构
echo.
echo - `start.bat` / `start.sh` - 启动脚本
echo - `stop.bat` / `stop.sh` - 停止脚本
echo - `docker-compose.demo.yml` - Docker Compose 配置
echo - `env.example` - 环境变量示例（需要复制为 .env）
echo - `README-部署说明.md` - 详细部署说明
echo - `Backend/` - 后端代码
echo - `Front/` - 前端代码
echo - `nginx/` - Nginx 配置
echo.
echo ## 注意事项
echo.
echo 1. 首次运行前，请确保 Docker Desktop 已启动
echo 2. 如果遇到端口冲突，请修改 `docker-compose.demo.yml` 中的端口映射
echo 3. 详细说明请查看 `README-部署说明.md`
) > "%PACKAGE_PATH%\README.txt"
echo   说明文件已创建
echo.

echo [5/5] 压缩打包文件...
echo   正在压缩，请稍候...

REM 使用 PowerShell 压缩，处理路径中的中文字符
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $packagePath='%PACKAGE_PATH%'; $zipFile='%ZIP_FILE%'; if (Test-Path $zipFile) { Remove-Item $zipFile -Force }; Compress-Archive -Path $packagePath -DestinationPath $zipFile -Force; if (Test-Path $zipFile) { Write-Host '压缩成功' } else { Write-Host '压缩失败'; exit 1 }" 2>nul

if exist "%ZIP_FILE%" (
    echo.
    echo ========================================
    echo   打包完成！
    echo ========================================
    echo.
    echo 压缩包位置: %ZIP_FILE%
    echo.
    
    REM 获取文件大小
    for %%A in ("%ZIP_FILE%") do (
        set "FILE_SIZE=%%~zA"
        set /a FILE_SIZE_MB=%%~zA / 1048576
    )
    echo 文件大小: %FILE_SIZE_MB% MB
    echo.
    
    echo 清理临时目录...
    rd /s /q "%PACKAGE_PATH%" 2>nul
    
    echo.
    echo ✓ 打包完成！可以提交给老师了。
) else (
    echo.
    echo [错误] 压缩失败，请检查错误信息
    echo 打包目录已保留在: %PACKAGE_PATH%
    echo.
    echo 可能的原因：
    echo 1. PowerShell 执行策略限制
    echo 2. 路径中包含特殊字符
    echo 3. 磁盘空间不足
)

echo.
pause
