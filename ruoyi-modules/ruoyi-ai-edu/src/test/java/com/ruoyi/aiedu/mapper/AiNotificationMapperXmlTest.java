package com.ruoyi.aiedu.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * 通知 SQL 的语法与语义守门测试。
 *
 * <p>覆盖两个容易回归的点：内置函数名后不能有空格；已读写入必须幂等。</p>
 */
class AiNotificationMapperXmlTest {

    @Test
    void notificationSqlUsesTightFunctionSyntax() throws Exception {
        for (String id : new String[]{"selectMyNotifications", "selectMyNotificationById", "countMyUnread"}) {
            String sql = statement("select", id);
            assertThat(sql).as(id).isNotNull();
            assertThat(sql).as(id).doesNotContain("count (");
        }
    }

    @Test
    void countMyUnreadOnlyCountsPublishedUnread() throws Exception {
        String sql = statement("select", "countMyUnread");
        assertThat(sql).contains("rd.user_id is null");
    }

    @Test
    void markReadIsIdempotent() throws Exception {
        String sql = statement("insert", "markRead");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("on duplicate key update");
    }

    @Test
    void markAllReadSkipsExistingRows() throws Exception {
        String sql = statement("insert", "markAllRead");
        assertThat(sql).isNotNull();
        assertThat(sql).contains("insert ignore into ai_edu_notification_read");
    }

    /**
     * 家长可见性必须限定「已生效」绑定，否则待确认/已拒绝的申请也能读到班级通知。
     */
    @Test
    void parentVisibilityRequiresActiveRelation() throws Exception {
        String xml;
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiNotificationMapper.xml")) {
            assertThat(input).isNotNull();
            xml = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        int index = 0;
        int occurrences = 0;
        while ((index = xml.indexOf("join ai_edu_parent_student ps", index)) >= 0) {
            occurrences++;
            String tail = xml.substring(index, Math.min(xml.length(), index + 200));
            assertThat(tail).as("第 " + occurrences + " 处家长 join").contains("ps.status = 1");
            index += 10;
        }
        assertThat(occurrences).isEqualTo(5);
    }

    private String statement(String tag, String id) throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiNotificationMapper.xml")) {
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
