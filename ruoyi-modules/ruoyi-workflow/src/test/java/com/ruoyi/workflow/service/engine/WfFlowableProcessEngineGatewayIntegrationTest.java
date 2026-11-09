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
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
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
 * WfFlowableProcessEngine integration test: exclusive gateway routes by variablesJson amount.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WfFlowableProcessEngineGatewayIntegrationTest {

    private static final long START_USER_ID = 200L;
    private static final long APPLY_ASSIGNEE = 300L;
    private static final long MANAGER_ASSIGNEE = 301L;
    private static final long DIRECTOR_ASSIGNEE = 302L;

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
    private WfFlowableProcessEngine engine;
    private WfDefinition definition;
    private String bpmnXml;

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
        TaskService taskService = processEngine.getTaskService();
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

        bpmnXml = readClasspath("/bpmn/expense_gateway.bpmn20.xml");
        definition = new WfDefinition();
        definition.setDefId(10L);
        definition.setDefKey("expense_gateway");
        definition.setEngineType(WfConstants.ENGINE_BPMN);
        definition.setVersion(1);
        definition.setContent(bpmnXml);

        stubPersistence();
    }

    @AfterEach
    void tearDown() {
        if (processEngine != null) {
            processEngine.close();
        }
    }

    @Test
    void startAndCompleteLowAmountRoutesToManagerAndFinishes() {
        String variablesJson = variablesJson(500);
        Long instanceId = engine.startProcess(definition, "expense", "BK-LOW", "Low expense", variablesJson,
                START_USER_ID, "tester");

        WfTask applyTask = singlePendingTask(instanceId);
        assertThat(applyTask.getNodeId()).isEqualTo("apply");
        assertThat(applyTask.getAssigneeUserId()).isEqualTo(APPLY_ASSIGNEE);

        completeApproved(applyTask, APPLY_ASSIGNEE);

        WfTask managerTask = singlePendingTask(instanceId);
        assertThat(managerTask.getNodeId()).isEqualTo("manager_approve");
        assertThat(managerTask.getAssigneeUserId()).isEqualTo(MANAGER_ASSIGNEE);

        completeApproved(managerTask, MANAGER_ASSIGNEE);

        WfInstance instance = instances.get(instanceId);
        assertThat(instance.getStatus()).isEqualTo(WfConstants.INSTANCE_APPROVED);
        verify(wfInstanceLifecycleSupport).archiveAndClearTerminalInstance(instance);
    }

    @Test
    void startAndCompleteHighAmountRoutesToDirectorAndFinishes() {
        String variablesJson = variablesJson(2500);
        Long instanceId = engine.startProcess(definition, "expense", "BK-HIGH", "High expense", variablesJson,
                START_USER_ID, "tester");

        WfTask applyTask = singlePendingTask(instanceId);
        completeApproved(applyTask, APPLY_ASSIGNEE);

        WfTask directorTask = singlePendingTask(instanceId);
        assertThat(directorTask.getNodeId()).isEqualTo("director_approve");
        assertThat(directorTask.getAssigneeUserId()).isEqualTo(DIRECTOR_ASSIGNEE);

        completeApproved(directorTask, DIRECTOR_ASSIGNEE);

        assertThat(instances.get(instanceId).getStatus()).isEqualTo(WfConstants.INSTANCE_APPROVED);
    }

    @Test
    void rejectOnApplyTerminatesInstance() {
        String variablesJson = variablesJson(500);
        Long instanceId = engine.startProcess(definition, "expense", "BK-REJECT", "Reject expense", variablesJson,
                START_USER_ID, "tester");

        WfTask applyTask = singlePendingTask(instanceId);
        WfCompleteTaskDTO dto = new WfCompleteTaskDTO();
        dto.setTaskId(applyTask.getTaskId());
        dto.setApproved(false);
        dto.setComment("amount invalid");

        engine.completeTask(dto, APPLY_ASSIGNEE, "tester");

        WfInstance instance = instances.get(instanceId);
        assertThat(instance.getStatus()).isEqualTo(WfConstants.INSTANCE_REJECTED);
        assertThat(pendingTasks(instanceId)).isEmpty();
        verify(wfInstanceLifecycleSupport).archiveAndClearTerminalInstance(instance);
    }

    private void completeApproved(WfTask task, Long userId) {
        WfCompleteTaskDTO dto = new WfCompleteTaskDTO();
        dto.setTaskId(task.getTaskId());
        dto.setApproved(true);
        dto.setComment("ok");
        engine.completeTask(dto, userId, "tester");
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

    private static String variablesJson(int amount) {
        return """
                {
                  "amount": %d,
                  "managerUserId": %d,
                  "directorUserId": %d,
                  "wfNodeApprovers": { "apply": [%d] }
                }
                """.formatted(amount, MANAGER_ASSIGNEE, DIRECTOR_ASSIGNEE, APPLY_ASSIGNEE);
    }

    private void stubPersistence() {
        when(wfDefinitionMapper.selectWfDefinitionByDefId(10L)).thenReturn(definition);
        when(wfInstanceMapper.countRunningByBusiness(any(), any())).thenReturn(0);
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
    }

    private static String readClasspath(String path) throws IOException {
        try (InputStream in = WfFlowableProcessEngineGatewayIntegrationTest.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing classpath resource: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
