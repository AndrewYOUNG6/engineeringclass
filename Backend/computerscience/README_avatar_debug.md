# 头像URL排查和修复指南

## 问题描述
头像上传成功并保存到COS，但前端无法加载显示。

## 排查步骤

### 1. 检查数据库中的头像URL格式

使用 `check_avatar_urls.sql` 脚本查询数据库：

```bash
# 如果使用MySQL客户端
mysql -h your_host -u your_user -p your_database < check_avatar_urls.sql

# 或者使用TiDB Cloud控制台的SQL编辑器直接执行
```

**关键查询结果：**
- 查看用户ID 540003的头像URL
- 确认URL格式是否为：`/api/files/avatars/avatar_540003_1765264189318.jpg`
- 检查提取的文件名是否为：`avatars/avatar_540003_1765264189318.jpg`

### 2. 使用后端调试接口

重启后端服务后，访问调试接口：

```bash
curl -X GET "http://localhost:8082/api/auth/profile/debug-avatar" \
  -H "X-User-Id: 540003" \
  -H "Content-Type: application/json"
```

**返回数据说明：**
- `databaseAvatarUrl`: 数据库中存储的完整URL
- `extractedFilename`: 从URL中提取的文件名（用于访问COS）
- `fileExistsInCOS`: COS中文件是否存在
- `canGenerateTempUrl`: 是否能生成临时URL
- `tempUrlPreview`: 临时URL预览（前100字符）

### 3. 检查COS中的实际文件

登录腾讯云COS控制台，确认：
- 文件路径：`avatars/avatar_540003_1765264189318.jpg`
- 文件权限：应该是"私有读写"（Private）
- 文件确实存在

### 4. 检查后端日志

访问头像时，查看后端日志中的关键信息：

```
文件访问请求: filename=avatars/avatar_540003_1765264189318.jpg
使用云存储模式，原始文件名: avatars/avatar_540003_1765264189318.jpg
开始生成临时URL，文件名: avatars/avatar_540003_1765264189318.jpg
已生成临时URL（前100字符）: https://...
COS响应码: 200, filename=avatars/avatar_540003_1765264189318.jpg
```

## 常见问题及解决方案

### 问题1：数据库URL格式不正确

**症状：**
- 数据库中的URL不是 `/api/files/avatars/xxx.jpg` 格式
- 可能是 `avatars/xxx.jpg` 或完整URL

**解决：**
使用 `fix_avatar_urls.sql` 脚本修复：

```sql
-- 先预览需要修复的记录
SELECT id, username, avatar_url, 
       CONCAT('/api/files/', avatar_url) as fixed_url
FROM users
WHERE avatar_url LIKE 'avatars/%';

-- 确认无误后执行修复
UPDATE users
SET avatar_url = CONCAT('/api/files/', avatar_url),
    updated_at = NOW()
WHERE avatar_url LIKE 'avatars/%'
  AND avatar_url NOT LIKE '/api/files/%';
```

### 问题2：COS文件名和数据库不一致

**症状：**
- 数据库中的文件名和COS中的实际文件名不匹配

**解决：**
1. 检查COS中的实际文件名
2. 更新数据库中的URL为正确的文件名

```sql
-- 更新特定用户的头像URL
UPDATE users
SET avatar_url = '/api/files/avatars/avatar_540003_1765264189318.jpg',
    updated_at = NOW()
WHERE id = 540003;
```

### 问题3：临时URL生成失败

**症状：**
- 调试接口显示 `canGenerateTempUrl: false`
- 后端日志显示生成URL失败

**可能原因：**
- COS配置错误（SecretId、SecretKey、Bucket名称等）
- 文件名格式问题
- COS服务异常

**解决：**
1. 检查 `application-tidb-prod.yml` 中的COS配置
2. 确认COS凭证有效
3. 检查网络连接

### 问题4：文件权限问题

**症状：**
- 文件存在但无法访问
- 临时URL生成成功但访问返回403

**解决：**
文件权限应该是"私有读写"（Private），这是正确的。问题可能在于：
- 临时URL签名过期（默认1小时）
- COS配置的访问策略限制

## 修复后的验证

1. **数据库验证：**
```sql
SELECT id, username, avatar_url 
FROM users 
WHERE id = 540003;
```

2. **后端验证：**
访问调试接口，确认所有检查项都通过

3. **前端验证：**
刷新个人中心页面，头像应该正常显示

## 注意事项

- 执行SQL更新前，请先备份数据库
- 修复URL格式后，需要清除浏览器缓存
- 如果问题持续，检查后端服务是否已重启并加载最新代码

