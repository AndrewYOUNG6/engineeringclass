-- 清理所有用户数据的SQL语句
-- 请在数据库中执行以下语句

-- 首先删除关联表中的数据（如果存在）
DELETE FROM study_records WHERE user_id IS NOT NULL;

-- 然后删除用户表中的所有数据
DELETE FROM users;

-- 验证清理结果
SELECT COUNT(*) as remaining_users FROM users;

-- 如果users表有自增ID，可以重置自增计数器（可选）
-- ALTER TABLE users AUTO_INCREMENT = 1;