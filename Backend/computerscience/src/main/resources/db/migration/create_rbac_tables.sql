-- 创建权限表（如果不存在）
CREATE TABLE IF NOT EXISTS permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE COMMENT '权限名称',
    code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限代码',
    description VARCHAR(500) COMMENT '权限描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 创建角色表（如果不存在，兼容现有表结构）
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE COMMENT '角色名称',
    code VARCHAR(100) NOT NULL UNIQUE COMMENT '角色代码',
    description VARCHAR(500) COMMENT '角色描述',
    is_default BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否为默认角色',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_code (code),
    INDEX idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 创建角色权限关联表（如果不存在）
CREATE TABLE IF NOT EXISTS role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE,
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    INDEX idx_role_id (role_id),
    INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 插入8个权限（如果不存在）
INSERT IGNORE INTO permissions (name, code, description, created_at, updated_at) VALUES
('用户管理', 'USER_MANAGEMENT', '管理系统用户，分配角色权限', NOW(), NOW()),
('日志监控', 'LOG_MONITORING', '查看用户登录日志和操作日志，监控系统使用情况', NOW(), NOW()),
('意见反馈管理', 'FEEDBACK_MANAGEMENT', '管理用户提交的意见反馈', NOW(), NOW()),
('学习资源管理', 'RESOURCE_MANAGEMENT', '管理学习资源，包括上传、编辑、删除等', NOW(), NOW()),
('问题管理', 'QUESTION_MANAGEMENT', '管理考试题目，包括创建、编辑、删除等', NOW(), NOW()),
('考试管理', 'EXAM_MANAGEMENT', '管理考试试卷和考试安排', NOW(), NOW()),
('轮播图管理', 'CAROUSEL_MANAGEMENT', '管理系统首页轮播图', NOW(), NOW()),
('公告管理', 'ANNOUNCEMENT_MANAGEMENT', '管理系统公告，发布和删除系统通知', NOW(), NOW());

-- 插入默认角色（如果不存在，使用INSERT IGNORE避免错误）
INSERT IGNORE INTO roles (name, code, description, is_default, created_at, updated_at) VALUES
('学生', 'STUDENT', '学生角色，可以学习、答题、查看资源', TRUE, NOW(), NOW()),
('教师', 'TEACHER', '教师角色，可以管理题目和考试', TRUE, NOW(), NOW()),
('管理员', 'ADMIN', '管理员角色，拥有所有权限', TRUE, NOW(), NOW());

-- 为管理员角色分配所有权限（如果不存在）
INSERT IGNORE INTO role_permissions (role_id, permission_id, created_at)
SELECT r.id, p.id, NOW()
FROM roles r, permissions p
WHERE r.code = 'ADMIN';

-- 为教师角色分配问题管理和考试管理权限（如果不存在）
INSERT IGNORE INTO role_permissions (role_id, permission_id, created_at)
SELECT r.id, p.id, NOW()
FROM roles r, permissions p
WHERE r.code = 'TEACHER' AND p.code IN ('QUESTION_MANAGEMENT', 'EXAM_MANAGEMENT');
