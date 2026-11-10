package com.ruoyi.aiedu.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * 题库 SQL 守门测试。
 *
 * <p>「保存到题库」改为幂等后依赖两条新语句：按记录查已入库题目、按主键覆盖题目 JSON。
 * 两条语句都必须带 {@code user_id} 条件，否则会跨用户读到或改到别人的题库。</p>
 */
class AiQuestionBankMapperXmlTest {

    private Document document;

    @BeforeEach
    void setUp() throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiQuestionBankMapper.xml")) {
            assertThat(input).isNotNull();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/validation", false);
            document = factory.newDocumentBuilder().parse(input);
        }
    }

    @Test
    void selectByRecordIdScopesToCurrentUser() {
        String sql = statement("select", "selectByRecordIdAndUserId");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("where question_record_id = #{recordId}", "and user_id = #{userId}");
    }

    @Test
    void updateByBankIdScopesToCurrentUser() {
        String sql = statement("update", "updateQuestionJsonByBankId");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("set question_json = #{questionJson}");
        assertThat(sql).contains("where bank_id = #{bankId}", "and user_id = #{userId}");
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
