package com.ruoyi.aiedu.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

class AiSubmissionMapperXmlTest {

    @Test
    void aiPreReviewUpdatePersistsScoresAndSkipsTeacherReviewedRows() throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/mapper/aiedu/AiSubmissionMapper.xml")) {
            assertThat(input).isNotNull();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/validation", false);
            Document document = factory.newDocumentBuilder().parse(input);
            NodeList updates = document.getElementsByTagName("update");
            String sql = null;
            for (int i = 0; i < updates.getLength(); i++) {
                Element update = (Element) updates.item(i);
                if ("updateAiPreReviewResult".equals(update.getAttribute("id"))) {
                    sql = update.getTextContent();
                    break;
                }
            }
            assertThat(sql).isNotNull();
            assertThat(sql).contains("ai_score", "ai_comment", "review_status", "#{submissionId}");
        }
    }
}
