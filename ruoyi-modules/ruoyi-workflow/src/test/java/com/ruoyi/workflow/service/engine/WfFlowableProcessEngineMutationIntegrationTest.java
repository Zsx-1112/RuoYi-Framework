package com.ruoyi.workflow.service.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.workflow.config.WfDefinitionCacheProperties;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.dto.WfAddSignTaskDTO;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.domain.dto.WfReturnNodeDTO;
import com.ruoyi.workflow.domain.dto.WfReturnTaskDTO;
import com.ruoyi.workflow.domain.dto.WfTransferTaskDTO;
import com.ruoyi.workflow.mapper.WfDefinitionMapper;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableDefinitionSupport;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableTaskMirror;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableVariableSupport;
import com.ruoyi.workflow.service.support.WfAssigneeResolver;
import com.ruoyi.workflow.service.support.WfDefinitionCache;
import com.ruoyi.workflow.service.support.WfInstanceLifecycleSupport;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

/**
 * BPMN transfer / return / add-sign integration tests.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WfFlowableProcessEngineMutationIntegrationTest {

    private static final long START_USER_ID = 200L;
    private static final long APPLY_ASSIGNEE = 300L;
    private static final long MANAGER_ASSIGNEE = 301L;
    private static final long TRANSFER_TARGET = 310L;
    private static final long ADD_SIGN_TARGET = 311L;

    @Mock
    private WfDefinitionMapper wfDefinitionMapper;
    @Mock
    private WfInstanceMapper wfInstanceMapper;
    @Mock
    private WfTaskMapper wfTaskMapper;
    @Mock
    private WfAssigneeResolver wfAssigneeResolver;
    @Mock
    private WfTaskLifecycleSupport wfTaskLifecycleSupport;
    @Mock
    private WfInstanceLifecycleSupport wfInstanceLifecycleSupport;

    private ProcessEngine processEngine;
    private TaskService taskService;
    private WfFlowableProcessEngine engine;
    private WfDefinition definition;

    private final Map<Long, WfInstance> instances = new ConcurrentHashMap<>();
    private final Map<Long, WfTask> tasksById = new ConcurrentHashMap<>();
    private final Map<String, WfTask> tasksByEngineId = new ConcurrentHashMap<>();
    private final AtomicLong nextInstanceId = new AtomicLong(900L);
    private final AtomicLong nextTaskId = new AtomicLong(1000L);

    @BeforeEach
    void setUp() throws IOException {
        processEngine = ProcessEngineConfiguration.createStandaloneInMemProcessEngineConfiguration()
                .setDatabaseSchemaUpdate(ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE)
                .buildProcessEngine();
        RuntimeService runtimeService = processEngine.getRuntimeService();
        taskService = processEngine.getTaskService();
        WfFlowableVariableSupport variableSupport = new WfFlowableVariableSupport();
        WfFlowableDefinitionSupport definitionSupport = new WfFlowableDefinitionSupport(
                processEngine.getRepositoryService());
        WfFlowableTaskMirror taskMirror = new WfFlowableTaskMirror(taskService, wfTaskMapper,
                wfTaskLifecycleSupport, variableSupport);
        WfDefinitionCache definitionCache = new WfDefinitionCache(mock(RedisService.class), wfDefinitionMapper,
                new WfDefinitionCacheProperties());
        engine = new WfFlowableProcessEngine(runtimeService, taskService, definitionCache, wfInstanceMapper,
                wfTaskMapper, wfAssigneeResolver, wfTaskLifecycleSupport, wfInstanceLifecycleSupport,
                definitionSupport, taskMirror, variableSupport);

        definition = new WfDefinition();
        definition.setDefId(10L);
        definition.setDefKey("leave_approval");
        definition.setEngineType(WfConstants.ENGINE_BPMN);
        definition.setVersion(1);
        definition.setContent(readClasspath("/bpmn/leave_approval.bpmn20.xml"));

        stubPersistence();
    }

    @AfterEach
    void tearDown() {
        if (processEngine != null) {
            processEngine.close();
        }
    }

    @Test
    void transferTaskUpdatesFlowableAndMirrorAssignee() {
        Long instanceId = startLeaveInstance();
        WfTask applyTask = singlePendingTask(instanceId);

        WfTransferTaskDTO dto = new WfTransferTaskDTO();
        dto.setTaskId(applyTask.getTaskId());
        dto.setTargetUserId(TRANSFER_TARGET);
        dto.setComment("handover");
        engine.transferTask(dto, APPLY_ASSIGNEE, "tester");

        WfTask transferred = tasksById.get(applyTask.getTaskId());
        assertThat(transferred.getAssigneeUserId()).isEqualTo(TRANSFER_TARGET);
        assertThat(transferred.getTaskType()).isEqualTo(WfConstants.TASK_TYPE_TRANSFER);
        assertThat(taskService.createTaskQuery().taskId(transferred.getEngineTaskId()).singleResult().getAssignee())
                .isEqualTo(String.valueOf(TRANSFER_TARGET));
        verify(wfTaskLifecycleSupport).recordTaskOperation(eq(applyTask.getTaskId()), eq(WfConstants.TASK_OP_TRANSFER),
                eq(APPLY_ASSIGNEE), eq(TRANSFER_TARGET), eq("handover"), any());
    }

    @Test
    void addSignDefersAdvanceUntilAllTasksOnNodeComplete() {
        Long instanceId = startLeaveInstance();
        WfTask applyTask = singlePendingTask(instanceId);

        WfAddSignTaskDTO addSignDto = new WfAddSignTaskDTO();
        addSignDto.setTaskId(applyTask.getTaskId());
        addSignDto.setTargetUserId(ADD_SIGN_TARGET);
        addSignDto.setComment("need review");
        engine.addSignTask(addSignDto, APPLY_ASSIGNEE, "tester");

        assertThat(pendingTasks(instanceId)).hasSize(2);
        completeApproved(findPendingTask(instanceId, APPLY_ASSIGNEE));

        assertThat(instances.get(instanceId).getCurrentNodeId()).isEqualTo("apply");
        assertThat(pendingTasks(instanceId)).hasSize(1);
        assertThat(pendingTasks(instanceId).get(0).getAssigneeUserId()).isEqualTo(ADD_SIGN_TARGET);

        completeApproved(findPendingTask(instanceId, ADD_SIGN_TARGET));

        WfTask managerTask = singlePendingTask(instanceId);
        assertThat(managerTask.getNodeId()).isEqualTo("manager");
        assertThat(managerTask.getAssigneeUserId()).isEqualTo(MANAGER_ASSIGNEE);
    }

    @Test
    void returnTaskMovesFlowBackToPreviousUserTask() {
        Long instanceId = startLeaveInstance();
        completeApproved(singlePendingTask(instanceId));

        WfTask managerTask = singlePendingTask(instanceId);
        assertThat(managerTask.getNodeId()).isEqualTo("manager");

        WfReturnTaskDTO returnDto = new WfReturnTaskDTO();
        returnDto.setTaskId(managerTask.getTaskId());
        returnDto.setTargetNodeId("apply");
        returnDto.setComment("fix leave days");
        engine.returnTask(returnDto, MANAGER_ASSIGNEE, "tester");

        assertThat(instances.get(instanceId).getCurrentNodeId()).isEqualTo("apply");
        WfTask applyAgain = singlePendingTask(instanceId);
        assertThat(applyAgain.getNodeId()).isEqualTo("apply");
        assertThat(applyAgain.getAssigneeUserId()).isEqualTo(APPLY_ASSIGNEE);
    }

    @Test
    void listReturnableNodesIncludesPreviousApprovedNode() {
        Long instanceId = startLeaveInstance();
        WfTask applyTask = singlePendingTask(instanceId);
        completeApproved(applyTask);

        WfTask managerTask = singlePendingTask(instanceId);
        List<WfReturnNodeDTO> nodes = engine.listReturnableNodes(managerTask.getTaskId(), MANAGER_ASSIGNEE);

        assertThat(nodes).extracting(WfReturnNodeDTO::getNodeId).contains("apply");
    }

    private Long startLeaveInstance() {
        return engine.startProcess(definition, "leave", "BK-MUT", "Leave", variablesJson(), START_USER_ID, "tester");
    }

    private void completeApproved(WfTask task) {
        WfCompleteTaskDTO dto = new WfCompleteTaskDTO();
        dto.setTaskId(task.getTaskId());
        dto.setApproved(true);
        dto.setComment("ok");
        engine.completeTask(dto, task.getAssigneeUserId(), "tester");
    }

    private WfTask findPendingTask(Long instanceId, Long assigneeUserId) {
        return pendingTasks(instanceId).stream()
                .filter(t -> assigneeUserId.equals(t.getAssigneeUserId()))
                .findFirst()
                .orElseThrow();
    }

    private WfTask singlePendingTask(Long instanceId) {
        List<WfTask> pending = pendingTasks(instanceId);
        assertThat(pending).hasSize(1);
        return pending.get(0);
    }

    private List<WfTask> pendingTasks(Long instanceId) {
        List<WfTask> pending = new ArrayList<>();
        for (WfTask task : tasksById.values()) {
            if (instanceId.equals(task.getInstanceId()) && WfConstants.TASK_PENDING.equals(task.getStatus())) {
                pending.add(task);
            }
        }
        return pending;
    }

    private static String variablesJson() {
        return """
                {
                  "managerUserId": %d,
                  "wfNodeApprovers": { "apply": [%d] }
                }
                """.formatted(MANAGER_ASSIGNEE, APPLY_ASSIGNEE);
    }

    private void stubPersistence() {
        when(wfDefinitionMapper.selectWfDefinitionByDefId(10L)).thenReturn(definition);
        when(wfInstanceMapper.countRunningByBusiness(any(), any())).thenReturn(0);
        when(wfInstanceMapper.lockWfInstanceById(any())).thenAnswer(inv -> inv.getArgument(0));
        when(wfAssigneeResolver.resolveAssigneeUserIds(eq(10L), eq(START_USER_ID), any(), eq("apply"), any(), any()))
                .thenReturn(List.of(APPLY_ASSIGNEE));
        when(wfTaskLifecycleSupport.resolveDelegatedAssignee(any(), any(), any())).thenAnswer(inv -> inv.getArgument(0));

        when(wfInstanceMapper.insertWfInstance(any(WfInstance.class))).thenAnswer(inv -> {
            WfInstance instance = inv.getArgument(0);
            long id = nextInstanceId.getAndIncrement();
            instance.setInstanceId(id);
            instances.put(id, instance);
            return 1;
        });
        when(wfInstanceMapper.selectWfInstanceById(any())).thenAnswer(inv -> instances.get(inv.getArgument(0)));
        when(wfInstanceMapper.updateWfInstance(any(WfInstance.class))).thenAnswer(inv -> {
            WfInstance instance = inv.getArgument(0);
            instances.put(instance.getInstanceId(), instance);
            return 1;
        });

        when(wfTaskMapper.insertWfTask(any(WfTask.class))).thenAnswer(inv -> {
            WfTask task = inv.getArgument(0);
            task.setTaskId(nextTaskId.getAndIncrement());
            tasksById.put(task.getTaskId(), task);
            if (task.getEngineTaskId() != null) {
                tasksByEngineId.put(task.getEngineTaskId(), task);
            }
            return 1;
        });
        when(wfTaskMapper.selectWfTaskById(any())).thenAnswer(inv -> tasksById.get(inv.getArgument(0)));
        when(wfTaskMapper.selectPendingByEngineTaskId(any())).thenAnswer(inv -> tasksByEngineId.get(inv.getArgument(0)));
        when(wfTaskMapper.selectPendingByInstanceId(any())).thenAnswer(inv -> pendingTasks(inv.getArgument(0)));
        when(wfTaskMapper.selectInstanceTaskHistory(any())).thenAnswer(inv -> {
            Long instanceId = inv.getArgument(0);
            List<WfTask> history = new ArrayList<>();
            for (WfTask task : tasksById.values()) {
                if (instanceId.equals(task.getInstanceId()) && !WfConstants.TASK_PENDING.equals(task.getStatus())) {
                    history.add(task);
                }
            }
            history.sort((a, b) -> Long.compare(a.getTaskId(), b.getTaskId()));
            return history;
        });
        when(wfTaskMapper.countPendingByInstanceAndNode(any(), any())).thenAnswer(inv -> {
            Long instanceId = inv.getArgument(0);
            String nodeId = inv.getArgument(1);
            int count = 0;
            for (WfTask task : tasksById.values()) {
                if (instanceId.equals(task.getInstanceId()) && nodeId.equals(task.getNodeId())
                        && WfConstants.TASK_PENDING.equals(task.getStatus())) {
                    count++;
                }
            }
            return count;
        });
        when(wfTaskMapper.countPendingByInstanceNodeAndAssignee(any(), any(), any())).thenAnswer(inv -> {
            Long instanceId = inv.getArgument(0);
            String nodeId = inv.getArgument(1);
            Long assignee = inv.getArgument(2);
            int count = 0;
            for (WfTask task : tasksById.values()) {
                if (instanceId.equals(task.getInstanceId()) && nodeId.equals(task.getNodeId())
                        && assignee.equals(task.getAssigneeUserId())
                        && WfConstants.TASK_PENDING.equals(task.getStatus())) {
                    count++;
                }
            }
            return count;
        });
        when(wfTaskMapper.cancelPendingByInstanceAndNode(any(), any(), any())).thenAnswer(inv -> {
            Long instanceId = inv.getArgument(0);
            String nodeId = inv.getArgument(1);
            String updateBy = inv.getArgument(2);
            Date now = new Date();
            for (WfTask task : tasksById.values()) {
                if (instanceId.equals(task.getInstanceId()) && nodeId.equals(task.getNodeId())
                        && WfConstants.TASK_PENDING.equals(task.getStatus())) {
                    task.setStatus(WfConstants.TASK_CANCELLED);
                    task.setUpdateBy(updateBy);
                    task.setUpdateTime(now);
                }
            }
            return 1;
        });
        when(wfTaskMapper.updateWfTask(any(WfTask.class))).thenAnswer(inv -> {
            WfTask task = inv.getArgument(0);
            tasksById.put(task.getTaskId(), task);
            if (task.getEngineTaskId() != null) {
                tasksByEngineId.put(task.getEngineTaskId(), task);
            }
            return 1;
        });
        when(wfTaskMapper.updateWfTaskFinishIfPending(any(), any(), any(), any(), any(), any())).thenAnswer(inv -> {
            Long taskId = inv.getArgument(0);
            WfTask task = tasksById.get(taskId);
            if (task == null || !WfConstants.TASK_PENDING.equals(task.getStatus())) {
                return 0;
            }
            task.setStatus(inv.getArgument(2));
            task.setComment(inv.getArgument(3));
            task.setUpdateBy(inv.getArgument(4));
            task.setFinishTime(inv.getArgument(5));
            task.setUpdateTime(new Date());
            return 1;
        });
        when(wfTaskMapper.updateWfTaskTransferIfPending(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenAnswer(inv -> {
                    Long taskId = inv.getArgument(0);
                    Long expectAssignee = inv.getArgument(1);
                    WfTask task = tasksById.get(taskId);
                    if (task == null || !WfConstants.TASK_PENDING.equals(task.getStatus())
                            || !expectAssignee.equals(task.getAssigneeUserId())) {
                        return 0;
                    }
                    task.setAssigneeUserId(inv.getArgument(2));
                    task.setTaskType(inv.getArgument(3));
                    task.setOriginalAssignee(inv.getArgument(4));
                    task.setComment(inv.getArgument(5));
                    task.setUpdateBy(inv.getArgument(6));
                    task.setUpdateTime(inv.getArgument(7));
                    return 1;
                });
        when(wfTaskMapper.cancelPendingByEngineTaskIdIfPending(any(), any(), any())).thenAnswer(inv -> {
            String engineTaskId = inv.getArgument(0);
            WfTask task = tasksByEngineId.get(engineTaskId);
            if (task == null || !WfConstants.TASK_PENDING.equals(task.getStatus())) {
                return 0;
            }
            task.setStatus(WfConstants.TASK_CANCELLED);
            task.setUpdateBy(inv.getArgument(1));
            task.setFinishTime(inv.getArgument(2));
            task.setUpdateTime(inv.getArgument(2));
            return 1;
        });
    }

    private static String readClasspath(String path) throws IOException {
        try (InputStream in = WfFlowableProcessEngineMutationIntegrationTest.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing classpath resource: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
