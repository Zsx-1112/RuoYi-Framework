-- ============================================================
-- V2.7.0 运营报表与订单对账
-- ============================================================

-- 对账差异：只记录发现，不自动改单；同一业务日期重复对账会先清空再写入
CREATE TABLE IF NOT EXISTS ai_edu_recon_diff
(
    diff_id      bigint       NOT NULL AUTO_INCREMENT COMMENT '差异ID',
    biz_date     date         NOT NULL COMMENT '对账业务日期',
    diff_type    varchar(32)  NOT NULL COMMENT '差异类型',
    order_no     varchar(64)  DEFAULT NULL COMMENT '订单号',
    refund_no    varchar(64)  DEFAULT NULL COMMENT '退款单号',
    order_amount decimal(10, 2) DEFAULT NULL COMMENT '订单侧金额',
    flow_amount  decimal(10, 2) DEFAULT NULL COMMENT '流水侧金额',
    detail       varchar(500) DEFAULT '' COMMENT '差异说明',
    status       varchar(16)  NOT NULL DEFAULT 'OPEN' COMMENT '状态（OPEN/IGNORED）',
    create_by    varchar(64)  DEFAULT '' COMMENT '创建者',
    create_time  datetime     DEFAULT NULL COMMENT '创建时间',
    update_by    varchar(64)  DEFAULT '' COMMENT '更新者',
    update_time  datetime     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (diff_id),
    KEY idx_biz_date (biz_date, status),
    KEY idx_order_no (order_no)
) ENGINE = InnoDB COMMENT = 'AI订单对账差异';

-- 报表按支付时间/退款成功时间聚合，补两个组合索引避免全表扫描
ALTER TABLE ai_edu_order
    ADD KEY idx_pay_status_time (pay_status, paid_time);

ALTER TABLE ai_edu_refund_record
    ADD KEY idx_refund_status_time (refund_status, update_time);
