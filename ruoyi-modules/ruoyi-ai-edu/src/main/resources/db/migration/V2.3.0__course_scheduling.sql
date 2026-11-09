-- ============================================================
-- V2.3.0 排课系统
-- ============================================================

CREATE TABLE ai_edu_semester
(
    semester_id   bigint      NOT NULL AUTO_INCREMENT COMMENT '学期ID',
    semester_name varchar(64) NOT NULL COMMENT '学期名称(如2026年春季)',
    start_date    date        NOT NULL COMMENT '开始日期',
    end_date      date        NOT NULL COMMENT '结束日期',
    status        char(1)     DEFAULT '0' COMMENT '状态(0未开始 1进行中 2已结束)',
    create_by     varchar(64) DEFAULT '' COMMENT '创建者',
    create_time   datetime    DEFAULT NULL,
    update_by     varchar(64) DEFAULT '' COMMENT '更新者',
    update_time   datetime    DEFAULT NULL,
    PRIMARY KEY (semester_id),
    KEY           idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表';

CREATE TABLE ai_edu_schedule
(
    schedule_id     bigint      NOT NULL AUTO_INCREMENT COMMENT '排课ID',
    class_id        bigint      NOT NULL COMMENT '班级ID',
    semester_id     bigint      NOT NULL COMMENT '学期ID',
    teacher_user_id bigint      NOT NULL COMMENT '教师ID',
    subject         varchar(32) NOT NULL COMMENT '科目',
    weekday         tinyint     NOT NULL COMMENT '星期(1-7)',
    lesson_slot     varchar(16) NOT NULL COMMENT '课时段(如 1-2)',
    start_time      time        NOT NULL COMMENT '上课时间如08:00',
    end_time        time        NOT NULL COMMENT '下课时间如09:30',
    location        varchar(100) DEFAULT '' COMMENT '上课地点',
    repeat_type     varchar(16)  DEFAULT 'WEEKLY' COMMENT '重复类型(WEEKLY/BIWEEKLY)',
    status          char(1)      DEFAULT '1' COMMENT '状态(0停用 1正常)',
    create_by       varchar(64)  DEFAULT '' COMMENT '创建者',
    create_time     datetime     DEFAULT NULL,
    update_by       varchar(64)  DEFAULT '' COMMENT '更新者',
    update_time     datetime     DEFAULT NULL,
    PRIMARY KEY (schedule_id),
    KEY             idx_class_semester (class_id, semester_id),
    KEY             idx_teacher_time (teacher_user_id, weekday, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排课表';

CREATE TABLE ai_edu_class_session
(
    session_id      bigint NOT NULL AUTO_INCREMENT COMMENT '课时ID',
    schedule_id     bigint NOT NULL COMMENT '关联排课ID',
    class_id        bigint NOT NULL COMMENT '班级ID',
    teacher_user_id bigint NOT NULL COMMENT '教师ID',
    session_date    date   NOT NULL COMMENT '上课日期',
    start_time      time   NOT NULL COMMENT '上课时间',
    end_time        time   NOT NULL COMMENT '下课时间',
    location        varchar(100) DEFAULT '' COMMENT '实际上课地点',
    topic           varchar(100) DEFAULT '' COMMENT '本节课主题',
    status          varchar(16)  DEFAULT 'SCHEDULED' COMMENT '状态(SCHEDULED/ONGOING/COMPLETED/CANCELLED)',
    actual_start    datetime     DEFAULT NULL COMMENT '实际开课时间',
    actual_end      datetime     DEFAULT NULL COMMENT '实际下课时间',
    create_by       varchar(64)  DEFAULT '' COMMENT '创建者',
    create_time     datetime     DEFAULT NULL,
    update_by       varchar(64)  DEFAULT '' COMMENT '更新者',
    update_time     datetime     DEFAULT NULL,
    PRIMARY KEY (session_id),
    KEY             idx_schedule (schedule_id),
    KEY             idx_date (session_date),
    KEY             idx_class_date (class_id, session_date),
    KEY             idx_teacher_date (teacher_user_id, session_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课时记录表';
