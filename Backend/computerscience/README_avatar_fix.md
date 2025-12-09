# 头像URL不匹配问题修复指南

## 问题描述

**发现的问题：**
- COS桶内文件名：`avatar_540003_1765264189318.jpg`（在根目录）
- 数据库URL：`/api/files/avatars/avatar_540003_1765264189318.jpg`（包含 `avatars/` 目录）

**原因：**
- 之前上传时可能使用了不同版本的代码
- 或者COS上传时自动去掉了目录前缀

## 解决方案

### 方案1：修改数据库URL（推荐）

更新数据库中的URL，去掉 `avatars/` 前缀，使其匹配COS中的实际文件位置。

**执行SQL：**
```sql
-- 预览需要修复的记录
SELECT 
    id,
    username,
    avatar_url as current_url,
    CONCAT('/api/files/', SUBSTRING(avatar_url, LOCATE('/avatars/', avatar_url) + 9)) as fixed_url
FROM users
WHERE avatar_url LIKE '/api/files/avatars/%';

-- 确认无误后执行修复
UPDATE users
SET avatar_url = CONCAT('/api/files/', SUBSTRING(avatar_url, LOCATE('/avatars/', avatar_url) + 9)),
    updated_at = NOW()
WHERE avatar_url LIKE '/api/files/avatars/%';
```

**修复后：**
- 数据库URL：`/api/files/avatar_540003_1765264189318.jpg`
- COS文件：`avatar_540003_1765264189318.jpg`
- ✅ 匹配成功

### 方案2：在COS中移动文件（不推荐）

在COS控制台中创建 `avatars/` 目录，并将文件移动到该目录下。但这样需要手动操作，且可能影响其他文件。

## 修复步骤

### 1. 执行SQL修复脚本

在TiDB Cloud控制台的SQL编辑器中执行 `fix_avatar_url_mismatch.sql` 脚本：

1. 先执行预览查询，确认需要修复的记录
2. 确认无误后执行UPDATE语句
3. 执行验证查询，确认修复成功

### 2. 验证修复

修复后，访问调试接口验证：

```bash
GET http://localhost:8082/api/auth/profile/debug-avatar
Headers: X-User-Id: 540003
```

**预期结果：**
```json
{
  "success": true,
  "data": {
    "databaseAvatarUrl": "/api/files/avatar_540003_1765264189318.jpg",
    "extractedFilename": "avatar_540003_1765264189318.jpg",
    "fileExistsInCOS": true,
    "canGenerateTempUrl": true
  }
}
```

### 3. 测试前端显示

修复后，刷新个人中心页面，头像应该能正常显示。

## 后续预防

### 确保上传代码一致性

当前上传代码（`UserController.java` 第673行）使用：
```java
String fileName = "avatars/avatar_" + userId + "_" + System.currentTimeMillis() + extension;
```

如果COS中文件应该在根目录，需要修改上传代码：

```java
// 修改为不包含avatars/目录
String fileName = "avatar_" + userId + "_" + System.currentTimeMillis() + extension;
```

**或者**，确保COS中文件上传到 `avatars/` 目录下，保持代码不变。

## 快速修复命令

如果只想修复用户ID 540003：

```sql
UPDATE users
SET avatar_url = '/api/files/avatar_540003_1765264189318.jpg',
    updated_at = NOW()
WHERE id = 540003;
```

