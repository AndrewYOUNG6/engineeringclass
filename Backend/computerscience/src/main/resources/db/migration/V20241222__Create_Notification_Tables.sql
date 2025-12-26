-- 消息中心功能 - 通知系统
-- 适用于TiDB Cloud
-- 创建日期: 2024-12-22

-- 1. 通知表
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '接收通知的用户ID',
    type VARCHAR(50) NOT NULL COMMENT '通知类型：SYSTEM, LEARNING_REMINDER, QA_REPLY, COMMENT_REPLY, COMMENT_LIKE, COMMENT_DELETE',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    related_id BIGINT COMMENT '关联ID（问题ID、资源ID、评论ID等）',
    related_type VARCHAR(50) COMMENT '关联类型：QUESTION, RESOURCE, COMMENT, REPLY',
    is_read BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_is_read (is_read),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) COMMENT='通知表';

-- 2. 用户通知设置表
CREATE TABLE IF NOT EXISTS user_notification_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    system_notification_enabled BOOLEAN DEFAULT TRUE COMMENT '系统通知开关',
    learning_reminder_enabled BOOLEAN DEFAULT TRUE COMMENT '学习提醒开关',
    qa_reply_enabled BOOLEAN DEFAULT TRUE COMMENT '问答回复开关',
    comment_reply_enabled BOOLEAN DEFAULT TRUE COMMENT '评论回复开关',
    comment_like_enabled BOOLEAN DEFAULT TRUE COMMENT '评论点赞开关',
    comment_delete_enabled BOOLEAN DEFAULT TRUE COMMENT '评论删除通知开关',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) COMMENT='用户通知设置表';

-- 3. 系统通知发布记录表
CREATE TABLE IF NOT EXISTS system_notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT NOT NULL COMMENT '发布管理员ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    target_type VARCHAR(50) NOT NULL COMMENT '目标类型：ALL, ALL_TEACHERS, ALL_STUDENTS, SPECIFIC_USER',
    target_user_ids TEXT COMMENT '目标用户ID列表（JSON格式，当target_type为SPECIFIC_USER时使用）',
    sent_count INT DEFAULT 0 COMMENT '已发送数量',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES users(id)
) COMMENT='系统通知发布记录表';

