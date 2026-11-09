-- ============================================================
-- V2.4.0 考勤与消课
-- ============================================================

CREATE TABLE ai_edu_attendance
(
    attendance_id   bigint NOT NULL AUTO_INCREMENT COMMENT '考勤ID',
    session_id      bigint NOT NULL COMMENT '课时ID',
    class_id        bigint NOT NULL COMMENT '班级ID',
    student_user_id bigint NOT NULL COMMENT '学生ID',
    status          varchar(16)  DEFAULT 'ABSENT' COMMENT '考勤状态(PRESENT/ABSENT/LATE/LEAVE/EARLY)',
    checkin_time    datetime     DEFAULT NULL COMMENT '签到时间',
    source          varchar(16)  DEFAULT 'QR' COMMENT '签到方式(QR/MANUAL/AUTO)',
    remark          varchar(255) DEFAULT '' COMMENT '备注',
    create_by       varchar(64)  DEFAULT '' COMMENT '创建者',
    create_time     datetime     DEFAULT NULL,
    update_by       varchar(64)  DEFAULT '' COMMENT '更新者',
    update_time     datetime     DEFAULT NULL,
    PRIMARY KEY (attendance_id),
    UNIQUE KEY uk_session_student (session_id, student_user_id),
    KEY             idx_student (student_user_id),
    KEY             idx_class (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

CREATE TABLE ai_edu_consumption
(
    consumption_id  bigint   NOT NULL AUTO_INCREMENT COMMENT '消耗记录ID',
    student_user_id bigint   NOT NULL COMMENT '学生ID',
    class_id        bigint   NOT NULL COMMENT '班级ID',
    session_id      bigint   NOT NULL COMMENT '课时ID',
    consumed_at     datetime NOT NULL COMMENT '消耗时间',
    source          varchar(16) DEFAULT 'ATTENDANCE' COMMENT '消耗来源(ATTENDANCE/MANUAL/REFUND)',
    create_by       varchar(64) DEFAULT '' COMMENT '创建者',
    create_time     datetime    DEFAULT NULL,
    PRIMARY KEY (consumption_id),
    -- 同一学生在同一课时上只允许扣一次，配合 deductLesson 幂等预检与
    -- DuplicateKeyException 兜底，防止 /consumption/deduct 重复扣费
    UNIQUE KEY uk_student_session (student_user_id, session_id),
    KEY             idx_student (student_user_id),
    KEY             idx_class (class_id),
    KEY             idx_session (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课时消耗记录表';
