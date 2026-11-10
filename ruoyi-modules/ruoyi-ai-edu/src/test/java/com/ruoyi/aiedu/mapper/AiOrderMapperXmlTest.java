package com.ruoyi.aiedu.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * 订单 SQL 守门测试。
 *
 * <p>订单状态机完全依赖 UPDATE 上的状态守卫：一旦守卫丢失，
 * 已支付订单可能被关单任务关闭，或已退款订单被重复退款。</p>
 */
class AiOrderMapperXmlTest {

    private Document document;
    private String rawXml;

    @BeforeEach
    void setUp() throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiOrderMapper.xml")) {
            assertThat(input).isNotNull();
            rawXml = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiOrderMapper.xml")) {
            assertThat(input).isNotNull();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/validation", false);
            document = factory.newDocumentBuilder().parse(input);
        }
    }

    @Test
    void closeUnpaidOrderOnlyTouchesCreatedUnpaidOrders() {
        String sql = statement("update", "closeUnpaidOrder");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("order_status = 'CREATED'", "pay_status = 'UNPAID'");
        assertThat(sql).contains("set order_status = #{orderStatus}", "pay_status   = 'CLOSED'");
    }

    @Test
    void selectExpiredUnpaidOrdersFiltersPendingAndLimitsBatch() {
        String sql = statement("select", "selectExpiredUnpaidOrders");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("order_status = 'CREATED'", "pay_status = 'UNPAID'", "create_time <=");
        assertThat(sql).containsIgnoringCase("limit #{limit}");
    }

    @Test
    void payAndRefundUpdatesGuardAgainstDoubleGrant() {
        assertThat(statement("update", "updatePaySuccessWithChannel")).contains("and pay_status <> 'PAID'");
        assertThat(statement("update", "updateOrderRefund")).contains("and order_status != 'REFUNDED'");
    }

    @Test
    void onlyOnePaySuccessStatementExists() {
        // 收敛到带渠道的版本，避免两条「支付成功」语句各自演化
        assertThat(statement("update", "updatePaySuccess")).isNull();
    }

    @Test
    void activePaidOrderQueryOnlyConsidersMembershipOrders() {
        // 课时包订单与会员订单同表，若这里不过滤，课时包会被当成套餐解析权益
        String sql = statement("select", "selectLatestActivePaidOrderByUserId");
        assertThat(sql).contains("item_type = 'MEMBERSHIP'");
    }

    @Test
    void resultMapAndSelectsIncludeChannelTradeNo() {
        // 列名写在 <result column="..."/> 的属性里，textContent 取不到，直接断言原文
        assertThat(rawXml).contains("property=\"channelTradeNo\" column=\"channel_trade_no\"");
        assertThat(statement("sql", "orderColumns")).contains("channel_trade_no");
    }

    private String statement(String tag, String id) {
        Map<String, String> statements = new HashMap<>();
        NodeList nodes = document.getElementsByTagName(tag);
        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            statements.put(element.getAttribute("id"), element.getTextContent());
        }
        return statements.get(id);
    }
}
