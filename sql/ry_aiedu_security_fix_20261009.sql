-- ----------------------------------------------------------------------------
-- ruoyi-ai-edu 安全修复迁移脚本（2026-10-09 审查修复配套）
--
-- 覆盖两个问题：
--   1. ai_edu_consumption 缺少 (student_user_id, session_id) 唯一约束，
--      导致 /consumption/deduct 可对同一学生同一课时重复扣费；
--      同时订正历史上已产生的重复记录（退还被多扣的课时后删除多余行）。
--   2. ai_edu_schedule 的 status / repeat_type 存在 NULL 值。
--      AiScheduleServiceImpl.applyInsertDefaults 之前未设置这两个字段，
--      而 INSERT 显式绑定了 #{status}，NULL 绕过了 DDL 默认值，
--      导致新课表在课表视图（status='1'）中不显示，且被冲突检测忽略。
--
-- 幂等性：本脚本可重复执行。唯一索引通过 information_schema.STATISTICS
-- 判断是否已存在，已存在则跳过（MySQL 无 ADD INDEX IF EXISTS，故用 PREPARE 包裹）。
-- UPDATE 语句本身带 WHERE 谓词，重复执行无副作用。
--
-- 执行前请备份 ai_edu_consumption / ai_edu_schedule / ai_edu_class_member 三张表。
-- ----------------------------------------------------------------------------

-- ============================================================================
-- 1. ai_edu_consumption：退回重复扣减的课时
-- ============================================================================
-- 每条消耗记录都与一次 deductLessonAtomic（used_lessons+1, remain_lessons-1）配对，
-- 因此删除多余行时必须同步退回课时，否则删除后班级余额凭空减少。
DROP TEMPORARY TABLE IF EXISTS tmp_consumption_dup;
CREATE TEMPORARY TABLE tmp_consumption_dup
(
    student_user_id BIGINT NOT NULL,
    session_id      BIGINT NOT NULL,
    keep_id         BIGINT NOT NULL,
    PRIMARY KEY (student_user_id, session_id)
);

INSERT INTO tmp_consumption_dup (student_user_id, session_id, keep_id)
SELECT student_user_id, session_id, MIN(consumption_id) AS keep_id
FROM ai_edu_consumption
GROUP BY student_user_id, session_id
HAVING COUNT(*) > 1;

-- 1) 退回被多扣的课时：每条多余消耗记录退回 1 节
UPDATE ai_edu_class_member m
    JOIN ai_edu_consumption   c
ON c.student_user_id = m.student_user_id AND c.class_id = m.class_id
    JOIN tmp_consumption_dup  d
ON d.student_user_id = c.student_user_id AND d.session_id = c.session_id
SET m.remain_lessons = m.remain_lessons + 1,
    m.used_lessons   = GREATEST(m.used_lessons - 1, 0)
WHERE c.consumption_id > d.keep_id;

-- 2) 删除多余消耗记录（保留每组最早的一条）
DELETE c
FROM ai_edu_consumption c
    JOIN tmp_consumption_dup d
ON d.student_user_id = c.student_user_id AND d.session_id = c.session_id
WHERE c.consumption_id > d.keep_id;

DROP TEMPORARY TABLE IF EXISTS tmp_consumption_dup;

-- 3) 补齐唯一约束（代码侧已有幂等预检 + DuplicateKeyException 兜底，
--    唯一键负责兜住并发重复扣减）
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ai_edu_consumption'
        AND INDEX_NAME = 'uk_student_session') = 0,
    'ALTER TABLE `ai_edu_consumption` ADD UNIQUE INDEX `uk_student_session` (`student_user_id`, `session_id`)',
    'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================================
-- 2. ai_edu_schedule：订正 status / repeat_type 的 NULL 值
-- ============================================================================
UPDATE ai_edu_schedule SET status = '1' WHERE status IS NULL;
UPDATE ai_edu_schedule SET repeat_type = 'WEEKLY' WHERE repeat_type IS NULL OR repeat_type = '';

-- 核查：以下两条查询应同时返回 0
--   SELECT COUNT(*) FROM ai_edu_schedule WHERE status IS NULL;
--   SELECT COUNT(*) FROM ai_edu_schedule WHERE repeat_type IS NULL OR repeat_type = '';

-- ============================================================================
-- 3. 数据核查（只读，执行后请人工确认）
-- ============================================================================
-- 是否存在同一学生同一课时的多条消耗记录（应为空）：
--   SELECT student_user_id, session_id, COUNT(*) FROM ai_edu_consumption
--    GROUP BY student_user_id, session_id HAVING COUNT(*) > 1;
-- 是否存在同一教师同一时段跨班重叠的有效排课（应为空，按需处理）：
--   SELECT teacher_user_id, weekday, start_time, end_time, COUNT(*) FROM ai_edu_schedule
--    WHERE status = '1' GROUP BY teacher_user_id, weekday, start_time, end_time HAVING COUNT(*) > 1;
