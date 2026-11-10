-- ============================================================
-- V2.5.0 交易闭环：订单状态机、退款流水
-- ============================================================

-- 退款流水：全额退款一单一条，uk_refund_order 兜住后台重复点击
CREATE TABLE IF NOT EXISTS ai_edu_refund_record
(
    refund_id         bigint       NOT NULL AUTO_INCREMENT COMMENT '退款ID',
    refund_no         varchar(64)  NOT NULL COMMENT '退款单号',
    order_id          bigint       NOT NULL COMMENT '订单ID',
    order_no          varchar(64)  NOT NULL COMMENT '订单号',
    user_id           bigint       NOT NULL COMMENT '用户ID',
    channel_code      varchar(16)  DEFAULT '' COMMENT '支付渠道编码',
    channel_refund_no varchar(64)  DEFAULT '' COMMENT '渠道退款单号',
    refund_amount     decimal(10, 2) DEFAULT 0.00 COMMENT '退款金额',
    refund_status     varchar(16)  DEFAULT 'PROCESSING' COMMENT '退款状态(PROCESSING/SUCCESS/FAILED)',
    refund_source     varchar(16)  DEFAULT 'ADMIN' COMMENT '退款来源(ADMIN/CHANNEL)',
    reason            varchar(255) DEFAULT '' COMMENT '退款原因',
    operator          varchar(64)  DEFAULT '' COMMENT '操作人',
    create_by         varchar(64)  DEFAULT '' COMMENT '创建者',
    create_time       datetime     DEFAULT NULL,
    update_by         varchar(64)  DEFAULT '' COMMENT '更新者',
    update_time       datetime     DEFAULT NULL,
    PRIMARY KEY (refund_id),
    UNIQUE KEY uk_refund_no (refund_no),
    UNIQUE KEY uk_refund_order (order_no),
    KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI会员退款流水表';

-- 超时关单扫描依赖 order_status + pay_status + create_time
ALTER TABLE ai_edu_order
    ADD INDEX idx_status_create (order_status, pay_status, create_time);
