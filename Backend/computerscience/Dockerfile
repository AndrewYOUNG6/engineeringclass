# 多阶段构建：构建阶段
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app

# 复制 pom.xml 并下载依赖（利用 Docker 缓存层）
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# 复制源代码并构建（移除 clean，使用增量编译以加快构建速度）
COPY src ./src
RUN mvn package -DskipTests

# 验证 JAR 文件是否存在
RUN ls -la /app/target/*.jar || (echo "JAR file not found!" && exit 1)

# 运行阶段：使用 JRE 镜像
FROM eclipse-temurin:17-jre-alpine

# 创建非 root 用户
RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

# 从构建阶段复制 JAR 文件（使用通配符匹配，避免版本号问题）
COPY --from=build /app/target/computerscience-*.jar app.jar

# 创建日志目录并设置权限
RUN mkdir -p /app/logs && chown -R spring:spring /app

# 切换到非 root 用户
USER spring

# 暴露端口（容器内使用 8080，tidb-prod profile 配置）
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]