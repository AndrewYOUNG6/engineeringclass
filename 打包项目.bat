@echo off
chcp 65001 >nul
echo ========================================
echo   研途 - 计算机专业考研辅助平台
echo   项目打包脚本
echo ========================================
echo.

REM 设置打包文件名（包含日期时间）
for /f "tokens=2 delims==" %%I in ('wmic os get localdatetime /value') do set datetime=%%I
set timestamp=%datetime:~0,8%_%datetime:~8,6%
set package_name=研途-计算机专业考研辅助平台_%timestamp%.zip

echo [1/5] 清理临时文件...
REM 删除临时文件
if exist "Backend\computerscience\*.class" del /q "Backend\computerscience\*.class"
if exist "Backend\computerscience\*.log" del /q "Backend\computerscience\*.log"
if exist "Backend\computerscience\build_*.txt" del /q "Backend\computerscience\build_*.txt"
if exist "Backend\computerscience\compile_log.txt" del /q "Backend\computerscience\compile_log.txt"
if exist "Backend\computerscience\debug_log.txt" del /q "Backend\computerscience\debug_log.txt"
if exist "Backend\computerscience\full_log.txt" del /q "Backend\computerscience\full_log.txt"
if exist "Backend\computerscience\temp_*.txt" del /q "Backend\computerscience\temp_*.txt"

echo [2/5] 创建临时打包目录...
set temp_dir=package_temp
if exist "%temp_dir%" rmdir /s /q "%temp_dir%"
mkdir "%temp_dir%"

echo [3/5] 复制项目文件（排除不必要的文件）...

REM 复制根目录文件
copy "docker-compose.prod.yml" "%temp_dir%\" >nul 2>&1
copy "docker-compose.yml" "%temp_dir%\" >nul 2>&1
copy "启动项目.bat" "%temp_dir%\" >nul 2>&1
copy "启动项目.sh" "%temp_dir%\" >nul 2>&1
copy "README-启动说明.md" "%temp_dir%\" >nul 2>&1
copy "给老师的启动说明.txt" "%temp_dir%\" >nul 2>&1
copy "环境变量配置说明.txt" "%temp_dir%\" >nul 2>&1
copy "项目打包说明.md" "%temp_dir%\" >nul 2>&1
if exist "env.example" copy "env.example" "%temp_dir%\" >nul 2>&1
if exist ".env.prod" copy ".env.prod" "%temp_dir%\" >nul 2>&1

REM 复制后端目录（排除 target、logs、data、临时文件）
xcopy "Backend" "%temp_dir%\Backend\" /E /I /EXCLUDE:exclude_backend.txt >nul 2>&1
if not exist "%temp_dir%\Backend" mkdir "%temp_dir%\Backend"
xcopy "Backend\computerscience\src" "%temp_dir%\Backend\computerscience\src\" /E /I >nul 2>&1
xcopy "Backend\computerscience\pom.xml" "%temp_dir%\Backend\computerscience\" >nul 2>&1
xcopy "Backend\computerscience\Dockerfile" "%temp_dir%\Backend\computerscience\" >nul 2>&1
if exist "Backend\computerscience\.dockerignore" xcopy "Backend\computerscience\.dockerignore" "%temp_dir%\Backend\computerscience\" >nul 2>&1
if exist "Backend\computerscience\*.md" xcopy "Backend\computerscience\*.md" "%temp_dir%\Backend\computerscience\" >nul 2>&1
if exist "Backend\computerscience\*.yml" xcopy "Backend\computerscience\*.yml" "%temp_dir%\Backend\computerscience\" >nul 2>&1
if exist "Backend\computerscience\*.properties" xcopy "Backend\computerscience\*.properties" "%temp_dir%\Backend\computerscience\" >nul 2>&1
if exist "Backend\*.md" xcopy "Backend\*.md" "%temp_dir%\Backend\" >nul 2>&1
if exist "Backend\*.sh" xcopy "Backend\*.sh" "%temp_dir%\Backend\" >nul 2>&1

REM 复制前端目录（排除 node_modules、dist）
xcopy "Front" "%temp_dir%\Front\" /E /I /EXCLUDE:exclude_front.txt >nul 2>&1
if not exist "%temp_dir%\Front" mkdir "%temp_dir%\Front"
xcopy "Front\src" "%temp_dir%\Front\src\" /E /I >nul 2>&1
xcopy "Front\public" "%temp_dir%\Front\public\" /E /I >nul 2>&1
xcopy "Front\package.json" "%temp_dir%\Front\" >nul 2>&1
xcopy "Front\package-lock.json" "%temp_dir%\Front\" >nul 2>&1
xcopy "Front\Dockerfile" "%temp_dir%\Front\" >nul 2>&1
xcopy "Front\nginx.conf" "%temp_dir%\Front\" >nul 2>&1
xcopy "Front\vite.config.js" "%temp_dir%\Front\" >nul 2>&1
xcopy "Front\eslint.config.js" "%temp_dir%\Front\" >nul 2>&1
xcopy "Front\index.html" "%temp_dir%\Front\" >nul 2>&1
xcopy "Front\main.js" "%temp_dir%\Front\" >nul 2>&1
if exist "Front\.dockerignore" xcopy "Front\.dockerignore" "%temp_dir%\Front\" >nul 2>&1
if exist "Front\loginAndregister" xcopy "Front\loginAndregister" "%temp_dir%\Front\loginAndregister\" /E /I >nul 2>&1

REM 复制 nginx 配置
xcopy "nginx" "%temp_dir%\nginx\" /E /I >nul 2>&1
if exist "%temp_dir%\nginx\logs" rmdir /s /q "%temp_dir%\nginx\logs"
mkdir "%temp_dir%\nginx\logs"

REM 复制文档目录
xcopy "DOC" "%temp_dir%\DOC\" /E /I >nul 2>&1

REM 复制其他重要文件
if exist "Frontend" xcopy "Frontend" "%temp_dir%\Frontend\" /E /I >nul 2>&1
if exist "*.md" (
    for %%f in (*.md) do (
        if not "%%f"=="README-启动说明.md" if not "%%f"=="项目打包说明.md" (
            copy "%%f" "%temp_dir%\" >nul 2>&1
        )
    )
)

echo [4/5] 创建排除文件列表...
(
echo Backend\computerscience\target\
echo Backend\computerscience\logs\
echo Backend\computerscience\data\
echo Backend\computerscience\upload\
echo Backend\computerscience\*.class
echo Backend\computerscience\*.log
echo Backend\computerscience\build_*.txt
echo Backend\computerscience\compile_log.txt
echo Backend\computerscience\debug_log.txt
echo Backend\computerscience\full_log.txt
echo Backend\computerscience\temp_*.txt
echo Backend\computerscience\CheckTiDB*.java
echo Backend\computerscience\Test*.java
echo Backend\computerscience\CreateTables.java
echo Backend\computerscience\CleanUsers.java
echo Backend\computerscience\GenerateToken*.java
echo Front\node_modules\
echo Front\dist\
echo nginx\logs\*.log
echo .git\
echo .idea\
echo .vscode\
echo *.iml
echo .DS_Store
echo Thumbs.db
) > "%temp_dir%\打包排除文件说明.txt"

echo [5/5] 压缩打包...
REM 使用 PowerShell 压缩（Windows 10+）
powershell -Command "Compress-Archive -Path '%temp_dir%\*' -DestinationPath '%package_name%' -Force"

if errorlevel 1 (
    echo [错误] 压缩失败，请检查是否有压缩工具
    echo 提示: 如果系统没有 PowerShell，请手动压缩 %temp_dir% 目录
    pause
    exit /b 1
)

REM 清理临时目录
rmdir /s /q "%temp_dir%"

echo.
echo ========================================
echo   打包完成！
echo ========================================
echo.
echo 打包文件: %package_name%
echo 文件位置: %CD%\%package_name%
echo.
echo 打包内容:
echo   - 所有源代码
echo   - Docker 配置文件
echo   - 启动脚本
echo   - 项目文档
echo.
echo 已排除:
echo   - node_modules/ (前端依赖，会在 Docker 中安装)
echo   - target/ (后端构建产物，会在 Docker 中构建)
echo   - logs/ (日志文件)
echo   - .git/ (Git 版本控制)
echo   - 临时文件和测试文件
echo.
echo 文件大小:
for %%A in ("%package_name%") do echo   %%~zA 字节
echo.
pause


