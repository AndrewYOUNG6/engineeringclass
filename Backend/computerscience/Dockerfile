# 多阶段构建：构建阶段
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app

# 复制 pom.xml 并下载依赖（利用 Docker 缓存层）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码并构建
COPY src ./src
RUN mvn clean package -DskipTests

# 运行阶段：使用 JRE 镜像（更小）
FROM eclipse-temurin:17-jre-alpine

# 安装 curl 用于健康检查
RUN apk add --no-cache curl

# 创建非 root 用户
RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

# 从构建阶段复制 JAR 文件
COPY --from=build /app/target/computerscience-v1.0.jar app.jar

# 创建日志目录并设置权限
RUN mkdir -p /app/logs && chown -R spring:spring /app

# 切换到非 root 用户
USER spring

# 暴露端口
EXPOSE 8081

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8081/ || exit 1

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]