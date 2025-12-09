-- 学生自主核对答案功能 - 关键词标注系统
-- 适用于TiDB Cloud

-- 修改学习记录表，添加自主核对相关字段
ALTER TABLE study_records 
ADD COLUMN IF NOT EXISTS keywords_hit TEXT COMMENT '命中关键词JSON格式：[{"keyword":"原子性","hit":true}]',
ADD COLUMN IF NOT EXISTS self_score INT COMMENT '学生自评分数',
ADD COLUMN IF NOT EXISTS self_check_completed BOOLEAN DEFAULT FALSE COMMENT '是否完成自主核对',
ADD COLUMN IF NOT EXISTS instructor_suggested_score INT COMMENT '指导者建议分数',
ADD COLUMN IF NOT EXISTS instructor_comment TEXT COMMENT '指导者评语',
ADD COLUMN IF NOT EXISTS standard_answer_keywords TEXT COMMENT '标准答案关键词JSON格式';

-- 修改题目表，添加关键词字段
ALTER TABLE questions 
ADD COLUMN IF NOT EXISTS keywords TEXT COMMENT '标准答案关键词，逗号分隔',
ADD COLUMN IF NOT EXISTS keyword_explanation TEXT COMMENT '关键词解释说明';

-- 创建索引优化查询
CREATE INDEX IF NOT EXISTS idx_self_check_completed ON study_records(self_check_completed);
CREATE INDEX IF NOT EXISTS idx_keywords_hit ON study_records(keywords_hit);