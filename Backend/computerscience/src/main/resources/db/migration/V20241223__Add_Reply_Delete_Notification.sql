-- 添加回复删除通知功能
-- 适用于TiDB Cloud
-- 创建日期: 2024-12-23

-- 1. 在user_notification_settings表中添加reply_delete_enabled字段
ALTER TABLE user_notification_settings 
ADD COLUMN reply_delete_enabled BOOLEAN DEFAULT TRUE COMMENT '回复删除通知开关';

-- 2. 更新notifications表的type字段注释，添加REPLY_DELETE类型
-- 注意：由于ALTER TABLE不支持直接修改COMMENT中的枚举值，这里仅作说明
-- 实际类型值由应用层控制，数据库层面只需要支持VARCHAR即可
-- 通知类型包括：SYSTEM, LEARNING_REMINDER, QA_REPLY, COMMENT_REPLY, COMMENT_LIKE, COMMENT_DELETE, REPLY_DELETE

