# 计算机科学学习平台API设计文档

## 1. 项目概述

计算机科学学习平台是一个基于Spring Boot的后端服务，提供RESTful API接口，支持JSON数据传输格式。该平台为计算机科学学习者提供丰富的学习资源，包括视频课程、文档资料和练习题等。

## 2. 技术栈

- **框架**: Spring Boot 3.2.0
- **语言**: Java 17
- **构建工具**: Maven
- **服务器**: 内嵌Tomcat

## 3. API规范

### 3.1 统一响应格式

所有API接口都遵循统一的响应格式：

```json
{
  "success": true,           // 请求是否成功
  "message": "操作成功",     // 响应消息
  "data": {}                 // 响应数据（可选）
}
```

### 3.2 错误处理

当请求发生错误时，API会返回相应的错误信息：

```json
{
  "success": false,
  "message": "错误描述"
}
```

## 4. 认证接口

### 4.1 真实登录接口

- **URL**: `POST /api/auth/login`
- **功能描述**: 用户登录验证
- **请求参数**:
  ```json
  {
    "email": "user@example.com",    // 用户邮箱
    "password": "password123"       // 用户密码
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "登录成功",
    "user": {
      "id": 1,
      "email": "user@example.com",
      "password": "password123",
      "role": "LEARNER",
      "name": "张三",
      "avatar": "avatar.jpg"
    },
    "redirectPage": "/model"
  }
  ```

### 4.2 用户注册接口

- **URL**: `POST /api/auth/register`
- **功能描述**: 新用户注册
- **请求参数**:
  ```json
  {
    "email": "newuser@example.com",    // 用户邮箱
    "password": "password123",         // 用户密码
    "name": "张三"                     // 用户姓名
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "注册成功"
  }
  ```

### 4.3 密码重置接口

- **URL**: `POST /api/auth/forgot-password`
- **功能描述**: 用户密码重置
- **请求参数**:
  ```json
  {
    "email": "user@example.com"    // 用户邮箱
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "密码重置邮件已发送"
  }
  ```

### 4.4 模拟登录接口

- **URL**: `POST /api/mock/login`
- **功能描述**: 模拟用户登录，不验证密码（仅用于开发测试）
- **请求参数**:
  ```json
  {
    "email": "user@example.com",    // 用户邮箱
    "password": "any_password"      // 密码（不会验证）
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "模拟登录成功",
    "user": {
      "id": 1,
      "email": "user@example.com",
      "password": "any_password",
      "role": "LEARNER",
      "name": "临时用户",
      "avatar": "temp_avatar.jpg"
    },
    "redirectPage": "/model"
  }
  ```

### 4.5 获取预设测试用户

- **URL**: `GET /api/mock/users`
- **功能描述**: 获取预设的测试用户账户信息（仅用于开发测试）
- **请求参数**: 无
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "获取模拟用户成功",
    "data": {
      "learner": {
        "id": 1,
        "email": "learner@example.com",
        "password": "password123",
        "role": "LEARNER",
        "name": "学习者",
        "avatar": "avatar1.jpg"
      },
      "instructor": {
        "id": 2,
        "email": "instructor@example.com",
        "password": "password123",
        "role": "INSTRUCTOR",
        "name": "指导者",
        "avatar": "avatar2.jpg"
      },
      "admin": {
        "id": 3,
        "email": "admin@example.com",
        "password": "password123",
        "role": "ADMIN",
        "name": "管理者",
        "avatar": "avatar3.jpg"
      }
    }
  }
  ```

## 5. 学习资源接口

### 5.1 获取所有学习资源

- **URL**: `GET /api/resources`
- **功能描述**: 获取所有学习资源列表
- **请求参数**: 无
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "获取学习资源成功",
    "data": [
      {
        "id": 1,
        "title": "数据结构导论 - 基础数据结构总览与核心概念详解",
        "description": "数据结构是计算机科学的基础，本课程将介绍各种基础数据结构的概念和应用",
        "subject": "数据结构",
        "type": "video",
        "difficulty": "初级",
        "url": "/resources/video/1",
        "duration": 90,
        "downloadCount": 1024,
        "viewCount": 2150,
        "tags": ["数据结构", "基础", "导论"]
      }
      // 更多资源...
    ]
  }
  ```

### 5.2 根据学科领域获取学习资源

- **URL**: `GET /api/resources/subject/{subject}`
- **功能描述**: 根据学科领域获取学习资源
- **请求参数**:
  - `subject`: 学科领域（如"数据结构"、"操作系统"等）
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "获取学习资源成功",
    "data": [
      // 符合条件的资源列表
    ]
  }
  ```

### 5.3 根据资源类型获取学习资源

- **URL**: `GET /api/resources/type/{type}`
- **功能描述**: 根据资源类型获取学习资源
- **请求参数**:
  - `type`: 资源类型（如"video"、"document"、"exercise"等）
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "获取学习资源成功",
    "data": [
      // 符合条件的资源列表
    ]
  }
  ```

### 5.4 根据学科领域和资源类型获取学习资源

- **URL**: `GET /api/resources/subject/{subject}/type/{type}`
- **功能描述**: 同时根据学科领域和资源类型获取学习资源
- **请求参数**:
  - `subject`: 学科领域
  - `type`: 资源类型
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "获取学习资源成功",
    "data": [
      // 符合条件的资源列表
    ]
  }
  ```

### 5.5 搜索学习资源

- **URL**: `GET /api/resources/search?keyword={keyword}`
- **功能描述**: 根据关键词搜索学习资源
- **请求参数**:
  - `keyword`: 搜索关键词
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "搜索学习资源成功",
    "data": [
      // 匹配关键词的资源列表
    ]
  }
  ```

### 5.6 根据ID获取特定学习资源

- **URL**: `GET /api/resources/{id}`
- **功能描述**: 根据资源ID获取特定学习资源
- **请求参数**:
  - `id`: 资源ID
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "获取学习资源成功",
    "data": {
      // 特定资源的详细信息
    }
  }
  ```

## 6. 数据模型

### 6.1 用户(User)实体

| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 用户唯一标识 |
| email | String | 用户邮箱（唯一） |
| password | String | 用户密码（加密存储） |
| role | String | 用户角色（LEARNER/INSTRUCTOR/ADMIN） |
| name | String | 用户姓名 |
| avatar | String | 用户头像URL |

### 6.2 学习资源(Resource)实体

| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 资源唯一标识 |
| title | String | 资源标题 |
| description | String | 资源描述 |
| subject | String | 学科领域（数据结构、操作系统等） |
| type | String | 资源类型（video/document/exercise等） |
| difficulty | String | 难度等级（初级、中级、高级） |
| url | String | 资源访问链接 |
| duration | Long | 资源时长（分钟） |
| downloadCount | Integer | 下载次数 |
| viewCount | Integer | 浏览次数 |
| tags | List<String> | 资源标签列表 |

## 7. 部署说明

1. 确保系统已安装Java 17和Maven
2. 在项目根目录执行以下命令构建项目：
   ```
   mvn clean package
   ```
3. 运行构建后的JAR文件：
   ```
   java -jar target/computerscience-1.0.jar
   ```
4. 服务默认运行在端口8080上，可通过`http://localhost:8080`访问

## 8. 注意事项

1. 所有API接口均支持跨域请求（CORS）
2. 实际部署时需要配置数据库连接和安全认证
3. 当前版本使用内存数据存储，重启后数据会丢失
4. 建议在生产环境中添加API限流和更完善的安全措施
5. 模拟登录API仅用于开发和测试环境，不要在生产环境中使用
6. 模拟登录不会验证密码，任何密码都可以登录
7. 对于不存在的用户，系统会自动创建临时用户
8. 临时用户的ID固定为999，角色默认为LEARNER
9. 实际项目中应使用`/api/auth/login`进行真实的身份验证