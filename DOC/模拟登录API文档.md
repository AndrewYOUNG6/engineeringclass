# 模拟登录API文档

## 概述

为了方便前端开发和测试，我们提供了模拟登录API功能。该功能不需要验证用户密码，只要提供邮箱即可登录。如果用户不存在，系统会自动创建一个临时用户。

## API接口

### 1. 模拟登录接口

- **URL**: `POST /api/mock/login`
- **功能描述**: 模拟用户登录，不验证密码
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

### 2. 获取预设测试用户

- **URL**: `GET /api/mock/users`
- **功能描述**: 获取预设的测试用户账户信息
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

## 使用示例

### 前端调用示例（JavaScript）

```javascript
// 模拟登录
async function mockLogin(email, password) {
  try {
    const response = await fetch('http://localhost:8080/api/mock/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ email, password })
    });
    
    const result = await response.json();
    if (result.success) {
      // 登录成功，保存用户信息
      localStorage.setItem('user', JSON.stringify(result.user));
      // 跳转到相应页面
      window.location.href = result.redirectPage;
    } else {
      console.error('登录失败:', result.message);
    }
  } catch (error) {
    console.error('网络错误:', error);
  }
}

// 获取预设测试用户
async function getMockUsers() {
  try {
    const response = await fetch('http://localhost:8080/api/mock/users');
    const result = await response.json();
    if (result.success) {
      return result.data;
    } else {
      console.error('获取用户失败:', result.message);
      return null;
    }
  } catch (error) {
    console.error('网络错误:', error);
    return null;
  }
}
```

## 注意事项

1. 模拟登录API仅用于开发和测试环境，不要在生产环境中使用
2. 模拟登录不会验证密码，任何密码都可以登录
3. 对于不存在的用户，系统会自动创建临时用户
4. 临时用户的ID固定为999，角色默认为LEARNER
5. 实际项目中应使用`/api/auth/login`进行真实的身份验证