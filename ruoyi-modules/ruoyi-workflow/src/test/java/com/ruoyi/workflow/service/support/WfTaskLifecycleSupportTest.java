
package com.ruoyi.workflow.service.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.mapper.WfTaskMapper;

/**
 * WfTaskLifecycleSupport 任务生命周期协作类单元测试
 *
 * @author ruoyi
 * @since 2026-05-26
 */
@ExtendWith(MockitoExtension.class)
class WfTaskLifecycleSupportTest {

    @Mock
    private WfTaskMapper wfTaskMapper;

    @InjectMocks
    private WfTaskLifecycleSupport support;

    @Test
    void testCreatePendingTasksForNodeResolvesDelegateAndRecordsOperation() {
        when(wfTaskMapper.selectActiveDelegateUserId(eq(300L), eq("leave_flow"), any())).thenReturn(500L);
        doAnswer(invocation -> {
            WfTask task = invocation.getArgument(0);
            task.setTaskId(901L);
            return 1;
        }).when(wfTaskMapper).insertWfTask(any(WfTask.class));

        List<WfTask> tasks = support.createPendingTasksForNode(
                700L,
                "approve",
                "主管审批",
                List.of(300L),
                "leave_flow",
                new Date(),
                "tester",
                WfConstants.TASK_TYPE_NORMAL,
                null);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getAssigneeUserId()).isEqualTo(500L);
        assertThat(tasks.get(0).getOriginalAssignee()).isEqualTo(300L);
        verify(wfTaskMapper).insertTaskExt(eq(901L), eq(WfConstants.TASK_OP_DELEGATE_ASSIGN), eq(300L), eq(500L), any(),
                any());

        ArgumentCaptor<WfTask> taskCaptor = ArgumentCaptor.forClass(WfTask.class);
        verify(wfTaskMapper).insertWfTask(taskCaptor.capture());
        assertThat(taskCaptor.getValue().getTaskType()).isEqualTo(WfConstants.TASK_TYPE_NORMAL);
        assertThat(taskCaptor.getValue().getStatus()).isEqualTo(WfConstants.TASK_PENDING);
    }
}

