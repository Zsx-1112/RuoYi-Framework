package com.ruoyi.workflow.service.engine.flowable;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.junit.jupiter.api.Test;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

/**
 * 镜像任务无经办人时 fail-fast 特征测试（防止回退成发起人造成越权）。
 *
 * @author ruoyi
 */
class WfFlowableTaskMirrorTest {

    @Test
    void testUnassignedTaskFailsFastInsteadOfFallingBackToStarter() {
        TaskService taskService = mock(TaskService.class);
        WfTaskMapper wfTaskMapper = mock(WfTaskMapper.class);
        WfTaskLifecycleSupport lifecycleSupport = mock(WfTaskLifecycleSupport.class);
        WfFlowableVariableSupport variableSupport = new WfFlowableVariableSupport();

        Task flowableTask = mock(Task.class);
        when(flowableTask.getId()).thenReturn("engine-task-1");
        when(flowableTask.getAssignee()).thenReturn(null);
        when(flowableTask.getTaskDefinitionKey()).thenReturn("apply");

        TaskQuery query = mock(TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.processInstanceId(anyString())).thenReturn(query);
        when(query.active()).thenReturn(query);
        when(query.list()).thenReturn(List.of(flowableTask));

        WfFlowableTaskMirror mirror = new WfFlowableTaskMirror(taskService, wfTaskMapper, lifecycleSupport,
                variableSupport);

        WfInstance instance = new WfInstance();
        instance.setInstanceId(1L);
        instance.setEngineInstanceId("pi-1");
        instance.setStartUserId(999L);

        assertThatThrownBy(() -> mirror.syncOpenTasks(instance, "leave_flow", new Date(), "tester"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("no assignee");
    }
}
