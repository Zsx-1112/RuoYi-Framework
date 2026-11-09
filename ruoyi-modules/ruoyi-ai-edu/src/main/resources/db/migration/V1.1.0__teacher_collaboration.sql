-- 1) 班级
CREATE TABLE ai_edu_class
(
    class_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_user_id  BIGINT      NOT NULL COMMENT '班主任（教师）用户ID',
    class_name       VARCHAR(64) NOT NULL COMMENT '班级名称',
    grade            VARCHAR(32) NULL                    COMMENT '年级，如 七年级',
    subject          VARCHAR(32) NULL                    COMMENT '学科，如 语文',
    invite_code      VARCHAR(8)  NOT NULL COMMENT '8位邀请码（字母+数字，库内唯一）',
    invite_expire_at DATETIME NULL                    COMMENT '邀请码过期时间，NULL=永久有效',
    status           TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0解散',
    remark           VARCHAR(255) NULL,
    create_by        VARCHAR(64) NULL,
    create_time      DATETIME             DEFAULT CURRENT_TIMESTAMP,
    update_by        VARCHAR(64) NULL,
    update_time      DATETIME             DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_class_invite_code (invite_code),
    KEY              idx_class_teacher (teacher_user_id, status),
    KEY              idx_class_teacher_create (teacher_user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级';

-- 2) 班级成员
CREATE TABLE ai_edu_class_member
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id        BIGINT  NOT NULL,
    student_user_id BIGINT  NOT NULL,
    join_time       DATETIME         DEFAULT CURRENT_TIMESTAMP,
    total_lessons   int              DEFAULT 0 COMMENT '总课时数',
    used_lessons    int              DEFAULT 0 COMMENT '已消耗课时',
    remain_lessons  int              DEFAULT 0 COMMENT '剩余课时',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1在班 0退出',
    create_by       VARCHAR(64) NULL,
    create_time     DATETIME         DEFAULT CURRENT_TIMESTAMP,
    update_by       VARCHAR(64) NULL,
    update_time     DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_class_student (class_id, student_user_id),
    KEY             idx_student_status (student_user_id, status),
    KEY             idx_class_status (class_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级成员';

-- 3) 班级作业
CREATE TABLE ai_edu_class_assignment
(
    assignment_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id        BIGINT       NOT NULL,
    teacher_user_id BIGINT       NOT NULL,
    source_type     VARCHAR(16)  NOT NULL COMMENT 'QUESTION / LESSON / ESSAY / BANK',
    source_id       BIGINT       NOT NULL COMMENT '引用原 AI 产出记录ID',
    title           VARCHAR(128) NOT NULL,
    description     VARCHAR(512) NULL,
    deadline        DATETIME NULL,
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1进行中 2已截止 3已撤回',
    publish_time    DATETIME              DEFAULT CURRENT_TIMESTAMP,
    create_by       VARCHAR(64) NULL,
    create_time     DATETIME              DEFAULT CURRENT_TIMESTAMP,
    update_by       VARCHAR(64) NULL,
    update_time     DATETIME              DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY             idx_assignment_class (class_id, status, deadline),
    KEY             idx_assignment_teacher (teacher_user_id, create_time),
    KEY             idx_assignment_source (source_type, source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级作业';

-- 4) 作业提交
CREATE TABLE ai_edu_class_submission
(
    submission_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id     BIGINT  NOT NULL,
    student_user_id   BIGINT  NOT NULL,
    answer_content    MEDIUMTEXT NULL,
    attach_url        VARCHAR(512) NULL,
    submit_time       DATETIME NULL,
    review_status     TINYINT NOT NULL DEFAULT 0 COMMENT '0未提交 1已提交 2已批改',
    ai_score          INT NULL                      COMMENT 'AI 预批分数 0-100',
    ai_comment        MEDIUMTEXT NULL,
    score_detail_json longtext NULL                      COMMENT '每题得分详情JSON',
    final_score       INT NULL                      COMMENT '教师最终分数（可等于 ai_score）',
    teacher_comment   MEDIUMTEXT NULL,
    review_time       DATETIME NULL,
    create_by         VARCHAR(64) NULL,
    create_time       DATETIME         DEFAULT CURRENT_TIMESTAMP,
    update_by         VARCHAR(64) NULL,
    update_time       DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_assignment_student (assignment_id, student_user_id),
    KEY               idx_submission_student (student_user_id, review_status),
    KEY               idx_submission_assignment (assignment_id, review_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交';
