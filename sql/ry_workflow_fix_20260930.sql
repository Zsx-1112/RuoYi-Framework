-- ----------------------------------------------------------------------------
-- ruoyi-workflow 修复迁移脚本（2026-09-30 审查修复配套）
--
-- 幂等性：本脚本可重复执行。所有 DDL 均先查 information_schema.STATISTICS 判断
-- 索引是否已存在，已存在则跳过（MySQL 无 DROP INDEX IF EXISTS，故用 PREPARE 包裹）。
--
-- 与启动校验器的关系：com.ruoyi.workflow.config.WfSchemaValidator 在启动时强制
-- 要求以下 5 个唯一索引存在，缺失任一则服务拒绝启动：
--     wf_instance.uk_business(business_type, business_key)
--     wf_task.uk_engine_task(engine_task_id)
--     wf_definition.uk_def_key_version(def_key, version)
--     wf_historic_instance.uk_instance_id
--     wf_historic_task.uk_task_id
-- 本脚本负责补齐前 3 个；后 2 个属于归档表，仅全量初始化脚本
-- sql/20260922/ry-cloud.sql 建立，老库升级若缺失需另行补齐。
--
-- 执行前请备份 wf_ 相关表。
-- ----------------------------------------------------------------------------

-- 1) wf_task 索引修复：
--    idx_node_status 建在 node_name 上，而 countPendingByInstanceAndNode /
--    cancelPendingByInstanceAndNode 均按 node_id 查询，索引形同虚设；
--    doneList 运行表按 finish_time 排序缺少匹配索引。
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wf_task'
        AND INDEX_NAME = 'idx_node_status') > 0,
    'ALTER TABLE `wf_task` DROP INDEX `idx_node_status`',
    'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wf_task'
        AND INDEX_NAME = 'idx_instance_node_status') = 0,
    'ALTER TABLE `wf_task` ADD INDEX `idx_instance_node_status` (`instance_id`, `node_id`, `status`)',
    'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wf_task'
        AND INDEX_NAME = 'idx_assignee_status_finish') = 0,
    'ALTER TABLE `wf_task` ADD INDEX `idx_assignee_status_finish` (`assignee_user_id`, `status`, `finish_time`)',
    'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2) wf_definition 增加 (def_key, version) 唯一约束，防止并发发布产生重复版本。
--    若下面的查重返回非空，需先人工处理再继续：
--      SELECT def_key, version, count(1) FROM wf_definition GROUP BY def_key, version HAVING count(1) > 1;
--    注：历史库可能已执行过 2026-09-30 的首次修复，本段会自动跳过。
--      SELECT def_key, version, count(1) FROM wf_definition GROUP BY def_key, version HAVING count(1) > 1;
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wf_definition'
        AND INDEX_NAME = 'uk_def_key_version') = 0,
    'ALTER TABLE `wf_definition` ADD UNIQUE INDEX `uk_def_key_version` (`def_key`, `version`)',
    'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 3) wf_instance 增加 (business_type, business_key) 唯一约束。
--    WfLinearProcessEngine#insertInstanceGuarded / WfFlowableProcessEngine#insertInstanceGuarded
--    依赖该唯一键捕获 DuplicateKeyException 实现并发启动防重，缺失将静默失效。
--    补充前先查重，若返回非空需先人工清理：
--      SELECT business_type, business_key, count(1) FROM wf_instance GROUP BY business_type, business_key HAVING count(1) > 1;
--    历史上执行过旧版"锁行"机制的库（status='9' 且 engine_instance_id='' 的垃圾行）需先清理：
--      DELETE FROM wf_instance WHERE engine_instance_id = '' AND def_id = 0 AND status = '9';
--    （当前代码已不再使用锁行方案，该 DELETE 仅用于清理历史残留，执行前请确认业务数据。）
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wf_instance'
        AND INDEX_NAME = 'uk_business') = 0,
    'ALTER TABLE `wf_instance` ADD UNIQUE INDEX `uk_business` (`business_type`, `business_key`)',
    'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 4) wf_task 增加 engine_task_id 唯一约束。
--    WfFlowableTaskMirror#mirrorOne 依赖该唯一键捕获 DuplicateKeyException，
--    保证 Flowable -> wf_task 镜像在并发 syncOpenTasks 下幂等，缺失将产生重复待办行。
--    补充前先查重（只查非 NULL，MySQL 唯一索引允许多个 NULL）：
--      SELECT engine_task_id, count(1) FROM wf_task
--       WHERE engine_task_id IS NOT NULL GROUP BY engine_task_id HAVING count(1) > 1;
--    索引必须只覆盖 engine_task_id 单列：加签任务为 mirror-only，engine_task_id 为 NULL。
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wf_task'
        AND INDEX_NAME = 'uk_engine_task') = 0,
    'ALTER TABLE `wf_task` ADD UNIQUE INDEX `uk_engine_task` (`engine_task_id`)',
    'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 5)（必做，需按实际菜单结构调整 menu_id/parent_id 后手工执行）
--    流程定义"发布"独立权限码：发布是不可逆敏感操作，不应与编辑共用权限。
--    代码已将 WfDefinitionController 的 publish/archive/draftVersion 权限码从
--    "workflow:definition:edit" 切换为 "workflow:definition:publish"，必须同步补菜单，
--    否则非 admin 角色将无法发布/归档。admin 用户拥有 *:*:* 不受影响。
--    先查询现有 workflow 菜单：SELECT menu_id, menu_name, perms FROM sys_menu WHERE perms LIKE 'workflow:definition%';
--    然后：
--      INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache,
--                            menu_type, visible, status, perms, icon, create_by, create_time, remark)
--      VALUES ('流程定义发布', <definition菜单parent_id>, 5, '', '', 1, 0, 'F', '0', '0',
--              'workflow:definition:publish', '#', 'admin', sysdate(), '流程定义发布按钮');
--    并将对应角色绑定该菜单（sys_role_menu）。