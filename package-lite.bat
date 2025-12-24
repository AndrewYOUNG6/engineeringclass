@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cls
echo ========================================
echo   研途项目 - 源代码打包脚本
echo   (轻量级，不含Docker镜像)
echo ========================================
echo.

REM 设置变量
set "SOURCE_DIR=%~dp0"
set "OUTPUT_DIR=%SOURCE_DIR%.."
for /f "tokens=2 delims==" %%I in ('wmic os get localdatetime /value') do set datetime=%%I
set "TIMESTAMP=%datetime:~0,8%_%datetime:~8,6%"
set "PACKAGE_NAME=研途项目-源代码包-v%TIMESTAMP%"
set "PACKAGE_PATH=%OUTPUT_DIR%\%PACKAGE_NAME%"
set "ZIP_FILE=%OUTPUT_DIR%\%PACKAGE_NAME%.zip"

REM 步骤1: 清理旧文件
echo [1/4] 清理旧的打包文件...
if exist "%PACKAGE_PATH%" (
    rd /s /q "%PACKAGE_PATH%" 2>nul
)
if exist "%ZIP_FILE%" (
    del /f /q "%ZIP_FILE%" 2>nul
)
echo.

REM 步骤2: 创建目录结构
echo [2/4] 创建打包目录...
mkdir "%PACKAGE_PATH%" 2>nul
mkdir "%PACKAGE_PATH%\software" 2>nul
echo.

REM 步骤3: 复制项目文件
echo [3/4] 复制项目文件...

REM 复制Docker配置
echo   复制Docker配置...
copy "%SOURCE_DIR%docker-compose.yml" "%PACKAGE_PATH%\software\" >nul && echo     ✓ docker-compose.yml
if exist "%SOURCE_DIR%.env" (
    copy "%SOURCE_DIR%.env" "%PACKAGE_PATH%\software\.env.example" >nul
) else (
    copy "%SOURCE_DIR%env.example" "%PACKAGE_PATH%\software\.env.example" >nul
)
echo     ✓ .env.example

REM 复制部署脚本
echo   复制部署脚本...
copy "%SOURCE_DIR%rebuild-restart.bat" "%PACKAGE_PATH%\software\" >nul && echo     ✓ rebuild-restart.bat
copy "%SOURCE_DIR%stop.bat" "%PACKAGE_PATH%\software\" >nul 2>&1 && echo     ✓ stop.bat

REM 复制nginx配置
echo   复制Nginx配置...
xcopy "%SOURCE_DIR%nginx" "%PACKAGE_PATH%\software\nginx\" /E /I /H /Y >nul && echo     ✓ nginx\

REM 复制说明文档
echo   复制文档...
copy "%SOURCE_DIR%README-部署说明.md" "%PACKAGE_PATH%\software\" >nul 2>&1 && echo     ✓ README

echo.

REM 步骤4: 创建说明文件
echo [4/4] 创建部署说明...
(
echo # 研途项目 - 源代码部署包
echo.
echo ## 📦 部署包说明
echo.
echo 本压缩包包含项目源代码和配置文件，需要网络连接下载Docker镜像。
echo.
echo ## 🚀 快速部署
echo.
echo 1. **解压压缩包**到任意目录
echo 2. **确保Docker Desktop已安装并运行**
echo 3. **确保有网络连接**（首次需要下载Docker镜像）
echo 4. 进入software目录
echo 5. 双击运行 `rebuild-restart.bat`
echo 6. 等待镜像下载和构建（首次约5-10分钟）
echo 7. 访问 **http://localhost:8080**
echo.
echo ## 📋 文件清单
echo.
echo - docker-compose.yml: Docker编排配置
echo - .env.example: 环境变量示例
echo - rebuild-restart.bat: 部署脚本
echo - nginx/: Nginx配置目录
echo.
echo ## ⚙️ 系统要求
echo.
echo - Docker Desktop（需预先安装）
echo - 网络连接（下载Docker镜像）
echo - 磁盘空间：至少5GB
echo - 内存：建议4GB以上
echo.
echo ## 📞 说明
echo.
echo 此为轻量级源代码包，首次部署需要网络下载Docker镜像。
echo 如需完全离线部署，请使用 package-offline.bat 生成完整离线包。
echo.
echo ---
echo 打包时间: %TIMESTAMP%
echo 部署方式: Docker在线部署
) > "%PACKAGE_PATH%\README.txt"
echo   说明文件已创建
echo.

REM 压缩打包
echo [5/5] 压缩打包文件...
echo   正在压缩...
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
        set /a FILE_SIZE_KB=%%~zA / 1024
        set /a FILE_SIZE_MB=%%~zA / 1048576
    )
    
    if !FILE_SIZE_MB! geq 1 (
        echo 文件大小: !FILE_SIZE_MB! MB
    ) else (
        echo 文件大小: !FILE_SIZE_KB! KB
    )
    echo.
    
    echo 清理临时目录...
    rd /s /q "%PACKAGE_PATH%" 2>nul
    
    echo.
    echo ✓ 源代码包打包完成！
    echo.
    echo 📦 使用说明:
    echo 1. 将压缩包发给其他用户
    echo 2. 解压后进入software目录
    echo 3. 运行 rebuild-restart.bat
    echo 4. 首次启动会自动下载和构建Docker镜像
    echo 5. 访问 http://localhost:8080
    echo.
    echo ⚠️  注意: 
    echo - 此为轻量级源代码包（几十MB）
    echo - 首次部署需要网络连接
    echo - 如需离线部署，请使用 package-offline.bat
) else (
    echo.
    echo [错误] 压缩失败
)

echo.
pause
