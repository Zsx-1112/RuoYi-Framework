package com.ruoyi.workflow.service.engine.flowable;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.repository.Deployment;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Flowable in-memory integration tests for exclusive gateway routing by business variables.
 */
class WfFlowableExclusiveGatewayIntegrationTest {

    private ProcessEngine processEngine;
    private RepositoryService repositoryService;
    private RuntimeService runtimeService;
    private TaskService taskService;
    private String bpmnXml;

    @BeforeEach
    void setUp() throws IOException {
        processEngine = ProcessEngineConfiguration.createStandaloneInMemProcessEngineConfiguration()
                .setDatabaseSchemaUpdate(ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE)
                .buildProcessEngine();
        repositoryService = processEngine.getRepositoryService();
        runtimeService = processEngine.getRuntimeService();
        taskService = processEngine.getTaskService();
        bpmnXml = readClasspath("/bpmn/expense_gateway.bpmn20.xml");
        repositoryService.createDeployment()
                .name("expense_gateway-test")
                .addString("expense_gateway.bpmn20.xml", bpmnXml)
                .deploy();
    }

    @AfterEach
    void tearDown() {
        if (processEngine != null) {
            processEngine.close();
        }
    }

    @Test
    void routesToManagerWhenAmountIsLow() {
        Map<String, Object> variables = baseVariables(500);
        startAndCompleteApply(variables);

        Task next = singleActiveTask();
        assertThat(next.getTaskDefinitionKey()).isEqualTo("manager_approve");
        assertThat(next.getAssignee()).isEqualTo("301");
    }

    @Test
    void routesToDirectorWhenAmountIsHigh() {
        Map<String, Object> variables = baseVariables(2500);
        startAndCompleteApply(variables);

        Task next = singleActiveTask();
        assertThat(next.getTaskDefinitionKey()).isEqualTo("director_approve");
        assertThat(next.getAssignee()).isEqualTo("302");
    }

    @Test
    void completesEndToEndOnManagerBranch() {
        Map<String, Object> variables = baseVariables(800);
        String processInstanceId = startAndCompleteApply(variables);

        Task managerTask = singleActiveTask();
        taskService.complete(managerTask.getId(), Map.of("approved", true));

        assertThat(runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult())
                .isNull();
    }

    private String startAndCompleteApply(Map<String, Object> variables) {
        String processInstanceId = runtimeService.startProcessInstanceByKey("expense_gateway", variables).getId();
        Task applyTask = singleActiveTask();
        assertThat(applyTask.getTaskDefinitionKey()).isEqualTo("apply");
        taskService.complete(applyTask.getId(), Map.of("approved", true));
        return processInstanceId;
    }

    private Task singleActiveTask() {
        List<Task> tasks = taskService.createTaskQuery().active().list();
        assertThat(tasks).hasSize(1);
        return tasks.get(0);
    }

    private static Map<String, Object> baseVariables(int amount) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("amount", amount);
        variables.put("assigneeUserId", "300");
        variables.put("managerUserId", "301");
        variables.put("directorUserId", "302");
        variables.put("approved", true);
        return variables;
    }

    private static String readClasspath(String path) throws IOException {
        try (InputStream in = WfFlowableExclusiveGatewayIntegrationTest.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing classpath resource: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
