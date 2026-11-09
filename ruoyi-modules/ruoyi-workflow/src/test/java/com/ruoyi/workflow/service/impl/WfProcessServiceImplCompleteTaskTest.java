package com.ruoyi.workflow.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfGraphEngine;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.engine.WfLinearProcessEngine;
import com.ruoyi.workflow.service.support.WfAssigneeResolver;
import com.ruoyi.workflow.service.support.WfDefinitionCache;
import com.ruoyi.workflow.service.support.WfInstanceLifecycleSupport;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

@ExtendWith(MockitoExtension.class)
class WfProcessServiceImplCompleteTaskTest {

    @Mock
    private WfInstanceMapper wfInstanceMapper;
    @Mock
    private WfTaskMapper wfTaskMapper;
    @Mock
    private WfInstanceLifecycleSupport wfInstanceLifecycleSupport;
    @Mock
    private WfAssigneeResolver wfAssigneeResolver;
    @Mock
    private WfTaskLifecycleSupport wfTaskLifecycleSupport;
    @Mock
    private WfDefinitionCache wfDefinitionCache;

    @InjectMocks
    private WfLinearProcessEngine service;

    @Test
    void testCompleteTaskRejectArchivesTerminalInstance() {
        WfTask task = new WfTask();
        task.setTaskId(501L);
        task.setInstanceId(601L);
        task.setNodeId("approve");
        task.setNodeName("主管审批");
        task.setAssigneeUserId(300L);
        task.setStatus(WfConstants.TASK_PENDING);

        WfInstance instance = new WfInstance();
        instance.setInstanceId(601L);
        instance.setDefId(10L);
        instance.setEngineType(WfConstants.ENGINE_LINEAR);
        instance.setStatus(WfConstants.INSTANCE_RUNNING);
        instance.setVariablesJson("{}");

        WfGraphDefinition graph = WfGraphEngine.parse("""
                {
                  "startNode": "start",
                  "nodes": {
                    "start": {"type": "start", "name": "开始", "next": "approve"},
                    "approve": {"type": "task", "name": "主管审批", "next": "end"},
                    "end": {"type": "end", "name": "结束"}
                  }
                }
                """);

        when(wfTaskMapper.selectWfTaskById(501L)).thenReturn(task);
        when(wfInstanceMapper.selectWfInstanceById(601L)).thenReturn(instance);
        when(wfDefinitionCache.getGraph(10L)).thenReturn(graph);
        when(wfTaskMapper.updateWfTaskFinishIfPending(eq(501L), eq(300L), eq(WfConstants.TASK_REJECTED), eq("驳回原因"), eq("tester"), any())).thenReturn(1);

        WfCompleteTaskDTO dto = new WfCompleteTaskDTO();
        dto.setTaskId(501L);
        dto.setApproved(false);
        dto.setComment("驳回原因");

        service.completeTask(dto, 300L, "tester");

        verify(wfTaskMapper).cancelPendingByInstanceAndNode(601L, "approve", "tester");
        verify(wfTaskMapper).cancelPendingByInstanceId(601L, "tester");
        verify(wfInstanceMapper).updateWfInstance(instance);
        verify(wfInstanceLifecycleSupport).createEndCcRecords(eq(601L), eq("{}"), any());
        verify(wfInstanceLifecycleSupport).archiveAndClearTerminalInstance(instance);
    }
}
