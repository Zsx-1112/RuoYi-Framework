-- ============================================================
-- ruoyi-ai-edu 家长端闭环：绑定申请 → 确认
-- 适用：已按 sql/20260922/ry-cloud.sql 初始化过的环境
-- 说明：可重复执行；历史绑定关系默认置为「已生效」，不改变现有可见范围
--       全部用 information_schema 判断 + 动态 SQL，不依赖 DELIMITER
-- ============================================================

-- ------------------------------------------------------------
-- 1. ai_edu_parent_student 增加绑定状态
--    status=0 待确认，1 已生效，2 已拒绝。
--    只有 status=1 的关系参与可见性判定，待确认的申请看不到任何数据。
-- ------------------------------------------------------------
SET @has_status := (SELECT COUNT(*) FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ai_edu_parent_student'
                      AND COLUMN_NAME = 'status');
SET @sql := IF(@has_status = 0,
        'ALTER TABLE `ai_edu_parent_student` ADD COLUMN `status` tinyint NOT NULL DEFAULT 1 COMMENT ''绑定状态：0待确认 1已生效 2已拒绝'' AFTER `relation`',
        'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_apply := (SELECT COUNT(*) FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ai_edu_parent_student'
                     AND COLUMN_NAME = 'apply_user_id');
SET @sql := IF(@has_apply = 0,
        'ALTER TABLE `ai_edu_parent_student` ADD COLUMN `apply_user_id` bigint NULL COMMENT ''发起申请人（家长自行申请时为其本人）'' AFTER `status`',
        'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_confirm_by := (SELECT COUNT(*) FROM information_schema.COLUMNS
                        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ai_edu_parent_student'
                          AND COLUMN_NAME = 'confirm_by');
SET @sql := IF(@has_confirm_by = 0,
        'ALTER TABLE `ai_edu_parent_student` ADD COLUMN `confirm_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT ''确认/拒绝人账号'' AFTER `apply_user_id`',
        'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_confirm_time := (SELECT COUNT(*) FROM information_schema.COLUMNS
                          WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ai_edu_parent_student'
                            AND COLUMN_NAME = 'confirm_time');
SET @sql := IF(@has_confirm_time = 0,
        'ALTER TABLE `ai_edu_parent_student` ADD COLUMN `confirm_time` datetime NULL DEFAULT NULL COMMENT ''确认/拒绝时间'' AFTER `confirm_by`',
        'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_idx := (SELECT COUNT(*) FROM information_schema.STATISTICS
                 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ai_edu_parent_student'
                   AND INDEX_NAME = 'idx_status');
SET @sql := IF(@has_idx = 0,
        'ALTER TABLE `ai_edu_parent_student` ADD INDEX `idx_status`(`status` ASC) USING BTREE',
        'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 历史数据：已存在的绑定关系一律视为已生效
UPDATE `ai_edu_parent_student`
SET `status` = 1
WHERE `status` IS NULL;

-- ------------------------------------------------------------
-- 2. 家长中心菜单
-- ------------------------------------------------------------
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`,
                        `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2278, '家长中心', 2200, 11, 'parent', 'ai-edu/parent/index', '', '', 1, 0, 'C', '0', '0',
       'aiedu:parent:portal', 'peoples', 'admin', '2026-11-11 10:00:00', '', NULL, '家长绑定申请与孩子学习概览'
WHERE NOT EXISTS(SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2278);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, 2278
WHERE NOT EXISTS(SELECT 1 FROM `sys_role_menu` WHERE `role_id` = 1 AND `menu_id` = 2278);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 2, 2278
WHERE NOT EXISTS(SELECT 1 FROM `sys_role_menu` WHERE `role_id` = 2 AND `menu_id` = 2278);
