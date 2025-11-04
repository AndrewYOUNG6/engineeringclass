# 构建阶段
FROM maven:3.8.5-openjdk-17 AS builder
WORKDIR /app

# 复制项目文件
COPY pom.xml .
COPY src ./src

# 执行构建，生成可执行的JAR包
RUN mvn clean package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:17-jre
WORKDIR /app

# 复制构建好的JAR包（使用通配符）
COPY --from=builder /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]