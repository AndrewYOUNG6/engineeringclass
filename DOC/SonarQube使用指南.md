# SonarQube Docker 使用指南

## 📋 目录

1. [什么是SonarQube](#什么是sonarqube)
2. [快速开始](#快速开始)
3. [配置和使用](#配置和使用)
4. [代码分析](#代码分析)
5. [查看报告](#查看报告)
6. [常见问题](#常见问题)

---

## 什么是SonarQube

**SonarQube** 是一个开源的代码质量分析平台，可以：

- ✅ **代码质量检测** - 发现代码异味、技术债务
- ✅ **安全漏洞扫描** - 检测安全漏洞（OWASP Top 10）
- ✅ **代码覆盖率** - 测试覆盖率分析
- ✅ **代码重复检测** - 发现重复代码
- ✅ **代码规范检查** - 遵循编码标准
- ✅ **持续集成** - 支持CI/CD集成

---

## 快速开始

### 1. 启动SonarQube服务

```bash
# 进入项目目录
cd software

# 启动SonarQube（包含PostgreSQL数据库）
docker-compose up -d sonarqube-db sonarqube

# 或者启动所有服务（包括您的应用）
docker-compose up -d
```

### 2. 等待服务启动

SonarQube首次启动需要1-2分钟初始化，可以通过以下命令查看日志：

```bash
# 查看SonarQube启动日志
docker-compose logs -f sonarqube

# 查看数据库日志
docker-compose logs -f sonarqube-db
```

### 3. 访问SonarQube Web界面

- **URL**: http://localhost:9000
- **默认用户名**: `admin`
- **默认密码**: `admin`

首次登录会要求修改密码。

---

## 配置和使用

### 步骤1：创建项目

1. 登录SonarQube后，点击右上角 **"+"** → **"Create Project"**
2. 选择 **"Manually"**（手动创建）
3. 填写项目信息：
   - **Project display name**: `计算机专业考研辅助平台`
   - **Project key**: `yan-tu-project`（唯一标识）
4. 点击 **"Set Up"**

### 步骤2：生成Token

1. 点击 **"Generate a token"**
2. 输入Token名称：`maven-token`
3. 选择过期时间：`30 days`（或根据需要）
4. 点击 **"Generate"**
5. **重要**：复制生成的Token（只显示一次！）

Token示例：
```
squ_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

### 步骤3：配置Maven

在项目根目录创建或编辑 `software/Backend/computerscience/sonar-project.properties`：

```properties
# SonarQube项目配置
sonar.projectKey=yan-tu-project
sonar.projectName=计算机专业考研辅助平台
sonar.projectVersion=1.0

# 源代码路径
sonar.sources=src/main/java
sonar.tests=src/test/java

# 源代码编码
sonar.sourceEncoding=UTF-8

# Java版本
sonar.java.source=8
sonar.java.target=8

# 排除文件
sonar.exclusions=**/target/**,**/*.jar

# 测试覆盖率（如果配置了JaCoCo）
# sonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
```

### 步骤4：配置Maven settings.xml（可选）

如果不想在命令行传递Token，可以配置Maven settings.xml：

**Windows路径**: `C:\Users\你的用户名\.m2\settings.xml`

```xml
<settings>
    <pluginGroups>
        <pluginGroup>org.sonarsource.scanner.maven</pluginGroup>
    </pluginGroups>
    <profiles>
        <profile>
            <id>sonar</id>
            <activation>
                <activeByDefault>true</activeByDefault>
            </activation>
            <properties>
                <sonar.host.url>http://localhost:9000</sonar.host.url>
                <sonar.login>你的Token</sonar.login>
            </properties>
        </profile>
    </profiles>
</settings>
```

---

## 代码分析

### 方法一：使用Maven命令（推荐）

```bash
# 进入后端项目目录
cd software/Backend/computerscience

# 运行SonarQube分析
mvn clean verify sonar:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=你的Token
```

**Windows PowerShell:**
```powershell
cd software\Backend\computerscience
mvn clean verify sonar:sonar `
  -Dsonar.host.url=http://localhost:9000 `
  -Dsonar.login=你的Token
```

### 方法二：使用Maven配置文件

如果配置了`settings.xml`，可以直接运行：

```bash
mvn clean verify sonar:sonar
```

### 方法三：使用Docker运行分析

```bash
# 使用SonarQube Scanner Docker镜像
docker run --rm \
  -v "$(pwd)/Backend/computerscience:/usr/src" \
  -w /usr/src \
  sonarsource/sonar-scanner-cli \
  -Dsonar.projectKey=yan-tu-project \
  -Dsonar.sources=src \
  -Dsonar.host.url=http://host.docker.internal:9000 \
  -Dsonar.login=你的Token
```

---

## 查看报告

### 1. 在Web界面查看

1. 访问 http://localhost:9000
2. 点击项目名称进入项目详情
3. 查看分析结果：
   - **Overview** - 概览（质量门、代码覆盖率等）
   - **Issues** - 问题列表（Bug、漏洞、代码异味）
   - **Measures** - 度量指标（代码行数、复杂度等）
   - **Code** - 代码视图（逐文件查看问题）

### 2. 报告内容说明

#### 问题类型

- 🔴 **Bug** - 代码错误，可能导致程序异常
- 🟠 **Vulnerability** - 安全漏洞，可能被攻击者利用
- 🟡 **Code Smell** - 代码异味，影响代码可维护性

#### 严重程度

- **Blocker** - 阻塞性问题，必须立即修复
- **Critical** - 严重问题，应该尽快修复
- **Major** - 主要问题，建议修复
- **Minor** - 次要问题，可选修复
- **Info** - 信息提示

#### 质量门（Quality Gate）

- ✅ **Passed** - 通过质量门
- ❌ **Failed** - 未通过质量门

质量门标准包括：
- 新代码覆盖率
- 新代码重复率
- 新代码安全问题
- 技术债务

---

## 常见问题

### Q1: SonarQube启动失败？

**检查内存：**
```bash
# SonarQube需要至少2GB可用内存
docker stats sonarqube
```

**解决方案：**
- 关闭其他占用内存的应用
- 增加Docker内存限制
- 使用SonarQube LTS版本（更稳定）

### Q2: 无法连接到SonarQube？

**检查服务状态：**
```bash
docker-compose ps
docker-compose logs sonarqube
```

**确保服务已启动：**
```bash
# 等待服务完全启动（可能需要1-2分钟）
docker-compose up -d sonarqube-db sonarqube
# 查看日志直到看到 "SonarQube is operational"
docker-compose logs -f sonarqube
```

### Q3: Token在哪里找？

1. 登录SonarQube: http://localhost:9000
2. 点击右上角头像 → **"My Account"**
3. 选择 **"Security"** 标签
4. 在 **"Generate Tokens"** 部分创建新Token

### Q4: Maven分析失败？

**检查SonarQube服务：**
```bash
# 确保SonarQube正在运行
curl http://localhost:9000/api/system/status
```

**检查网络连接：**
```bash
# 测试连接
ping localhost
```

**检查Token：**
- 确保Token正确
- 确保Token未过期
- 重新生成Token

### Q5: 如何重置SonarQube？

```bash
# 停止服务
docker-compose down

# 删除数据卷（会清除所有数据）
docker volume rm software_sonarqube-db-data
docker volume rm software_sonarqube-data
docker volume rm software_sonarqube-extensions
docker volume rm software_sonarqube-logs

# 重新启动
docker-compose up -d sonarqube-db sonarqube
```

### Q6: 如何查看分析历史？

1. 在SonarQube项目页面
2. 点击 **"Activity"** 标签
3. 查看所有分析历史记录

### Q7: 如何配置质量门？

1. 登录SonarQube
2. 点击 **"Quality Gates"** → **"Create"**
3. 配置质量门规则
4. 在项目设置中应用质量门

---

## 高级配置

### 配置代码覆盖率（JaCoCo）

在`pom.xml`中添加JaCoCo插件：

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

在`sonar-project.properties`中配置：

```properties
sonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
```

### 排除特定文件

在`sonar-project.properties`中：

```properties
# 排除测试文件
sonar.exclusions=**/test/**,**/*Test.java

# 排除特定目录
sonar.exclusions=**/target/**,**/generated/**
```

---

## 常用命令

### Docker命令

```bash
# 启动SonarQube
docker-compose up -d sonarqube-db sonarqube

# 停止SonarQube
docker-compose stop sonarqube sonarqube-db

# 查看日志
docker-compose logs -f sonarqube

# 重启SonarQube
docker-compose restart sonarqube

# 查看服务状态
docker-compose ps
```

### Maven命令

```bash
# 运行分析
mvn clean verify sonar:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=你的Token

# 只分析不运行测试
mvn clean sonar:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=你的Token \
  -DskipTests
```

---

## 最佳实践

1. **定期分析** - 每次代码提交后运行分析
2. **修复高优先级问题** - 优先修复Blocker和Critical问题
3. **关注安全漏洞** - 及时修复安全漏洞
4. **提高覆盖率** - 目标达到80%以上测试覆盖率
5. **技术债务管理** - 定期处理技术债务

---

## 参考资源

- **SonarQube官网**: https://www.sonarqube.org/
- **文档**: https://docs.sonarqube.org/
- **社区版功能**: https://www.sonarqube.org/features/community/

---

## 下一步

1. ✅ 启动SonarQube服务
2. ✅ 创建项目并生成Token
3. ✅ 运行第一次代码分析
4. ✅ 查看分析报告
5. ✅ 修复发现的问题
6. ✅ 配置CI/CD集成（可选）

---

**提示**: SonarQube是代码质量分析工具，可以补充OWASP ZAP的安全测试，两者结合使用效果更好！


