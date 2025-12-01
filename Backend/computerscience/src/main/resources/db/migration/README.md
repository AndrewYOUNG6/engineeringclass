# 数据库迁移脚本

## 学习资源表创建

### 执行步骤

1. **连接到 TiDB 数据库**
   - 使用你的数据库管理工具（如 DBeaver、DataGrip、MySQL Workbench 等）
   - 连接到：`gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000`
   - 数据库：`test`
   - 用户名：`3idqV6EkMzFU5KX.root`

2. **执行 SQL 脚本**
   - 打开 `create_learning_resources_tables.sql`
   - 复制所有 SQL 语句
   - 在数据库管理工具中执行

3. **验证表创建**
   ```sql
   -- 查看所有表
   SHOW TABLES;
   
   -- 查看 learning_resources 表结构
   DESCRIBE learning_resources;
   
   -- 查看 resource_tags 表结构
   DESCRIBE resource_tags;
   ```

### 表结构说明

#### learning_resources（学习资源主表）
- **id**: 主键，自增
- **title**: 资源标题（必填）
- **description**: 资源描述
- **subject**: 学科领域（必填）
- **chapter**: 章节名称
- **type**: 资源类型（必填）
- **resource_mode**: 资源模式（TEXT/FILE）
- **difficulty**: 难度等级
- **content**: 纯文本内容（LONGTEXT）
- **status**: 发布状态（默认 PUBLISHED）
- **url**: 文件访问URL
- **file_name**: 原始文件名
- **file_size**: 文件大小
- **duration**: 时长
- **download_count**: 下载次数
- **view_count**: 浏览次数
- **created_by**: 创建者ID（外键关联 users 表）
- **created_at**: 创建时间
- **updated_at**: 更新时间

#### resource_tags（资源标签关联表）
- **resource_id**: 资源ID（外键，级联删除）
- **tag**: 标签名称
- 联合主键：(resource_id, tag)

### 注意事项

1. 如果表已存在，`CREATE TABLE IF NOT EXISTS` 不会报错，但也不会更新表结构
2. 如果需要更新现有表结构，请使用 `ALTER TABLE` 语句
3. 确保 `users` 表已存在，因为 `learning_resources` 表有外键关联

### 如果表已存在但缺少新字段

如果表已存在但缺少新添加的字段（chapter、content、status、resource_mode），执行以下 SQL：

```sql
-- 添加新字段（如果不存在）
ALTER TABLE learning_resources 
ADD COLUMN IF NOT EXISTS chapter VARCHAR(100) AFTER subject,
ADD COLUMN IF NOT EXISTS resource_mode VARCHAR(20) AFTER type,
ADD COLUMN IF NOT EXISTS content LONGTEXT AFTER difficulty,
ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED' AFTER content;

-- 添加索引
ALTER TABLE learning_resources 
ADD INDEX IF NOT EXISTS idx_chapter (chapter),
ADD INDEX IF NOT EXISTS idx_status (status),
ADD INDEX IF NOT EXISTS idx_resource_mode (resource_mode),
ADD INDEX IF NOT EXISTS idx_subject_chapter (subject, chapter);
```

