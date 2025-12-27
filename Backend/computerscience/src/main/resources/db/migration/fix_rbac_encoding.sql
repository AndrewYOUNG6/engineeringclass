-- 修复RBAC表的字符编码问题
-- 删除旧数据并重新插入（使用正确的字符编码）

-- 注意：由于TiDB的限制，不能直接修改有索引列的排序规则
-- 所以直接删除旧数据并重新插入即可

-- 删除旧数据（如果存在乱码）
DELETE FROM role_permissions;
DELETE FROM permissions;
DELETE FROM roles WHERE code IN ('STUDENT', 'TEACHER', 'ADMIN');

-- 重新插入权限数据（使用正确的字符编码）
INSERT INTO permissions (name, code, description, created_at, updated_at) VALUES
('用户管理', 'USER_MANAGEMENT', '管理系统用户，分配角色权限', NOW(), NOW()),
('日志监控', 'LOG_MONITORING', '查看用户登录日志和操作日志，监控系统使用情况', NOW(), NOW()),
('意见反馈管理', 'FEEDBACK_MANAGEMENT', '管理用户提交的意见反馈', NOW(), NOW()),
('学习资源管理', 'RESOURCE_MANAGEMENT', '管理学习资源，包括上传、编辑、删除等', NOW(), NOW()),
('问题管理', 'QUESTION_MANAGEMENT', '管理考试题目，包括创建、编辑、删除等', NOW(), NOW()),
('考试管理', 'EXAM_MANAGEMENT', '管理考试试卷和考试安排', NOW(), NOW()),
('轮播图管理', 'CAROUSEL_MANAGEMENT', '管理系统首页轮播图', NOW(), NOW()),
('公告管理', 'ANNOUNCEMENT_MANAGEMENT', '管理系统公告，发布和删除系统通知', NOW(), NOW());

-- 重新插入角色数据
INSERT INTO roles (name, code, description, is_default, created_at, updated_at) VALUES
('学生', 'STUDENT', '学生角色，可以学习、答题、查看资源', TRUE, NOW(), NOW()),
('教师', 'TEACHER', '教师角色，可以管理题目和考试', TRUE, NOW(), NOW()),
('管理员', 'ADMIN', '管理员角色，拥有所有权限', TRUE, NOW(), NOW());

-- 为管理员角色分配所有权限
INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT r.id, p.id, NOW()
FROM roles r, permissions p
WHERE r.code = 'ADMIN';

-- 为教师角色分配问题管理和考试管理权限
INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT r.id, p.id, NOW()
FROM roles r, permissions p
WHERE r.code = 'TEACHER' AND p.code IN ('QUESTION_MANAGEMENT', 'EXAM_MANAGEMENT');

