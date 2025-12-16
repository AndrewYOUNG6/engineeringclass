# SonarQube 使用指南

## 1. 访问 SonarQube 网页

### 访问地址
- **URL**: `http://localhost:9000`
- **默认用户名**: `admin`
- **默认密码**: `admin`（首次登录会要求修改）

### 首次登录步骤
1. 打开浏览器访问 `http://localhost:9000`
2. 使用默认账号登录
3. 系统会提示修改密码，请设置一个强密码
4. 登录成功后进入 SonarQube 主界面

---

## 2. 创建项目

### 方法一：手动创建（推荐首次使用）

1. **登录后点击右上角的 "+" 按钮**，选择 "Create Project"
2. **选择项目创建方式**：
   - 选择 "Manually"（手动创建）
3. **填写项目信息**：
   - **Project display name**: `计算机专业考研辅助平台`
   - **Project key**: `yan-tu-project`（必须与 `sonar-project.properties` 中的 `sonar.projectKey` 一致）
4. **点击 "Set Up"**
5. **选择分析方式**：
   - 选择 "With Maven"（因为项目使用 Maven）
6. **生成 Token**：
   - 输入 Token 名称（如：`yan-tu-project-token`）
   - 点击 "Generate"
   - **重要**：复制生成的 Token，稍后扫描时会用到

### 方法二：使用项目配置自动创建

项目已配置好 `sonar-project.properties`，可以直接运行扫描，SonarQube 会自动创建项目。

---

## 3. 运行代码扫描

### 方式一：使用 Maven 命令（推荐）

在项目根目录（`software/Backend/computerscience`）执行：

```bash
# Windows PowerShell
cd software\Backend\computerscience
mvn sonar:sonar

# Linux/Mac
cd software/Backend/computerscience
mvn sonar:sonar
```

### 方式二：使用 Maven 命令 + Token（如果需要认证）

如果 SonarQube 需要认证，使用以下命令：

```bash
mvn sonar:sonar -Dsonar.login=你的Token
```

### 方式三：使用环境变量

```bash
# Windows PowerShell
$env:SONAR_TOKEN="你的Token"
mvn sonar:sonar

# Linux/Mac
export SONAR_TOKEN="你的Token"
mvn sonar:sonar
```

---

## 4. 查看分析结果

### 在网页中查看

1. **访问项目页面**：
   - 登录 SonarQube 后，在首页可以看到项目列表
   - 点击项目名称进入详情页

2. **查看问题**：
   - **Issues**：查看所有代码问题
   - **Measures**：查看代码度量指标（代码覆盖率、复杂度等）
   - **Code**：查看源代码和问题位置

3. **问题分类**：
   - 🔴 **Blocker**：阻塞性问题，必须修复
   - 🟠 **Critical**：严重问题，建议修复
   - 🟡 **Major**：主要问题
   - 🔵 **Minor**：次要问题
   - ⚪ **Info**：信息提示

### 问题筛选和搜索

- 可以按严重程度、类型、文件等筛选问题
- 可以搜索特定的问题或文件
- 可以查看问题的详细说明和修复建议

---

## 5. 项目配置说明

### sonar-project.properties 配置

项目已配置 `software/Backend/computerscience/sonar-project.properties`：

```properties
# 项目标识（必须与SonarQube中创建的项目Key一致）
sonar.projectKey=yan-tu-project
sonar.projectName=计算机专业考研辅助平台

# SonarQube服务器地址
sonar.host.url=http://localhost:9000

# 源代码路径
sonar.sources=src/main/java
sonar.tests=src/test/java

# 排除文件/目录
sonar.exclusions=**/target/**,**/*.jar,**/generated-sources/**
```

### Maven 插件配置

`pom.xml` 中已配置 SonarQube Maven 插件：

```xml
<plugin>
    <groupId>org.sonarsource.scanner.maven</groupId>
    <artifactId>sonar-maven-plugin</artifactId>
    <version>3.10.0.2594</version>
</plugin>
```

---

## 6. 常用操作

### 重新扫描代码

```bash
cd software/Backend/computerscience
mvn clean compile sonar:sonar
```

### 查看扫描日志

扫描过程中会在控制台输出详细日志，包括：
- 连接 SonarQube 服务器
- 上传分析结果
- 扫描完成提示

### 设置质量门（Quality Gate）

1. 在 SonarQube 网页中，进入 **Quality Gates**
2. 可以创建自定义质量门或使用默认的
3. 设置通过/失败的条件（如：代码覆盖率、问题数量等）

---

## 7. 集成到 CI/CD（可选）

### GitHub Actions 示例

```yaml
name: SonarQube Analysis

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  sonarqube:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK
        uses: actions/setup-java@v3
        with:
          java-version: '8'
      - name: Run SonarQube Scanner
        run: |
          cd software/Backend/computerscience
          mvn sonar:sonar -Dsonar.login=${{ secrets.SONAR_TOKEN }}
```

---

## 8. 常见问题

### 问题1：无法连接到 SonarQube

**解决方案**：
- 检查 SonarQube 容器是否运行：`docker ps | grep sonarqube`
- 检查端口是否被占用：`netstat -an | findstr 9000`（Windows）
- 检查防火墙设置

### 问题2：认证失败

**解决方案**：
- 确认 Token 是否正确
- 检查 Token 是否过期
- 重新生成 Token 并更新命令

### 问题3：扫描失败

**解决方案**：
- 检查项目配置是否正确
- 确认源代码路径是否存在
- 查看 Maven 日志获取详细错误信息

### 问题4：项目未显示在 SonarQube 中

**解决方案**：
- 确认 `sonar.projectKey` 配置正确
- 检查扫描是否成功完成
- 刷新 SonarQube 网页

---

## 9. 最佳实践

1. **定期扫描**：建议在每次代码提交前或合并前运行扫描
2. **修复问题**：优先修复 Blocker 和 Critical 级别的问题
3. **设置质量门**：配置质量门，确保代码质量达标
4. **团队协作**：在 SonarQube 中设置团队成员，共同维护代码质量
5. **查看趋势**：定期查看代码质量趋势，了解项目改进情况

---

## 10. 快速开始命令

```bash
# 1. 确保 SonarQube 运行
docker ps | grep sonarqube

# 2. 进入项目目录
cd software/Backend/computerscience

# 3. 运行扫描
mvn clean compile sonar:sonar

# 4. 访问网页查看结果
# 浏览器打开: http://localhost:9000
```

---

## 11. 参考资源

- [SonarQube 官方文档](https://docs.sonarqube.org/)
- [SonarQube Maven 插件文档](https://docs.sonarqube.org/latest/analysis/scan/sonarscanner-for-maven/)
- [代码质量规则](https://rules.sonarsource.com/)

