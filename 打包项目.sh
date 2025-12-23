#!/bin/bash

echo "========================================"
echo "  研途 - 计算机专业考研辅助平台"
echo "  项目打包脚本"
echo "========================================"
echo ""

# 设置打包文件名（包含日期时间）
timestamp=$(date +%Y%m%d_%H%M%S)
package_name="研途-计算机专业考研辅助平台_${timestamp}.zip"

echo "[1/5] 清理临时文件..."
# 删除临时文件
find Backend/computerscience -name "*.class" -type f -delete 2>/dev/null
find Backend/computerscience -name "*.log" -type f -delete 2>/dev/null
find Backend/computerscience -name "build_*.txt" -type f -delete 2>/dev/null
find Backend/computerscience -name "compile_log.txt" -type f -delete 2>/dev/null
find Backend/computerscience -name "debug_log.txt" -type f -delete 2>/dev/null
find Backend/computerscience -name "full_log.txt" -type f -delete 2>/dev/null
find Backend/computerscience -name "temp_*.txt" -type f -delete 2>/dev/null

echo "[2/5] 创建临时打包目录..."
temp_dir="package_temp"
rm -rf "$temp_dir"
mkdir -p "$temp_dir"

echo "[3/5] 复制项目文件（排除不必要的文件）..."

# 复制根目录文件
cp docker-compose.prod.yml "$temp_dir/" 2>/dev/null
cp docker-compose.yml "$temp_dir/" 2>/dev/null
cp 启动项目.bat "$temp_dir/" 2>/dev/null
cp 启动项目.sh "$temp_dir/" 2>/dev/null
cp README-启动说明.md "$temp_dir/" 2>/dev/null
cp 给老师的启动说明.txt "$temp_dir/" 2>/dev/null
cp 环境变量配置说明.txt "$temp_dir/" 2>/dev/null
cp 项目打包说明.md "$temp_dir/" 2>/dev/null
[ -f env.example ] && cp env.example "$temp_dir/"
[ -f .env.prod ] && cp .env.prod "$temp_dir/"

# 复制后端目录
mkdir -p "$temp_dir/Backend/computerscience"
cp -r Backend/computerscience/src "$temp_dir/Backend/computerscience/" 2>/dev/null
cp Backend/computerscience/pom.xml "$temp_dir/Backend/computerscience/" 2>/dev/null
cp Backend/computerscience/Dockerfile "$temp_dir/Backend/computerscience/" 2>/dev/null
[ -f Backend/computerscience/.dockerignore ] && cp Backend/computerscience/.dockerignore "$temp_dir/Backend/computerscience/"
cp Backend/computerscience/*.md "$temp_dir/Backend/computerscience/" 2>/dev/null
cp Backend/computerscience/*.yml "$temp_dir/Backend/computerscience/" 2>/dev/null
cp Backend/computerscience/*.properties "$temp_dir/Backend/computerscience/" 2>/dev/null
cp Backend/computerscience/*.template "$temp_dir/Backend/computerscience/" 2>/dev/null
cp Backend/*.md "$temp_dir/Backend/" 2>/dev/null
cp Backend/*.sh "$temp_dir/Backend/" 2>/dev/null

# 复制前端目录
mkdir -p "$temp_dir/Front"
cp -r Front/src "$temp_dir/Front/" 2>/dev/null
cp -r Front/public "$temp_dir/Front/" 2>/dev/null
cp Front/package.json "$temp_dir/Front/" 2>/dev/null
cp Front/package-lock.json "$temp_dir/Front/" 2>/dev/null
cp Front/Dockerfile "$temp_dir/Front/" 2>/dev/null
cp Front/nginx.conf "$temp_dir/Front/" 2>/dev/null
cp Front/vite.config.js "$temp_dir/Front/" 2>/dev/null
cp Front/eslint.config.js "$temp_dir/Front/" 2>/dev/null
cp Front/index.html "$temp_dir/Front/" 2>/dev/null
cp Front/main.js "$temp_dir/Front/" 2>/dev/null
[ -f Front/.dockerignore ] && cp Front/.dockerignore "$temp_dir/Front/"
[ -d Front/loginAndregister ] && cp -r Front/loginAndregister "$temp_dir/Front/"

# 复制 nginx 配置
cp -r nginx "$temp_dir/" 2>/dev/null
rm -rf "$temp_dir/nginx/logs"/*.log 2>/dev/null
mkdir -p "$temp_dir/nginx/logs"

# 复制文档目录
cp -r DOC "$temp_dir/" 2>/dev/null

# 复制其他重要文件
[ -d Frontend ] && cp -r Frontend "$temp_dir/"
for file in *.md; do
    if [ -f "$file" ] && [ "$file" != "README-启动说明.md" ] && [ "$file" != "项目打包说明.md" ]; then
        cp "$file" "$temp_dir/" 2>/dev/null
    fi
done

echo "[4/5] 创建排除文件列表..."
cat > "$temp_dir/打包排除文件说明.txt" << 'EOF'
Backend/computerscience/target/
Backend/computerscience/logs/
Backend/computerscience/data/
Backend/computerscience/upload/
Backend/computerscience/*.class
Backend/computerscience/*.log
Backend/computerscience/build_*.txt
Backend/computerscience/compile_log.txt
Backend/computerscience/debug_log.txt
Backend/computerscience/full_log.txt
Backend/computerscience/temp_*.txt
Backend/computerscience/CheckTiDB*.java
Backend/computerscience/Test*.java
Backend/computerscience/CreateTables.java
Backend/computerscience/CleanUsers.java
Backend/computerscience/GenerateToken*.java
Front/node_modules/
Front/dist/
nginx/logs/*.log
.git/
.idea/
.vscode/
*.iml
.DS_Store
Thumbs.db
EOF

echo "[5/5] 压缩打包..."
cd "$temp_dir"
zip -r "../$package_name" . -q
cd ..

if [ $? -ne 0 ]; then
    echo "[错误] 压缩失败，请检查是否安装了 zip 工具"
    echo "安装命令: sudo apt-get install zip (Ubuntu/Debian) 或 sudo yum install zip (CentOS/RHEL)"
    exit 1
fi

# 清理临时目录
rm -rf "$temp_dir"

echo ""
echo "========================================"
echo "  打包完成！"
echo "========================================"
echo ""
echo "打包文件: $package_name"
echo "文件位置: $(pwd)/$package_name"
echo ""
echo "打包内容:"
echo "  - 所有源代码"
echo "  - Docker 配置文件"
echo "  - 启动脚本"
echo "  - 项目文档"
echo ""
echo "已排除:"
echo "  - node_modules/ (前端依赖，会在 Docker 中安装)"
echo "  - target/ (后端构建产物，会在 Docker 中构建)"
echo "  - logs/ (日志文件)"
echo "  - .git/ (Git 版本控制)"
echo "  - 临时文件和测试文件"
echo ""
echo "文件大小:"
ls -lh "$package_name" | awk '{print "  " $5}'
echo ""


