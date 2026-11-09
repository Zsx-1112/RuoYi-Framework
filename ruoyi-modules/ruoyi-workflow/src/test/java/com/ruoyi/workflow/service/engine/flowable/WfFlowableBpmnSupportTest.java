package com.ruoyi.workflow.service.engine.flowable;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class WfFlowableBpmnSupportTest {

    @Test
    void testFirstUserTaskIdFromSampleBpmn() {
        String bpmn = """
                <?xml version="1.0" encoding="UTF-8"?>
                <definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
                  xmlns:flowable="http://flowable.org/bpmn"
                  targetNamespace="http://ruoyi.workflow">
                  <process id="leave_flow" name="Leave" isExecutable="true">
                    <startEvent id="start"/>
                    <sequenceFlow sourceRef="start" targetRef="approve"/>
                    <userTask id="approve" name="????????" flowable:assignee="${assigneeUserId}"/>
                    <sequenceFlow sourceRef="approve" targetRef="end"/>
                    <endEvent id="end"/>
                  </process>
                </definitions>
                """;
        assertThat(WfFlowableBpmnSupport.firstUserTaskId(bpmn)).isEqualTo("approve");
        assertThat(WfFlowableBpmnSupport.userTaskCount(bpmn)).isEqualTo(1);
        assertThat(WfFlowableBpmnSupport.extractProcessId(bpmn)).isEqualTo("leave_flow");
        assertThat(WfFlowableBpmnSupport.listUserTaskIdsInOrder(bpmn)).containsExactly("approve");
    }

    @Test
    void testUserTaskOrderForLeaveApproval() throws IOException {
        String bpmn = readClasspath("/bpmn/leave_approval.bpmn20.xml");
        assertThat(WfFlowableBpmnSupport.listUserTaskIdsInOrder(bpmn)).containsExactly("apply", "manager");
        assertThat(WfFlowableBpmnSupport.userTaskOrder(bpmn).get("apply")).isLessThan(
                WfFlowableBpmnSupport.userTaskOrder(bpmn).get("manager"));
    }

    private static String readClasspath(String path) throws IOException {
        try (InputStream in = WfFlowableBpmnSupportTest.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing classpath resource: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
