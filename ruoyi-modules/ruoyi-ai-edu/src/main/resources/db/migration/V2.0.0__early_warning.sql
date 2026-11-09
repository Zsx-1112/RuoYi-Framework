-- ============================================================
-- V2.0.0 学情预警系统
-- ============================================================

-- 1) 预警规则配置
CREATE TABLE ai_edu_warning_rule
(
    rule_id           bigint         NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    class_id          bigint         NOT NULL COMMENT '班级ID',
    teacher_user_id   bigint         NOT NULL COMMENT '创建教师ID',
    rule_type         varchar(32)    NOT NULL COMMENT '规则类型(SUBMISSION_RATE/SCORE_DROP/MISS_DEADLINE/SCORE_LOW)',
    threshold         decimal(10, 2) NOT NULL COMMENT '阈值(%)',
    consecutive_times int          DEFAULT 1 COMMENT '连续触发次数',
    enabled           char(1)      DEFAULT '1' COMMENT '是否启用(0/1)',
    remark            varchar(255) DEFAULT '' COMMENT '备注',
    create_by         varchar(64)  DEFAULT '' COMMENT '创建者',
    create_time       datetime     DEFAULT NULL,
    update_by         varchar(64)  DEFAULT '' COMMENT '更新者',
    update_time       datetime     DEFAULT NULL,
    PRIMARY KEY (rule_id),
    KEY               idx_class_teacher (class_id, teacher_user_id),
    KEY               idx_teacher_type (teacher_user_id, rule_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学情预警规则';

-- 2) 预警记录
CREATE TABLE ai_edu_warning_record
(
    record_id       bigint       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    class_id        bigint       NOT NULL COMMENT '班级ID',
    rule_id         bigint       NOT NULL COMMENT '触发规则ID',
    rule_type       varchar(32)  NOT NULL COMMENT '规则类型',
    student_user_id bigint       NOT NULL COMMENT '风险学生ID',
    warning_value   decimal(10, 2) DEFAULT 0 COMMENT '触发值',
    warning_msg     varchar(255) NOT NULL COMMENT '预警描述',
    severity        varchar(16)    DEFAULT 'MEDIUM' COMMENT '严重度(LOW/MEDIUM/HIGH)',
    status          varchar(16)    DEFAULT 'UNREAD' COMMENT '状态(UNREAD/READ/HANDLED)',
    handled_by      varchar(64)    DEFAULT '' COMMENT '处理人',
    handle_time     datetime       DEFAULT NULL COMMENT '处理时间',
    handle_note     varchar(255)   DEFAULT '' COMMENT '处理备注',
    create_time     datetime       DEFAULT NULL,
    PRIMARY KEY (record_id),
    KEY             idx_class (class_id),
    KEY             idx_student (student_user_id),
    KEY             idx_teacher_student (class_id, student_user_id),
    KEY             idx_status_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学情预警记录';
