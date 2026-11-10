package com.ruoyi.aiedu.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * 家长绑定 SQL 守门测试。
 *
 * <p>核心不变量：只有 status=1 的关系能读数据；待确认列表只返回 status=0。</p>
 */
class AiParentStudentMapperXmlTest {

    @Test
    void activeQueriesFilterByStatus() throws Exception {
        for (String id : new String[]{"selectByParentAndStudent", "selectByParent", "selectByStudent",
                "selectParentIdsByStudent", "countByParentAndClass", "selectActiveChildren"}) {
            String sql = statement("select", id);
            assertThat(sql).as(id).isNotNull();
            assertThat(sql).as(id).contains("status = 1");
        }
    }

    @Test
    void pendingQueriesOnlyReturnPending() throws Exception {
        for (String id : new String[]{"selectPendingForStudent", "selectPendingByTeacher"}) {
            String sql = statement("select", id);
            assertThat(sql).as(id).isNotNull();
            assertThat(sql).as(id).contains("status = 0");
            assertThat(sql).as(id).doesNotContain("ps.status = 1");
        }
    }

    @Test
    void selectByClassIdOnlyReturnsActiveRelations() throws Exception {
        String sql = statement("select", "selectByClassId");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("ps.status = 1");
    }

    @Test
    void insertPersistsStatusAndApplicant() throws Exception {
        String sql = statement("insert", "insertParentStudent");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("status").contains("apply_user_id");
    }

    @Test
    void duplicateCheckIgnoresStatus() throws Exception {
        // 去重必须看任意状态，否则被拒绝过的申请会撞唯一键
        String sql = statement("select", "selectAnyByParentAndStudent");
        assertThat(sql).isNotNull();
        assertThat(sql).doesNotContain("status");
    }

    private String statement(String tag, String id) throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiParentStudentMapper.xml")) {
            assertThat(input).isNotNull();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/validation", false);
            Document document = factory.newDocumentBuilder().parse(input);
            NodeList nodes = document.getElementsByTagName(tag);
            for (int i = 0; i < nodes.getLength(); i++) {
                Element element = (Element) nodes.item(i);
                if (id.equals(element.getAttribute("id"))) {
                    return element.getTextContent();
                }
            }
            return null;
        }
    }
}
