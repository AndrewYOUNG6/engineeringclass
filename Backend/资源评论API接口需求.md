# 资源评论API接口需求文档

## 📋 概述

根据前端 `ResourceCommentList.vue` 组件的需求，后端需要实现以下资源评论相关的API接口。

## 🔍 当前状态

**❌ 后端目前没有资源评论相关的API接口**

- `ResourceController.java` 中只有资源的基本CRUD操作
- 没有评论相关的实体类（ResourceComment）
- 没有评论相关的服务类（ResourceCommentService）
- 没有评论相关的Repository

## 📝 需要实现的API接口

### 1. 获取资源评论列表
```
GET /api/resources/{resourceId}/comments
```
**功能**: 获取指定资源的所有评论（包括回复）
**请求参数**: 
- `resourceId` (路径参数): 资源ID
- `page` (可选): 页码，默认0
- `size` (可选): 每页大小，默认20

**响应格式**:
```json
{
  "success": true,
  "message": "获取评论列表成功",
  "data": [
    {
      "id": 1,
      "content": "评论内容",
      "userId": 1,
      "user": {
        "id": 1,
        "name": "用户名",
        "avatar": "头像URL"
      },
      "likeCount": 5,
      "isLiked": false,
      "isPinned": false,
      "createdAt": "2025-01-01T10:00:00",
      "replies": [
        {
          "id": 2,
          "content": "回复内容",
          "userId": 2,
          "user": {...},
          "likeCount": 2,
          "isLiked": false,
          "createdAt": "2025-01-01T11:00:00"
        }
      ]
    }
  ],
  "totalElements": 10,
  "totalPages": 1
}
```

### 2. 发布评论
```
POST /api/resources/{resourceId}/comments
```
**功能**: 在指定资源下发布评论
**请求头**: 
- `X-User-Id`: 用户ID（必需）

**请求体**:
```json
{
  "content": "评论内容",
  "userId": 1
}
```

**响应格式**:
```json
{
  "success": true,
  "message": "发布评论成功",
  "data": {
    "id": 1,
    "content": "评论内容",
    "userId": 1,
    "likeCount": 0,
    "isLiked": false,
    "createdAt": "2025-01-01T10:00:00"
  }
}
```

### 3. 点赞/取消点赞评论
```
POST /api/resources/comments/{commentId}/like
```
**功能**: 点赞或取消点赞评论
**请求头**: 
- `X-User-Id`: 用户ID（必需）

**请求体**:
```json
{
  "userId": 1
}
```

**响应格式**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "isLiked": true,
    "likeCount": 6
  }
}
```

### 4. 回复评论
```
POST /api/resources/comments/{commentId}/replies
```
**功能**: 回复指定评论
**请求头**: 
- `X-User-Id`: 用户ID（必需）

**请求体**:
```json
{
  "content": "回复内容",
  "userId": 1
}
```

**响应格式**:
```json
{
  "success": true,
  "message": "回复成功",
  "data": {
    "id": 2,
    "content": "回复内容",
    "userId": 1,
    "commentId": 1,
    "likeCount": 0,
    "createdAt": "2025-01-01T11:00:00"
  }
}
```

### 5. 点赞/取消点赞回复
```
POST /api/resources/replies/{replyId}/like
```
**功能**: 点赞或取消点赞回复
**请求头**: 
- `X-User-Id`: 用户ID（必需）

**请求体**:
```json
{
  "userId": 1
}
```

**响应格式**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "isLiked": true,
    "likeCount": 3
  }
}
```

### 6. 删除评论
```
DELETE /api/resources/comments/{commentId}
```
**功能**: 删除评论（只能删除自己的评论，或资源发布者可以删除任意评论）
**请求头**: 
- `X-User-Id`: 用户ID（必需）
- `X-User-Role`: 用户角色（可选）

**响应格式**:
```json
{
  "success": true,
  "message": "删除评论成功"
}
```

### 7. 删除回复
```
DELETE /api/resources/replies/{replyId}
```
**功能**: 删除回复（只能删除自己的回复）
**请求头**: 
- `X-User-Id`: 用户ID（必需）

**响应格式**:
```json
{
  "success": true,
  "message": "删除回复成功"
}
```

### 8. 置顶评论
```
POST /api/resources/comments/{commentId}/pin
```
**功能**: 置顶评论（仅资源发布者可以操作）
**请求头**: 
- `X-User-Id`: 用户ID（必需）

**响应格式**:
```json
{
  "success": true,
  "message": "置顶成功",
  "data": {
    "id": 1,
    "isPinned": true
  }
}
```

### 9. 取消置顶评论
```
POST /api/resources/comments/{commentId}/unpin
```
**功能**: 取消置顶评论（仅资源发布者可以操作）
**请求头**: 
- `X-User-Id`: 用户ID（必需）

**响应格式**:
```json
{
  "success": true,
  "message": "取消置顶成功",
  "data": {
    "id": 1,
    "isPinned": false
  }
}
```

## 🗄️ 数据库设计建议

### 评论表 (resource_comments)
```sql
CREATE TABLE resource_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    resource_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    like_count INT DEFAULT 0,
    is_pinned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (resource_id) REFERENCES learning_resources(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_resource_id (resource_id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
);
```

### 回复表 (resource_comment_replies)
```sql
CREATE TABLE resource_comment_replies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    comment_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    like_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (comment_id) REFERENCES resource_comments(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_comment_id (comment_id),
    INDEX idx_user_id (user_id)
);
```

### 点赞记录表 (resource_comment_likes)
```sql
CREATE TABLE resource_comment_likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    comment_id BIGINT,
    reply_id BIGINT,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_comment_user (comment_id, user_id),
    UNIQUE KEY uk_reply_user (reply_id, user_id),
    FOREIGN KEY (comment_id) REFERENCES resource_comments(id) ON DELETE CASCADE,
    FOREIGN KEY (reply_id) REFERENCES resource_comment_replies(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CHECK ((comment_id IS NOT NULL AND reply_id IS NULL) OR (comment_id IS NULL AND reply_id IS NOT NULL))
);
```

## 📦 需要创建的Java类

### 1. 实体类
- `ResourceComment.java` - 评论实体
- `ResourceCommentReply.java` - 回复实体
- `ResourceCommentLike.java` - 点赞记录实体

### 2. Repository接口
- `ResourceCommentRepository.java`
- `ResourceCommentReplyRepository.java`
- `ResourceCommentLikeRepository.java`

### 3. Service接口和实现
- `ResourceCommentService.java` (接口)
- `ResourceCommentServiceImpl.java` (实现)

### 4. Controller
- `ResourceCommentController.java` 或在 `ResourceController.java` 中添加评论相关方法

## ⚠️ 注意事项

1. **权限控制**:
   - 所有用户都可以查看评论
   - 登录用户才能发布评论和点赞
   - 只能删除自己的评论/回复
   - 资源发布者可以删除任意评论和置顶评论

2. **XSS防护**:
   - 评论内容需要进行XSS过滤
   - 可以使用现有的 `XssSanitizer` 工具类

3. **性能优化**:
   - 评论列表可以使用分页
   - 可以考虑使用Redis缓存热门评论
   - 点赞操作需要防止重复点赞

4. **数据一致性**:
   - 删除资源时，需要级联删除相关评论
   - 删除评论时，需要级联删除相关回复和点赞记录

## 🔄 前端兼容性

前端 `ResourceCommentList.vue` 组件已经实现了所有功能，如果后端接口不存在，会：
- 在控制台输出错误日志
- 部分功能（如点赞）会使用前端模拟（仅UI效果，不持久化）

建议尽快实现后端接口，以确保功能的完整性和数据持久化。

