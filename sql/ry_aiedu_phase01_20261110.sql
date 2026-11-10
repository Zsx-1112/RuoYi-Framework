-- ============================================================
-- ruoyi-ai-edu 阶段 0 + 阶段 1 数据库变更
-- 适用：已按 sql/20260922/ry-cloud.sql 初始化过的环境
-- 说明：可重复执行；执行前请备份 ai_edu_class_member / ai_edu_consumption
-- ============================================================

-- ------------------------------------------------------------
-- 1. 收回普通角色（role_id = 2）的 AI 后台管理权限
--    2220 AI教育管理目录、2221 套餐、2222 订单、2223 用户额度及其按钮
-- ------------------------------------------------------------
DELETE
FROM sys_role_menu
WHERE role_id = 2
  AND menu_id BETWEEN 2220 AND 2230;

-- ------------------------------------------------------------
-- 2. 课时账户调整流水
--    班级成员的 total/used/remain 仍在 ai_edu_class_member 上，
--    本表只记录每一次充值/扣减/初始化的审计流水。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ai_edu_lesson_adjust_log`
(
    `id`              bigint   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `class_id`        bigint   NOT NULL COMMENT '班级ID',
    `student_user_id` bigint   NOT NULL COMMENT '学生用户ID',
    `change_lessons`  int      NOT NULL COMMENT '本次变更课时（正数增加，负数扣减）',
    `before_total`    int      NOT NULL DEFAULT 0 COMMENT '变更前总课时',
    `before_used`     int      NOT NULL DEFAULT 0 COMMENT '变更前已用课时',
    `before_remain`   int      NOT NULL DEFAULT 0 COMMENT '变更前剩余课时',
    `after_total`     int      NOT NULL DEFAULT 0 COMMENT '变更后总课时',
    `after_used`      int      NOT NULL DEFAULT 0 COMMENT '变更后已用课时',
    `after_remain`    int      NOT NULL DEFAULT 0 COMMENT '变更后剩余课时',
    `change_type`     varchar(16)       DEFAULT 'ADJUST' COMMENT '变更类型(INIT/GRANT/ADJUST/REFUND)',
    `remark`          varchar(255)      DEFAULT '' COMMENT '备注',
    `operator_id`     bigint            DEFAULT NULL COMMENT '操作人用户ID',
    `create_time`     datetime          DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_class_student` (`class_id`, `student_user_id`) USING BTREE,
    INDEX `idx_create_time` (`create_time`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '班级课时调整流水';

-- ------------------------------------------------------------
-- 3. 课时调整权限（教师/管理员）
-- ------------------------------------------------------------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
                      is_frame, is_cache, menu_type, visible, status, perms, icon, create_by,
                      create_time, update_by, update_time, remark)
SELECT 2277, '课时调整', 2250, 6, '', NULL, '', '', 1, 0, 'F', '0', '0',
       'aiedu:lesson:adjust', '#', 'admin', NOW(), '', NULL, '班级课时充值/扣减'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2277);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 2277
WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 2277);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, 2277
WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 2 AND menu_id = 2277);

-- ------------------------------------------------------------
-- 4. 消课唯一约束兜底（若 sql/ry_aiedu_security_fix_20261009.sql 未执行）
-- ------------------------------------------------------------
SET @uk_exists = (SELECT COUNT(1)
                  FROM information_schema.statistics
                  WHERE table_schema = DATABASE()
                    AND table_name = 'ai_edu_consumption'
                    AND index_name = 'uk_student_session');
SET @uk_sql = IF(@uk_exists = 0,
                 'ALTER TABLE `ai_edu_consumption` ADD UNIQUE INDEX `uk_student_session` (`student_user_id`, `session_id`)',
                 'SELECT 1');
PREPARE uk_stmt FROM @uk_sql;
EXECUTE uk_stmt;
DEALLOCATE PREPARE uk_stmt;
