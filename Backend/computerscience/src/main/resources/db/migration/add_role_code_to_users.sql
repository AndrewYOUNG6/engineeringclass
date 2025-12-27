-- 添加 role_code 字段到 users 表
-- 用于保存用户注册时选择的原始角色代码（支持自定义角色）

-- 检查并添加 role_code 字段（如果不存在）
-- 注意：TiDB可能不支持IF NOT EXISTS，如果字段已存在会报错，可以忽略
ALTER TABLE users 
ADD COLUMN role_code VARCHAR(100) NULL COMMENT '原始角色代码（用于自定义角色）' 
AFTER role;

-- 为现有用户设置默认的 role_code（根据 role 字段）
-- 将 role 字段的值（STUDENT, TEACHER, ADMIN）设置为 role_code
UPDATE users 
SET role_code = role 
WHERE role_code IS NULL;

