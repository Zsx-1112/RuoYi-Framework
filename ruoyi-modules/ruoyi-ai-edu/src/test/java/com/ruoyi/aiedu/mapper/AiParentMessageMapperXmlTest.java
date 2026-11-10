package com.ruoyi.aiedu.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * 家校消息 SQL 的语法守门测试。
 *
 * <p>MySQL 默认 SQL 模式下内置函数名后不能有空格（`count (*)` 会报语法错误），
 * 这类问题单测无法通过 mock 发现，只能在 XML 层面断言。</p>
 */
class AiParentMessageMapperXmlTest {

    @Test
    void selectContactsUsesTightFunctionSyntax() throws Exception {
        String sql = selectSql("selectContacts");
        assertThat(sql).isNotNull();
        // MySQL 不允许 count 与括号之间有空格
        assertThat(sql).doesNotContain("count (");
        assertThat(sql).contains("count(*)");
    }

    private String selectSql(String id) throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiParentMessageMapper.xml")) {
            assertThat(input).isNotNull();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/validation", false);
            Document document = factory.newDocumentBuilder().parse(input);
            NodeList selects = document.getElementsByTagName("select");
            for (int i = 0; i < selects.getLength(); i++) {
                Element select = (Element) selects.item(i);
                if (id.equals(select.getAttribute("id"))) {
                    return select.getTextContent();
                }
            }
            return null;
        }
    }
}
