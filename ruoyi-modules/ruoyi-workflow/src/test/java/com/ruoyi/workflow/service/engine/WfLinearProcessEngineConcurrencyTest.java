package com.ruoyi.workflow.service.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.dto.WfReturnTaskDTO;
import com.ruoyi.workflow.domain.dto.WfTransferTaskDTO;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfGraphEngine;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.support.WfAssigneeResolver;
import com.ruoyi.workflow.service.support.WfDefinitionCache;
import com.ruoyi.workflow.service.support.WfInstanceLifecycleSupport;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

/**
 * LINEAR 引擎并发安全特征测试（P1-5 / P0-2 修复）
 */
@ExtendWith(MockitoExtension.class)
class WfLinearProcessEngineConcurrencyTest {

    @Mock
    private WfDefinitionCache wfDefinitionCache;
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
    private WfLinearProcessEngine engine;

    private WfTask task;
    private WfInstance instance;
    private final Date now = new Date();

    @BeforeEach
    void setUp() {
        task = new WfTask();
        task.setTaskId(11L);
        task.setInstanceId(900L);
        task.setNodeId("approve");
        task.setNodeName("审批");
        task.setAssigneeUserId(100L);
        task.setStatus(WfConstants.TASK_PENDING);
        task.setDefKey("leave_flow");

        instance = new WfInstance();
        instance.setInstanceId(900L);
        instance.setStatus(WfConstants.INSTANCE_RUNNING);
        instance.setDefId(10L);
        instance.setDefKey("leave_flow");
    }

    @Test
    void testTransferCasLostThrowsBusinessError() {
        when(wfTaskMapper.selectWfTaskById(11L)).thenReturn(task);
        when(wfTaskLifecycleSupport.resolveDelegatedAssignee(eq(300L), any(), any())).thenReturn(300L);
        when(wfTaskMapper.updateWfTaskTransferIfPending(eq(11L), eq(100L), eq(300L), any(), any(), any(), any(), any()))
                .thenReturn(0);

        WfTransferTaskDTO dto = new WfTransferTaskDTO();
        dto.setTaskId(11L);
        dto.setTargetUserId(300L);
        dto.setComment("转办");

        assertThatThrownBy(() -> engine.transferTask(dto, 100L, "user100"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("Task state changed");
    }

    @Test
    void testReturnCasLostThrowsBusinessError() {
        when(wfTaskMapper.selectWfTaskById(11L)).thenReturn(task);
        when(wfInstanceMapper.selectWfInstanceById(900L)).thenReturn(instance);
        when(wfDefinitionCache.getGraph(10L)).thenReturn(graph());
        when(wfTaskMapper.updateWfTaskFinishIfPending(eq(11L), eq(100L), eq(WfConstants.TASK_RETURNED), any(), any(), any()))
                .thenReturn(0);

        WfReturnTaskDTO dto = new WfReturnTaskDTO();
        dto.setTaskId(11L);
        dto.setTargetNodeId("first");
        dto.setComment("退回");

        assertThatThrownBy(() -> engine.returnTask(dto, 100L, "user100"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("Task state changed");
    }

    @Test
    void testCancelInstanceArchivesAndCancelsPendingTasks() {
        engine.cancelInstance(instance, "user100", "cancelled by starter");

        verify(wfInstanceMapper).updateWfInstance(instance);
        assertThat(instance.getStatus()).isEqualTo(WfConstants.INSTANCE_CANCELLED);
        verify(wfTaskMapper).cancelPendingByInstanceAndNode(900L, instance.getCurrentNodeId(), "user100");
        verify(wfTaskMapper).cancelPendingByInstanceId(900L, "user100");
        verify(wfInstanceLifecycleSupport).createEndCcRecords(eq(900L), any(), any());
        verify(wfInstanceLifecycleSupport).archiveAndClearTerminalInstance(instance);
    }

    private WfGraphDefinition graph() {
        return WfGraphEngine.parse("""
                {
                  "startNode": "start",
                  "nodes": {
                    "start": {"type": "start", "name": "开始", "next": "first"},
                    "first": {"type": "task", "name": "首审", "next": "approve"},
                    "approve": {"type": "task", "name": "审批", "next": "end"},
                    "end": {"type": "end", "name": "结束"}
                  }
                }
                """);
    }
}
