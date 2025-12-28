/*
 计算机专业考研辅助平台 - 数据库初始化脚本
 数据库类型：MySQL / TiDB Cloud
 生成日期：2025-12-26
*/

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS computerscience_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE computerscience_db;

-- 2. 清理旧表（可选，按需执行）
-- SET FOREIGN_KEY_CHECKS = 0;
-- DROP TABLE IF EXISTS users, questions, question_options, exam_papers, exam_paper_questions, 
--            exam_sessions, study_records, feedback, carousel, operation_logs, login_logs, 
--            images, qa_questions, qa_question_tags, qa_answers, learning_resources, 
--            resource_tags, resource_comments, resource_comment_likes, resource_comment_replies, 
--            forbidden_keywords, mistake_reviews, permissions, role_permissions;
-- SET FOREIGN_KEY_CHECKS = 1;

-- 3. 创建核心数据表

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50),
    phone_number VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    avatar_url VARCHAR(500),
    last_login_time DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 题目表
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    question_type VARCHAR(20) NOT NULL,
    difficulty_level VARCHAR(20),
    knowledge_point VARCHAR(200),
    correct_answer TEXT,
    explanation TEXT,
    score INT DEFAULT 0,
    keywords TEXT,
    keyword_explanation TEXT,
    usage_count INT DEFAULT 0,
    correct_count INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 题目选项表（关联 questions）
CREATE TABLE IF NOT EXISTS question_options (
    question_id BIGINT NOT NULL,
    option_key VARCHAR(10) NOT NULL,
    option_value TEXT,
    PRIMARY KEY (question_id, option_key),
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 试卷表
CREATE TABLE IF NOT EXISTS exam_papers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    subject VARCHAR(100),
    description TEXT,
    total_score INT,
    duration INT,
    difficulty INT,
    pass_score INT,
    status VARCHAR(20) DEFAULT 'DRAFT',
    is_public BOOLEAN DEFAULT TRUE,
    created_by BIGINT,
    published_by BIGINT,
    published_at DATETIME,
    scheduled_publish_time DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (published_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS exam_paper_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    paper_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    question_order INT,
    score INT,
    exam_paper_id BIGINT, -- 兼容性字段
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (paper_id) REFERENCES exam_papers(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 考试场次表
CREATE TABLE IF NOT EXISTS exam_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    paper_id BIGINT,
    start_time DATETIME NOT NULL,
    end_time DATETIME,
    total_score INT,
    status VARCHAR(20),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (paper_id) REFERENCES exam_papers(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学习/答题记录表
CREATE TABLE IF NOT EXISTS study_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    exam_session_id BIGINT,
    user_answer VARCHAR(1000),
    is_correct BOOLEAN,
    score INT,
    answered_at DATETIME,
    time_spent INT,
    notes TEXT,
    keywords_hit TEXT,
    self_score INT,
    self_check_completed BOOLEAN DEFAULT FALSE,
    instructor_suggested_score INT,
    instructor_comment TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    INDEX idx_study_records_user (user_id),
    INDEX idx_study_records_session (exam_session_id),
    INDEX idx_study_records_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学习资源表
CREATE TABLE IF NOT EXISTS learning_resources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    subject VARCHAR(50) NOT NULL,
    chapter VARCHAR(100),
    type VARCHAR(20) NOT NULL,
    resource_mode VARCHAR(20),
    difficulty VARCHAR(10),
    content LONGTEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
    url VARCHAR(500),
    file_name VARCHAR(255),
    file_size BIGINT,
    duration BIGINT,
    download_count INT DEFAULT 0,
    view_count INT DEFAULT 0,
    created_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 资源标签表
CREATE TABLE IF NOT EXISTS resource_tags (
    resource_id BIGINT NOT NULL,
    tag VARCHAR(100),
    FOREIGN KEY (resource_id) REFERENCES learning_resources(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 资源评论表
CREATE TABLE IF NOT EXISTS resource_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    resource_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    like_count INT DEFAULT 0,
    is_pinned BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (resource_id) REFERENCES learning_resources(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 资源评论回复表
CREATE TABLE IF NOT EXISTS resource_comment_replies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    comment_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    like_count INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (comment_id) REFERENCES resource_comments(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 资源评论点赞记录表
CREATE TABLE IF NOT EXISTS resource_comment_likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    comment_id BIGINT,
    reply_id BIGINT,
    user_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_comment_user (comment_id, user_id),
    UNIQUE KEY uk_reply_user (reply_id, user_id),
    FOREIGN KEY (comment_id) REFERENCES resource_comments(id) ON DELETE CASCADE,
    FOREIGN KEY (reply_id) REFERENCES resource_comment_replies(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 问答系统-问题表
CREATE TABLE IF NOT EXISTS qa_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    user_id BIGINT NOT NULL,
    view_count INT DEFAULT 0,
    answer_count INT DEFAULT 0,
    is_solved BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 问答系统-问题标签表
CREATE TABLE IF NOT EXISTS qa_question_tags (
    question_id BIGINT NOT NULL,
    tag VARCHAR(100),
    FOREIGN KEY (question_id) REFERENCES qa_questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 问答系统-回答表
CREATE TABLE IF NOT EXISTS qa_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    question_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    is_accepted BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES qa_questions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 错题复习表（艾宾浩斯）
CREATE TABLE IF NOT EXISTS mistake_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    review_count INT DEFAULT 0,
    next_review_time DATETIME,
    mastery_level INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 反馈表
CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    feedback_type VARCHAR(50),
    feedback_title VARCHAR(200),
    feedback_content TEXT,
    contact_info VARCHAR(100),
    status VARCHAR(20) DEFAULT 'pending',
    processed_by VARCHAR(50),
    processed_at DATETIME,
    processing_result TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 轮播图表
CREATE TABLE IF NOT EXISTS carousel (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    url VARCHAR(500) NOT NULL,
    title VARCHAR(200),
    description TEXT,
    link_url VARCHAR(500),
    order_index INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 图片表（存储Base64）
CREATE TABLE IF NOT EXISTS images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    base64_data LONGTEXT NOT NULL,
    file_size BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 禁用关键词表
CREATE TABLE IF NOT EXISTS forbidden_keywords (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    keyword VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    operation_type VARCHAR(50) NOT NULL,
    module VARCHAR(50),
    operation_desc VARCHAR(200),
    request_method VARCHAR(10),
    request_url VARCHAR(500),
    request_params TEXT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    status VARCHAR(20),
    error_message TEXT,
    execution_time BIGINT,
    operation_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 登录日志表
CREATE TABLE IF NOT EXISTS login_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    email VARCHAR(100),
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    login_status VARCHAR(20),
    failure_reason VARCHAR(200),
    login_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 权限表（非JPA管理，建议保留）
CREATE TABLE IF NOT EXISTS permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    resource VARCHAR(200) NOT NULL,
    action VARCHAR(50) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色权限关联表（非JPA管理，建议保留）
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 基础数据初始化

-- 初始化用户（密码均为 123456 的 BCrypt 哈希值：$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xdM0DM3a9.T1r6.G）
INSERT INTO users (username, email, password, role, status, name) VALUES 
('admin', 'admin@example.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xdM0DM3a9.T1r6.G', 'ADMIN', 'ACTIVE', '超级管理员'),
('teacher', 'teacher@example.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xdM0DM3a9.T1r6.G', 'TEACHER', 'ACTIVE', '专业指导教师'),
('student', 'student@example.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xdM0DM3a9.T1r6.G', 'STUDENT', 'ACTIVE', '考研学生');

-- 初始化题目数据
INSERT INTO questions (id, content, question_type, correct_answer, explanation, difficulty_level, score, is_active) 
VALUES 
(1, '在Java中，int数据类型占多少个字节？', 'SINGLE_CHOICE', 'B', 'Java中int类型固定占用4个字节（32位）。', 'EASY', 2, true),
(2, '下列哪个类不是Collection接口的子接口或实现类？', 'SINGLE_CHOICE', 'C', 'Map接口是双列集合，与Collection接口（单列集合）是平级关系。', 'MEDIUM', 2, true),
(3, '面向对象编程的三大特征是？', 'MULTIPLE_CHOICE', 'A,B,D', '面向对象三大特征：封装、继承、多态。', 'MEDIUM', 4, true),
(4, 'Java中的String类是不可变的。', 'TRUE_FALSE', 'T', 'String类被final修饰，且内部字符数组也是final的。', 'EASY', 2, true);

-- 初始化题目选项
INSERT INTO question_options (question_id, option_key, option_value) VALUES 
(1, 'A', '2个字节'), (1, 'B', '4个字节'), (1, 'C', '8个字节'), (1, 'D', '16个字节'),
(2, 'A', 'List'), (2, 'B', 'Set'), (2, 'C', 'Map'), (2, 'D', 'ArrayList'),
(3, 'A', '封装'), (3, 'B', '继承'), (3, 'C', '重载'), (3, 'D', '多态'),
(4, 'T', '正确'), (4, 'F', '错误');

-- 初始化禁用关键词
INSERT INTO forbidden_keywords (keyword, description) VALUES 
('脏话', '违反社区文明规范'),
('广告', '禁止发布商业广告内容');

-- 初始化轮播图
INSERT INTO carousel (url, title, order_index, is_active) VALUES 
('https://images.unsplash.com/photo-1434030216411-0b793f4b4173', '欢迎使用考研辅助平台', 1, true),
('https://images.unsplash.com/photo-1517842645767-c639042777db', '开启你的冲刺之旅', 2, true);
