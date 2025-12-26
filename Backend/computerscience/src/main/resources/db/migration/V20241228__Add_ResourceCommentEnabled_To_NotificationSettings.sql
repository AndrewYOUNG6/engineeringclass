-- 添加资源评论通知开关字段
-- 创建日期: 2024-12-28

ALTER TABLE user_notification_settings
ADD COLUMN resource_comment_enabled BOOLEAN DEFAULT TRUE COMMENT '资源评论通知开关';

-- 将已有记录的该字段设置为默认值 TRUE
UPDATE user_notification_settings
SET resource_comment_enabled = TRUE
WHERE resource_comment_enabled IS NULL;

-- 确保字段不能为 NULL
ALTER TABLE user_notification_settings
MODIFY COLUMN resource_comment_enabled BOOLEAN NOT NULL DEFAULT TRUE;

