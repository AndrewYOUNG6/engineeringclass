# 头像访问测试步骤

## 数据库检查结果
✅ **URL格式正确**
- 用户ID: 540003
- avatar_url: `/api/files/avatars/avatar_540003_1765264189318.jpg`
- 格式符合预期

## 问题分析

数据库中的URL格式是正确的，问题可能在于：

1. **路径处理逻辑**
   - 请求：`/api/files/avatars/avatar_540003_1765264189318.jpg`
   - Spring MVC匹配后，`filename`参数应该是：`avatars/avatar_540003_1765264189318.jpg`
   - 这个文件名应该直接用于COS访问

2. **COS文件路径**
   - COS中应该存在：`avatars/avatar_540003_1765264189318.jpg`
   - 需要确认COS中的实际路径

3. **临时URL生成**
   - 可能COS配置有问题
   - 或者文件名格式不匹配

## 测试步骤

### 1. 重启后端服务
```powershell
cd D:\Project\yan-tu-project\software\Backend\computerscience
.\restart-backend.ps1
```

### 2. 访问调试接口
```bash
GET http://localhost:8082/api/auth/profile/debug-avatar
Headers: X-User-Id: 540003
```

**预期返回：**
```json
{
  "success": true,
  "data": {
    "userId": 540003,
    "databaseAvatarUrl": "/api/files/avatars/avatar_540003_1765264189318.jpg",
    "extractedFilename": "avatars/avatar_540003_1765264189318.jpg",
    "fileExistsInCOS": true,
    "canGenerateTempUrl": true,
    "tempUrlPreview": "https://..."
  }
}
```

### 3. 查看后端日志
访问头像时，查看日志输出：

```
文件访问请求: filename=avatars/avatar_540003_1765264189318.jpg
使用云存储模式，原始文件名: avatars/avatar_540003_1765264189318.jpg
最终用于COS访问的文件名: avatars/avatar_540003_1765264189318.jpg
COS文件存在性检查: filename=avatars/avatar_540003_1765264189318.jpg, exists=true
开始生成临时URL，文件名: avatars/avatar_540003_1765264189318.jpg
已生成临时URL（前100字符）: https://...
COS响应码: 200, filename=avatars/avatar_540003_1765264189318.jpg
```

### 4. 检查COS中的实际文件
登录腾讯云COS控制台：
- 确认文件路径：`avatars/avatar_540003_1765264189318.jpg`
- 确认文件确实存在
- 检查文件权限（应该是"私有读写"）

## 可能的问题和解决方案

### 问题1：COS中文件不存在
**症状：** `fileExistsInCOS: false`

**解决：**
1. 检查COS控制台，确认文件路径
2. 如果文件不存在，重新上传头像

### 问题2：临时URL生成失败
**症状：** `canGenerateTempUrl: false`

**可能原因：**
- COS配置错误（SecretId、SecretKey、Bucket名称）
- 文件名格式问题
- COS服务异常

**解决：**
1. 检查 `application-tidb-prod.yml` 中的COS配置
2. 确认COS凭证有效
3. 检查网络连接

### 问题3：文件名不匹配
**症状：** COS中的文件名和数据库中的不一致

**解决：**
1. 在COS控制台查看实际文件名
2. 如果文件名不同，更新数据库：
```sql
UPDATE users
SET avatar_url = '/api/files/avatars/实际文件名.jpg',
    updated_at = NOW()
WHERE id = 540003;
```

## 下一步

1. 重启后端服务
2. 访问调试接口，查看返回数据
3. 查看后端日志，确认路径处理是否正确
4. 根据日志和调试接口返回的数据，定位具体问题

