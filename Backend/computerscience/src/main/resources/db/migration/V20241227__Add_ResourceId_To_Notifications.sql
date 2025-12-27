-- 为通知表添加resource_id字段
-- 用于支持评论相关通知跳转到对应资源
-- 创建日期: 2024-12-27

ALTER TABLE notifications 
ADD COLUMN resource_id BIGINT COMMENT '资源ID（用于评论相关通知的跳转）' AFTER related_type;

-- 添加索引以提升查询性能
CREATE INDEX idx_resource_id ON notifications(resource_id);


