
package com.ruoyi.workflow.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.mapper.WfDefinitionMapper;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.engine.WfLinearProcessEngine;
import com.ruoyi.workflow.service.support.WfAssigneeResolver;
import com.ruoyi.workflow.service.support.WfInstanceLifecycleSupport;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

/**
 * WfLinearProcessEngine 发起流程特征测试
 */
@ExtendWith(MockitoExtension.class)
class WfProcessServiceImplStartProcessTest {

    @Mock
    private WfDefinitionMapper wfDefinitionMapper;
    @Mock
    private WfInstanceMapper wfInstanceMapper;
    @Mock
    private WfTaskMapper wfTaskMapper;
    @Mock
    private WfAssigneeResolver wfAssigneeResolver;
    @Mock
    private WfInstanceLifecycleSupport wfInstanceLifecycleSupport;
    @Mock
    private WfTaskLifecycleSupport wfTaskLifecycleSupport;

    @InjectMocks
    private WfLinearProcessEngine service;

    private WfDefinition definition;

    @BeforeEach
    void setUp() {
        definition = new WfDefinition();
        definition.setDefId(10L);
        definition.setDefKey("leave_flow");
        definition.setContent("""
                {
                  \"startNode\": \"start\",
                  \"nodes\": {
                    \"start\": {\"type\": \"start\", \"name\": \"开始\", \"next\": \"approve\"},
                    \"approve\": {\"type\": \"task\", \"name\": \"主管审批\", \"next\": \"end\"},
                    \"end\": {\"type\": \"end\", \"name\": \"结束\"}
                  }
                }
                """);
    }

    @Test
    void testStartProcessCreatesPendingTaskFromVariableApprover() {
        when(wfInstanceMapper.countRunningByBusiness("leave", "BK-001")).thenReturn(0);
        when(wfAssigneeResolver.resolveAssigneeUserIds(eq(10L), eq(200L),
                eq("{\"wfNodeApprovers\":{\"approve\":[300]}}"), eq("approve"), isNull(), isNull()))
                .thenReturn(List.of(300L));
        when(wfTaskLifecycleSupport.createPendingTasksForNode(eq(900L), eq("approve"), eq("主管审批"), eq(List.of(300L)),
                eq("leave_flow"), any(), eq("tester")))
                .thenAnswer(invocation -> {
                    WfTask task = new WfTask();
                    task.setTaskId(901L);
                    task.setInstanceId(invocation.getArgument(0));
                    task.setNodeId(invocation.getArgument(1));
                    task.setNodeName(invocation.getArgument(2));
                    task.setAssigneeUserId(300L);
                    task.setStatus(WfConstants.TASK_PENDING);
                    return List.of(task);
                });
        doAnswer(invocation -> {
            WfInstance instance = invocation.getArgument(0);
            instance.setInstanceId(900L);
            return 1;
        }).when(wfInstanceMapper).insertWfInstance(any(WfInstance.class));

        Long instanceId = service.startProcess(
                definition,
                "leave",
                "BK-001",
                "请假审批",
                "{\"wfNodeApprovers\":{\"approve\":[300]}}",
                200L,
                "tester");

        assertThat(instanceId).isEqualTo(900L);
        ArgumentCaptor<WfInstance> instanceCaptor = ArgumentCaptor.forClass(WfInstance.class);
        verify(wfInstanceMapper).insertWfInstance(instanceCaptor.capture());
        assertThat(instanceCaptor.getValue().getStatus()).isEqualTo(WfConstants.INSTANCE_RUNNING);
        assertThat(instanceCaptor.getValue().getEngineType()).isEqualTo(WfConstants.ENGINE_LINEAR);
        assertThat(instanceCaptor.getValue().getCurrentNodeId()).isEqualTo("approve");

        verify(wfTaskLifecycleSupport).createPendingTasksForNode(eq(900L), eq("approve"), eq("主管审批"), eq(List.of(300L)),
                eq("leave_flow"), any(), eq("tester"));
        verify(wfInstanceLifecycleSupport).createNodeCcRecords(eq(900L), eq("approve"),
                eq("{\"wfNodeApprovers\":{\"approve\":[300]}}"), any());
        verify(wfTaskMapper, never()).insertTaskExt(eq(901L), eq(WfConstants.TASK_OP_DELEGATE_ASSIGN), any(), any(), any(), any());
    }

    @Test
    void testStartProcessConvertsDuplicateKeyToBusinessError() {
        when(wfInstanceMapper.countRunningByBusiness("leave", "BK-001")).thenReturn(0);
        when(wfAssigneeResolver.resolveAssigneeUserIds(eq(10L), eq(200L),
                isNull(), eq("approve"), isNull(), isNull()))
                .thenReturn(List.of(300L));
        doThrow(new org.springframework.dao.DuplicateKeyException("uk_business"))
                .when(wfInstanceMapper).insertWfInstance(any(WfInstance.class));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.startProcess(definition, "leave", "BK-001",
                        "请假审批", null, 200L, "tester"))
                .isInstanceOf(com.ruoyi.common.core.exception.ServiceException.class)
                .hasMessageContaining("A running instance already exists");
    }
}

