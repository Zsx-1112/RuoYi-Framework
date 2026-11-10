-- ============================================================
-- V2.6.0 课时包：商品目录 + 订单商品类型
-- ============================================================

-- 课时包：面向班级的课时充值商品，价格与课时数由管理员维护
CREATE TABLE IF NOT EXISTS ai_edu_lesson_package
(
    package_id   bigint         NOT NULL AUTO_INCREMENT COMMENT '课时包ID',
    package_name varchar(64)    NOT NULL COMMENT '课时包名称',
    lesson_count int            NOT NULL DEFAULT 0 COMMENT '包含课时数',
    price_amount decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '售价',
    description  varchar(255)   DEFAULT '' COMMENT '说明',
    status       char(1)        DEFAULT '0' COMMENT '状态（0上架 1下架）',
    sort_no      int            DEFAULT 0 COMMENT '排序（升序）',
    create_by    varchar(64)    DEFAULT '' COMMENT '创建者',
    create_time  datetime       DEFAULT NULL COMMENT '创建时间',
    update_by    varchar(64)    DEFAULT '' COMMENT '更新者',
    update_time  datetime       DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (package_id),
    KEY idx_status_sort (status, sort_no)
) ENGINE = InnoDB COMMENT = 'AI课时包';

-- 订单商品类型：会员订单沿用原逻辑，课时包订单支付成功后充值到班级课时账户
ALTER TABLE ai_edu_order
    ADD COLUMN item_type       varchar(16) NOT NULL DEFAULT 'MEMBERSHIP' COMMENT '商品类型(MEMBERSHIP/LESSON_PACKAGE)' AFTER plan_name,
    ADD COLUMN package_id      bigint      DEFAULT NULL COMMENT '课时包ID' AFTER item_type,
    ADD COLUMN class_id        bigint      DEFAULT NULL COMMENT '课时入账班级ID' AFTER package_id,
    ADD COLUMN student_user_id bigint      DEFAULT NULL COMMENT '课时归属学生ID' AFTER class_id,
    ADD COLUMN lesson_count    int         NOT NULL DEFAULT 0 COMMENT '购买课时数' AFTER student_user_id;

-- 生效套餐只认会员订单，课时包订单不参与会员权益解析
CREATE INDEX idx_item_type ON ai_edu_order (item_type, pay_status, order_status);
