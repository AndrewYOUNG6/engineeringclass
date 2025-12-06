-- 创建禁用关键词表
CREATE TABLE IF NOT EXISTS forbidden_keywords (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    keyword VARCHAR(100) NOT NULL UNIQUE COMMENT '关键词内容',
    description VARCHAR(500) COMMENT '关键词描述（为什么被禁用）',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_keyword (keyword),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='禁用关键词表';

-- 插入关键词（可根据需要修改或删除）
INSERT INTO forbidden_keywords (keyword, description, is_active) VALUES
-- 违法违禁内容
('违法', '禁止发布违法内容', TRUE),
('违禁', '禁止发布违禁内容', TRUE),
('犯罪', '禁止发布犯罪相关内容', TRUE),
('毒品', '禁止发布毒品相关内容', TRUE),
('赌博', '禁止发布赌博相关内容', TRUE),
('色情', '禁止发布色情内容', TRUE),
('暴力', '禁止发布暴力内容', TRUE),
('恐怖', '禁止发布恐怖主义相关内容', TRUE),
('诈骗', '禁止发布诈骗相关内容', TRUE),
('传销', '禁止发布传销相关内容', TRUE),
('非法', '禁止发布非法内容', TRUE),
('违禁品', '禁止发布违禁品相关内容', TRUE),
-- 反党反政府内容
('反党', '禁止发布反党内容', TRUE),
('反政府', '禁止发布反政府内容', TRUE),
('颠覆', '禁止发布颠覆国家政权相关内容', TRUE),
('分裂', '禁止发布分裂国家相关内容', TRUE),
('反动', '禁止发布反动内容', TRUE),
('政治敏感', '禁止发布政治敏感内容', TRUE),
-- 其他不良内容
('广告', '禁止发布广告内容', TRUE),
('垃圾', '禁止发布垃圾信息', TRUE),
('恶意', '禁止发布恶意内容', TRUE),
('诽谤', '禁止发布诽谤内容', TRUE),
('造谣', '禁止发布造谣内容', TRUE),
('虚假', '禁止发布虚假信息', TRUE),
('欺诈', '禁止发布欺诈内容', TRUE),
('骚扰', '禁止发布骚扰内容', TRUE),
('歧视', '禁止发布歧视性内容', TRUE),
('仇恨', '禁止发布仇恨言论', TRUE)
ON DUPLICATE KEY UPDATE keyword = keyword;

