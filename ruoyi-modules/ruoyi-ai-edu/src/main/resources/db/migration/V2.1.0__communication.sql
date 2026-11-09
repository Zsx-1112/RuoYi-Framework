-- ============================================================
-- V2.1.0 家校沟通
-- ============================================================

CREATE TABLE ai_edu_parent_student
(
    id              bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    parent_user_id  bigint NOT NULL COMMENT '家长用户ID',
    student_user_id bigint NOT NULL COMMENT '学生用户ID',
    relation        varchar(16) DEFAULT '' COMMENT '关系(父亲/母亲/其他)',
    create_by       varchar(64) DEFAULT '' COMMENT '创建者',
    create_time     datetime    DEFAULT NULL,
    update_by       varchar(64) DEFAULT '' COMMENT '更新者',
    update_time     datetime    DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_parent_student (parent_user_id, student_user_id),
    KEY             idx_parent (parent_user_id),
    KEY             idx_student (student_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长学生关联表';

CREATE TABLE ai_edu_notification
(
    notification_id bigint       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    class_id        bigint       NOT NULL COMMENT '目标班级ID',
    teacher_user_id bigint       NOT NULL COMMENT '发布教师ID',
    title           varchar(200) NOT NULL COMMENT '通知标题',
    content         text         NOT NULL COMMENT '通知内容',
    priority        varchar(8)  DEFAULT 'NORMAL' COMMENT '优先级(HIGH/NORMAL/LOW)',
    status          varchar(16) DEFAULT 'DRAFT' COMMENT '状态(DRAFT/PUBLISHED/ARCHIVED)',
    publish_at      datetime    DEFAULT NULL COMMENT '发布时间',
    create_by       varchar(64) DEFAULT '' COMMENT '创建者',
    create_time     datetime    DEFAULT NULL,
    update_by       varchar(64) DEFAULT '' COMMENT '更新者',
    update_time     datetime    DEFAULT NULL,
    PRIMARY KEY (notification_id),
    KEY             idx_class (class_id),
    KEY             idx_teacher (teacher_user_id),
    KEY             idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

CREATE TABLE ai_edu_parent_message
(
    message_id  bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    class_id    bigint NOT NULL COMMENT '班级ID',
    sender_id   bigint NOT NULL COMMENT '发送者ID',
    receiver_id bigint NOT NULL COMMENT '接收者ID',
    content     text   NOT NULL COMMENT '消息内容',
    msg_type    varchar(16) DEFAULT 'TEXT' COMMENT '消息类型(TEXT/IMAGE/FILE)',
    is_read     char(1)     DEFAULT '0' COMMENT '是否已读(0否 1是)',
    read_at     datetime    DEFAULT NULL COMMENT '读取时间',
    create_by   varchar(64) DEFAULT '' COMMENT '创建者',
    create_time datetime    DEFAULT NULL,
    PRIMARY KEY (message_id),
    KEY         idx_sender_receiver (sender_id, receiver_id),
    KEY         idx_class (class_id),
    KEY         idx_receiver_unread (receiver_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长消息表';

CREATE TABLE ai_edu_feedback
(
    feedback_id     bigint NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
    class_id        bigint NOT NULL COMMENT '班级ID',
    parent_user_id  bigint NOT NULL COMMENT '家长用户ID',
    student_user_id bigint NOT NULL COMMENT '相关学生ID',
    content         text   NOT NULL COMMENT '反馈内容',
    category        varchar(32) DEFAULT 'OTHER' COMMENT '分类(LEARNING/BEHAVIOR/SUGGESTION/OTHER)',
    status          varchar(16) DEFAULT 'PENDING' COMMENT '状态(PENDING/PROCESSING/RESOLVED/CLOSED)',
    reply_content   text        DEFAULT NULL COMMENT '教师回复',
    replied_at      datetime    DEFAULT NULL COMMENT '回复时间',
    replied_by      bigint      DEFAULT NULL COMMENT '回复人(教师ID)',
    create_by       varchar(64) DEFAULT '' COMMENT '创建者',
    create_time     datetime    DEFAULT NULL,
    update_by       varchar(64) DEFAULT '' COMMENT '更新者',
    update_time     datetime    DEFAULT NULL,
    PRIMARY KEY (feedback_id),
    KEY             idx_class (class_id),
    KEY             idx_parent (parent_user_id),
    KEY             idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长反馈表';
