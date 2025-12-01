-- ============================================
-- 学习资源相关表创建脚本
-- 适用于 TiDB/MySQL 数据库
-- ============================================

-- 1. 创建学习资源主表
CREATE TABLE IF NOT EXISTS learning_resources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '资源标题',
    description TEXT COMMENT '资源描述',
    subject VARCHAR(50) NOT NULL COMMENT '学科领域（数据结构、操作系统等）',
    chapter VARCHAR(100) COMMENT '章节名称（如：线性表、树与二叉树等）',
    type VARCHAR(20) NOT NULL COMMENT '资源类型（video, document, exercise, image, text, other）',
    resource_mode VARCHAR(20) COMMENT '资源模式：TEXT（纯文本）、FILE（文件）',
    difficulty VARCHAR(10) COMMENT '难度等级（初级、中级、高级）',
    content LONGTEXT COMMENT '纯文本资源的内容（富文本HTML）',
    status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED' COMMENT '发布状态：PUBLISHED（已发布）、DRAFT（草稿）',
    url VARCHAR(500) COMMENT '文件访问URL：/api/files/文件名',
    file_name VARCHAR(255) COMMENT '原始文件名',
    file_size BIGINT COMMENT '文件大小（字节）',
    duration BIGINT COMMENT '时长（分钟）',
    download_count INTEGER NOT NULL DEFAULT 0 COMMENT '下载次数',
    view_count INTEGER NOT NULL DEFAULT 0 COMMENT '浏览次数',
    created_by BIGINT COMMENT '创建者ID',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_subject (subject),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_chapter (chapter),
    INDEX idx_resource_mode (resource_mode),
    INDEX idx_created_by (created_by),
    INDEX idx_created_at (created_at),
    INDEX idx_subject_chapter (subject, chapter),
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习资源表';

-- 2. 创建资源标签关联表
CREATE TABLE IF NOT EXISTS resource_tags (
    resource_id BIGINT NOT NULL COMMENT '资源ID',
    tag VARCHAR(100) NOT NULL COMMENT '标签名称',
    PRIMARY KEY (resource_id, tag),
    INDEX idx_tag (tag),
    FOREIGN KEY (resource_id) REFERENCES learning_resources(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源标签关联表';

-- ============================================
-- 验证表是否创建成功
-- ============================================
-- 执行以下 SQL 验证：
-- SHOW TABLES LIKE 'learning_resources';
-- SHOW TABLES LIKE 'resource_tags';
-- DESCRIBE learning_resources;
-- DESCRIBE resource_tags;

