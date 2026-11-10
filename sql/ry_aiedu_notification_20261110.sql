-- ============================================================
-- ruoyi-ai-edu 通知闭环：通知已读表
-- 适用：已按 sql/20260922/ry-cloud.sql 初始化过的环境
-- 说明：可重复执行；不修改 ai_edu_notification 原有数据
-- ============================================================

-- ------------------------------------------------------------
-- 1. 通知已读记录
--    收件人不在发布时物化，而是按班级成员关系动态计算可见范围，
--    本表只记录「谁在什么时间读过」，因此后入班的学生/新绑定家长
--    也能看到历史通知。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ai_edu_notification_read`
(
    `notification_id` bigint   NOT NULL COMMENT '通知ID',
    `user_id`         bigint   NOT NULL COMMENT '阅读用户ID',
    `read_at`         datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    PRIMARY KEY (`notification_id`, `user_id`) USING BTREE,
    INDEX             `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知已读记录表';
