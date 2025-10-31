#!/bin/bash

echo "正在测试TiDB Cloud连接..."
echo "主机: ${TIDB_HOST}"
echo "端口: ${TIDB_PORT}"
echo "数据库: ${TIDB_DATABASE}"
echo "用户名: ${TIDB_USERNAME}"

# 使用mysql客户端测试连接（如果可用）
if command -v mysql &> /dev/null; then
    echo "使用mysql客户端测试连接..."
    mysql -h "${TIDB_HOST}" -P "${TIDB_PORT}" -u "${TIDB_USERNAME}" -p"${TIDB_PASSWORD}" -D "${TIDB_DATABASE}" -e "SELECT 1;" 2>/dev/null
    if [ $? -eq 0 ]; then
        echo "✅ TiDB Cloud连接成功！"
    else
        echo "❌ TiDB Cloud连接失败，请检查配置"
        exit 1
    fi
else
    echo "mysql客户端未找到，跳过连接测试"
fi

echo "正在启动Spring Boot服务..."
mvn spring-boot:run -Dspring.profiles.active=tidb-active