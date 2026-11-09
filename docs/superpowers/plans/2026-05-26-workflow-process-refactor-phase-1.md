# Workflow Process Service Refactor Phase 1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:
> executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为 `ruoyi-workflow` 建立自动化测试基线，并将 `WfProcessServiceImpl` 中最重的审批人解析、任务创建/审计、实例归档/抄送职责拆出，保留兼容现有接口的薄
façade。

**Architecture:** 本计划只覆盖 `WfProcessServiceImpl` 及其直接协作者，不碰 BPMN 演进和查询 SQL
收敛。先用特征测试锁定当前行为，再把“审批人解析”“任务生命周期”“实例终态处理”拆成独立 Spring 组件，最后把
`WfProcessServiceImpl` 收敛为编排入口。

**Tech Stack:** Java 17, Spring Boot 3.5.x, MyBatis, JUnit 5, Mockito, Maven Surefire

---

## Scope split

本计划只处理一个可独立交付的子问题： **流程推进服务瘦身与测试基线**。

以下内容不要混进本计划，分别单开后续计划：

- `WfTaskMapper.xml` / `WfInstanceMapper.xml` 的运行态/历史态 SQL 收敛
- `WfDefinitionServiceImpl` 的版本/发布/结构化配置拆分
- BPMN 引擎迁移（`docs/BPMN_ENGINE_EVALUATION.md`）

---

## File map

### Existing files to modify

- `ruoyi-modules/ruoyi-workflow/pom.xml` — 增加测试依赖与 surefire 配置，确保模块可以单独跑 JUnit 5 + Mockito 测试
- `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java` —
  删除已抽离的私有方法，改为依赖协作对象完成审批人解析、任务创建、终态归档与抄送
- `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfInstanceQueryServiceImpl.java` —
  复用新的实例终态支持组件，消除重复归档/抄送代码

### New files to create

- `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfAssigneeResolver.java` — 封装
  `variablesJson`、节点配置表、图默认审批人的解析优先级
- `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupport.java` —
  封装任务创建、委托解析、任务操作轨迹写入、节点顺序判断
- `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupport.java` —
  封装节点抄送、结束抄送、终态归档、撤销归档
-
`ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplStartProcessTest.java` —
锁定发起流程的审批人解析与首节点任务创建行为
-
`ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplCompleteTaskTest.java` —
锁定审批通过/驳回的状态推进与终态归档行为
- `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfAssigneeResolverTest.java` —
  验证审批人解析优先级与候选约束
- `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupportTest.java` —
  验证委托解析、任务创建、操作轨迹写入
- `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupportTest.java` —
  验证抄送与终态归档逻辑

---

### Task 1: Add a runnable test baseline for ruoyi-workflow

**Files:**

- Modify: `ruoyi-modules/ruoyi-workflow/pom.xml`
- Create:
  `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplStartProcessTest.java`
- Create:
  `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplCompleteTaskTest.java`

- [ ] **Step 1: Add test dependencies to the workflow module**

Add these dependencies under `<dependencies>` in `ruoyi-modules/ruoyi-workflow/pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

- [ ] **Step 2: Write a failing start-process characterization test**

Create
`ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplStartProcessTest.java`:

```java
package com.ruoyi.workflow.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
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
import com.ruoyi.workflow.service.IWfCcService;

@ExtendWith(MockitoExtension.class)
class WfProcessServiceImplStartProcessTest {

    @Mock
    private WfDefinitionMapper wfDefinitionMapper;
    @Mock
    private WfInstanceMapper wfInstanceMapper;
    @Mock
    private WfTaskMapper wfTaskMapper;
    @Mock
    private IWfCcService wfCcService;

    @InjectMocks
    private WfProcessServiceImpl service;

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
        when(wfDefinitionMapper.selectLatestEnabledByDefKey("leave_flow")).thenReturn(definition);
        when(wfTaskMapper.selectNodeAssigneeUserIds(10L, "approve", 200L)).thenReturn(List.of(300L, 301L));
        when(wfTaskMapper.selectActiveDelegateUserId(300L, "leave_flow", any())).thenReturn(null);
        doAnswer(invocation -> {
            WfInstance instance = invocation.getArgument(0);
            instance.setInstanceId(900L);
            return 1;
        }).when(wfInstanceMapper).insertWfInstance(any(WfInstance.class));
        doAnswer(invocation -> {
            WfTask task = invocation.getArgument(0);
            task.setTaskId(901L);
            return 1;
        }).when(wfTaskMapper).insertWfTask(any(WfTask.class));

        Long instanceId = service.startProcess(
            "leave_flow",
            "leave",
            "BK-001",
            "请假审批",
            "{\"wfNodeApprovers\":{\"approve\":[300]}}",
            200L,
            "tester"
        );

        assertThat(instanceId).isEqualTo(900L);
        ArgumentCaptor<WfInstance> instanceCaptor = ArgumentCaptor.forClass(WfInstance.class);
        verify(wfInstanceMapper).insertWfInstance(instanceCaptor.capture());
        assertThat(instanceCaptor.getValue().getStatus()).isEqualTo(WfConstants.INSTANCE_RUNNING);
        assertThat(instanceCaptor.getValue().getCurrentNodeId()).isEqualTo("approve");

        ArgumentCaptor<WfTask> taskCaptor = ArgumentCaptor.forClass(WfTask.class);
        verify(wfTaskMapper).insertWfTask(taskCaptor.capture());
        assertThat(taskCaptor.getValue().getAssigneeUserId()).isEqualTo(300L);
        assertThat(taskCaptor.getValue().getStatus()).isEqualTo(WfConstants.TASK_PENDING);
        verify(wfCcService).createCcRecords(eq(900L), eq("approve"), eq(List.of()), any());
        verify(wfTaskMapper, never()).insertTaskExt(eq(901L), eq(WfConstants.TASK_OP_DELEGATE_ASSIGN), any(), any(), any(), any());
    }
}
```

- [ ] **Step 3: Run the start-process test and verify it fails before the dependency change is complete**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfProcessServiceImplStartProcessTest test
```

Expected: test compile or runtime failure because the module does not yet have the test dependency baseline and the
current class is hard to instantiate cleanly.

- [ ] **Step 4: Write a failing complete-task characterization test**

Create
`ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplCompleteTaskTest.java`:

```java
package com.ruoyi.workflow.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.mapper.WfDefinitionMapper;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfCcService;

@ExtendWith(MockitoExtension.class)
class WfProcessServiceImplCompleteTaskTest {

    @Mock
    private WfDefinitionMapper wfDefinitionMapper;
    @Mock
    private WfInstanceMapper wfInstanceMapper;
    @Mock
    private WfTaskMapper wfTaskMapper;
    @Mock
    private IWfCcService wfCcService;

    @InjectMocks
    private WfProcessServiceImpl service;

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
        instance.setStatus(WfConstants.INSTANCE_RUNNING);
        instance.setVariablesJson("{}");

        WfDefinition definition = new WfDefinition();
        definition.setDefId(10L);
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

        when(wfTaskMapper.selectWfTaskById(501L)).thenReturn(task);
        when(wfInstanceMapper.selectWfInstanceById(601L)).thenReturn(instance);
        when(wfDefinitionMapper.selectWfDefinitionByDefId(10L)).thenReturn(definition);
        when(wfTaskMapper.updateWfTaskFinishIfPending(eq(501L), eq(300L), eq(WfConstants.TASK_REJECTED), eq("驳回原因"), eq("tester"), any())).thenReturn(1);

        WfCompleteTaskDTO dto = new WfCompleteTaskDTO();
        dto.setTaskId(501L);
        dto.setApproved(false);
        dto.setComment("驳回原因");

        service.completeTask(dto, 300L, "tester");

        verify(wfTaskMapper).cancelPendingByInstanceAndNode(601L, "approve", "tester");
        verify(wfTaskMapper).cancelPendingByInstanceId(601L, "tester");
        verify(wfInstanceMapper).updateWfInstance(instance);
        verify(wfInstanceMapper).insertHistoricByInstanceId(601L);
        verify(wfTaskMapper).insertHistoricByInstanceId(601L);
        verify(wfTaskMapper).deleteByInstanceId(601L);
        verify(wfInstanceMapper).deleteWfInstanceById(601L);
        verify(wfCcService).createCcRecords(eq(601L), eq(null), eq(List.of()), any());
    }
}
```

- [ ] **Step 5: Run the characterization tests and make them green without refactoring**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfProcessServiceImplStartProcessTest,WfProcessServiceImplCompleteTaskTest test
```

Expected: PASS. If either test fails, adjust only the tests so they accurately reflect the current production behavior
before refactoring.

- [ ] **Step 6: Commit the test baseline**

```bash
git add ruoyi-modules/ruoyi-workflow/pom.xml \
  ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplStartProcessTest.java \
  ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplCompleteTaskTest.java

git commit -m "test: add workflow process characterization tests"
```

---

### Task 2: Extract assignee resolution into a dedicated collaborator

**Files:**

- Create: `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfAssigneeResolver.java`
- Modify: `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java`
- Create: `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfAssigneeResolverTest.java`

- [ ] **Step 1: Write the failing resolver tests first**

Create `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfAssigneeResolverTest.java`:

```java
package com.ruoyi.workflow.service.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.workflow.mapper.WfTaskMapper;

@ExtendWith(MockitoExtension.class)
class WfAssigneeResolverTest {

    @Mock
    private WfTaskMapper wfTaskMapper;

    @InjectMocks
    private WfAssigneeResolver resolver;

    @Test
    void testResolveUsesVariableApproversBeforeGraphDefaults() {
        when(wfTaskMapper.selectNodeAssigneeUserIds(10L, "approve", 200L)).thenReturn(List.of(300L, 301L));

        List<Long> result = resolver.resolveAssigneeUserIds(
            10L,
            200L,
            "{\"wfNodeApprovers\":{\"approve\":[300]}}",
            "approve",
            999L,
            List.of(998L, 997L)
        );

        assertThat(result).containsExactly(300L);
    }

    @Test
    void testResolveRejectsApproverOutsideConfiguredCandidates() {
        when(wfTaskMapper.selectNodeAssigneeUserIds(10L, "approve", 200L)).thenReturn(List.of(300L, 301L));

        assertThatThrownBy(() -> resolver.resolveAssigneeUserIds(
            10L,
            200L,
            "{\"wfNodeApprovers\":{\"approve\":[999]}}",
            "approve",
            null,
            List.of()
        )).isInstanceOf(ServiceException.class)
          .hasMessageContaining("Approver user 999 is not in configured candidates for node approve");
    }
}
```

- [ ] **Step 2: Run the resolver tests to verify they fail**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfAssigneeResolverTest test
```

Expected: FAIL with `WfAssigneeResolver` class not found.

- [ ] **Step 3: Implement the resolver class**

Create `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfAssigneeResolver.java`:

```java
package com.ruoyi.workflow.service.support;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.mapper.WfTaskMapper;

@Component
public class WfAssigneeResolver {

    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    private final WfTaskMapper wfTaskMapper;

    public WfAssigneeResolver(WfTaskMapper wfTaskMapper) {
        this.wfTaskMapper = wfTaskMapper;
    }

    public List<Long> resolveAssigneeUserIds(Long defId, Long startUserId, String variablesJson, String taskNodeId,
            Long graphAssignee, List<Long> graphAssignees) {
        List<Long> fromVariables = extractNodeApproverUserIds(variablesJson, taskNodeId);
        if (!fromVariables.isEmpty()) {
            List<Long> allowedFromConfig = extractConfigApproverUserIds(defId, taskNodeId, startUserId);
            if (!allowedFromConfig.isEmpty()) {
                Set<Long> allowed = new LinkedHashSet<>(normalizeLongList(allowedFromConfig));
                for (Long uid : fromVariables) {
                    if (uid != null && !allowed.contains(uid)) {
                        throw new ServiceException(
                                "Approver user " + uid + " is not in configured candidates for node " + taskNodeId);
                    }
                }
            }
            return fromVariables;
        }
        List<Long> fromConfig = extractConfigApproverUserIds(defId, taskNodeId, startUserId);
        if (!fromConfig.isEmpty()) {
            return fromConfig;
        }
        List<Long> fromGraphMulti = normalizeLongList(graphAssignees);
        if (!fromGraphMulti.isEmpty()) {
            return fromGraphMulti;
        }
        if (graphAssignee != null) {
            return Collections.singletonList(graphAssignee);
        }
        return Collections.emptyList();
    }

    List<Long> extractConfigApproverUserIds(Long defId, String taskNodeId, Long startUserId) {
        if (defId == null || StringUtils.isEmpty(taskNodeId)) {
            return Collections.emptyList();
        }
        try {
            List<Long> ids = wfTaskMapper.selectNodeAssigneeUserIds(defId, taskNodeId, startUserId);
            return normalizeLongList(ids);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @SuppressWarnings("unchecked")
    List<Long> extractNodeApproverUserIds(String variablesJson, String taskNodeId) {
        if (StringUtils.isEmpty(variablesJson) || StringUtils.isEmpty(taskNodeId)) {
            return Collections.emptyList();
        }
        try {
            Map<String, Object> root = JSON_MAPPER.readValue(variablesJson, new TypeReference<Map<String, Object>>() {});
            Map<String, Object> approvers = null;
            Object camel = root.get("wfNodeApprovers");
            if (camel instanceof Map) {
                approvers = (Map<String, Object>) camel;
            }
            if (approvers == null) {
                Object snake = root.get("wf_node_approvers");
                if (snake instanceof Map) {
                    approvers = (Map<String, Object>) snake;
                }
            }
            if (approvers == null || approvers.isEmpty()) {
                return Collections.emptyList();
            }
            return objectToLongList(approvers.get(taskNodeId));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    List<Long> normalizeLongList(Collection<Long> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> set = new LinkedHashSet<>();
        for (Long value : values) {
            if (value != null) {
                set.add(value);
            }
        }
        return new ArrayList<>(set);
    }

    static List<Long> objectToLongList(Object raw) {
        if (raw == null) {
            return Collections.emptyList();
        }
        if (raw instanceof Collection<?>) {
            Set<Long> set = new LinkedHashSet<>();
            for (Object item : (Collection<?>) raw) {
                Long value = objectToLong(item);
                if (value != null) {
                    set.add(value);
                }
            }
            return new ArrayList<>(set);
        }
        if (raw instanceof String str) {
            String trimmed = str.trim();
            if (trimmed.isEmpty()) {
                return Collections.emptyList();
            }
            String content = trimmed;
            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                content = trimmed.substring(1, trimmed.length() - 1);
            }
            String[] parts = content.split(",");
            Set<Long> set = new LinkedHashSet<>();
            for (String part : parts) {
                Long value = objectToLong(part);
                if (value != null) {
                    set.add(value);
                }
            }
            return new ArrayList<>(set);
        }
        Long one = objectToLong(raw);
        if (one == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(one);
    }

    static Long objectToLong(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Number number) {
            return number.longValue();
        }
        if (raw instanceof String str) {
            String trimmed = str.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return Long.parseLong(trimmed);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
```

- [ ] **Step 4: Switch `WfProcessServiceImpl` to use the new resolver**

Modify the field list and constructor area in
`ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java` to inject the
support class:

```java
@Autowired
private WfAssigneeResolver wfAssigneeResolver;
```

Replace every call from:

```java
resolveAssigneeUserIds(instance.getDefId(), instance.getStartUserId(), instance.getVariablesJson(), nextNodeId,
        nextTask.getAssigneeUserId(), nextTask.getAssigneeUserIds());
```

To:

```java
wfAssigneeResolver.resolveAssigneeUserIds(instance.getDefId(), instance.getStartUserId(),
        instance.getVariablesJson(), nextNodeId, nextTask.getAssigneeUserId(), nextTask.getAssigneeUserIds());
```

Then delete these private methods from `WfProcessServiceImpl.java` because they now live in the support class:

- `resolveAssigneeUserIds`
- `extractConfigApproverUserIds`
- `extractNodeApproverUserIds`
- `normalizeLongList`
- `objectToLongList`
- `objectToLong`

- [ ] **Step 5: Run the process and resolver tests**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfAssigneeResolverTest,WfProcessServiceImplStartProcessTest,WfProcessServiceImplCompleteTaskTest test
```

Expected: PASS.

- [ ] **Step 6: Commit the resolver extraction**

```bash
git add ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfAssigneeResolver.java \
  ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java \
  ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfAssigneeResolverTest.java

git commit -m "refactor: extract workflow assignee resolver"
```

---

### Task 3: Extract task creation, delegation, and operation audit support

**Files:**

- Create: `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupport.java`
- Modify: `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java`
- Create:
  `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupportTest.java`

- [ ] **Step 1: Write the failing task lifecycle support test**

Create `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupportTest.java`:

```java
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

@ExtendWith(MockitoExtension.class)
class WfTaskLifecycleSupportTest {

    @Mock
    private WfTaskMapper wfTaskMapper;

    @InjectMocks
    private WfTaskLifecycleSupport support;

    @Test
    void testCreatePendingTasksForNodeResolvesDelegateAndRecordsOperation() {
        when(wfTaskMapper.selectActiveDelegateUserId(300L, "leave_flow", any())).thenReturn(500L);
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
            null
        );

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getAssigneeUserId()).isEqualTo(500L);
        assertThat(tasks.get(0).getOriginalAssignee()).isEqualTo(300L);
        verify(wfTaskMapper).insertTaskExt(eq(901L), eq(WfConstants.TASK_OP_DELEGATE_ASSIGN), eq(300L), eq(500L), any(), any());

        ArgumentCaptor<WfTask> taskCaptor = ArgumentCaptor.forClass(WfTask.class);
        verify(wfTaskMapper).insertWfTask(taskCaptor.capture());
        assertThat(taskCaptor.getValue().getTaskType()).isEqualTo(WfConstants.TASK_TYPE_NORMAL);
        assertThat(taskCaptor.getValue().getStatus()).isEqualTo(WfConstants.TASK_PENDING);
    }
}
```

- [ ] **Step 2: Run the task lifecycle test to verify it fails**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfTaskLifecycleSupportTest test
```

Expected: FAIL with `WfTaskLifecycleSupport` class not found.

- [ ] **Step 3: Implement the task lifecycle support class**

Create `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupport.java`:

```java
package com.ruoyi.workflow.service.support;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfNodeSpec;
import com.ruoyi.workflow.mapper.WfTaskMapper;

@Component
public class WfTaskLifecycleSupport {

    private final WfTaskMapper wfTaskMapper;

    public WfTaskLifecycleSupport(WfTaskMapper wfTaskMapper) {
        this.wfTaskMapper = wfTaskMapper;
    }

    public List<WfTask> createPendingTasksForNode(Long instanceId, String nodeId, String nodeName,
            List<Long> assigneeIds, String defKey, Date now, String createBy, String taskType, Long parentTaskId) {
        if (assigneeIds == null || assigneeIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<WfTask> createdTasks = new ArrayList<>();
        String normalizedTaskType = StringUtils.isEmpty(taskType) ? WfConstants.TASK_TYPE_NORMAL : taskType;
        for (Long uid : assigneeIds) {
            if (uid == null) {
                continue;
            }
            Long actualAssignee = resolveDelegatedAssignee(uid, defKey, now);
            WfTask task = new WfTask();
            task.setInstanceId(instanceId);
            task.setNodeId(nodeId);
            task.setNodeName(nodeName);
            task.setAssigneeUserId(actualAssignee);
            task.setStatus(WfConstants.TASK_PENDING);
            task.setTaskType(normalizedTaskType);
            task.setParentTaskId(parentTaskId);
            if (!actualAssignee.equals(uid)) {
                task.setOriginalAssignee(uid);
            }
            task.setCreateBy(createBy);
            task.setCreateTime(now);
            wfTaskMapper.insertWfTask(task);
            if (!actualAssignee.equals(uid)) {
                recordTaskOperation(task.getTaskId(), WfConstants.TASK_OP_DELEGATE_ASSIGN, uid, actualAssignee,
                        "委托代办: user#" + uid + " -> user#" + actualAssignee, now);
            }
            createdTasks.add(task);
        }
        return createdTasks;
    }

    public Long resolveDelegatedAssignee(Long assigneeUserId, String defKey, Date now) {
        if (assigneeUserId == null) {
            return null;
        }
        Long delegateUserId = wfTaskMapper.selectActiveDelegateUserId(assigneeUserId, defKey, now);
        if (delegateUserId == null || delegateUserId.equals(assigneeUserId)) {
            return assigneeUserId;
        }
        return delegateUserId;
    }

    public void recordTaskOperation(Long taskId, String operation, Long fromUser, Long toUser, String comment,
            Date createTime) {
        if (taskId == null || StringUtils.isEmpty(operation)) {
            return;
        }
        String normalizedComment = StringUtils.substring(StringUtils.trimToEmpty(comment), 0, 500);
        wfTaskMapper.insertTaskExt(taskId, operation, fromUser, toUser, normalizedComment, createTime);
    }

    public void ensureReturnTargetBeforeCurrent(WfGraphDefinition graph, String targetNodeId, String currentNodeId) {
        Map<String, Integer> orderMap = taskNodeOrder(graph);
        Integer targetOrder = orderMap.get(targetNodeId);
        Integer currentOrder = orderMap.get(currentNodeId);
        if (targetOrder == null || currentOrder == null) {
            throw new ServiceException("Invalid return target node");
        }
        if (targetOrder >= currentOrder) {
            throw new ServiceException("Return target must be an earlier node");
        }
    }

    public Map<String, Integer> taskNodeOrder(WfGraphDefinition graph) {
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        String nodeId = graph.getStartNode();
        int guard = 0;
        int taskOrder = 0;
        while (nodeId != null && guard++ < 512) {
            WfNodeSpec node = graph.getNodes().get(nodeId);
            if (node == null) {
                break;
            }
            if ("task".equalsIgnoreCase(node.getType())) {
                map.put(nodeId, ++taskOrder);
            }
            if ("end".equalsIgnoreCase(node.getType())) {
                break;
            }
            nodeId = node.getNext();
        }
        return map;
    }

    public boolean isAllSignMode(WfNodeSpec node) {
        if (node == null) {
            return true;
        }
        String signType = node.getSignType();
        if (StringUtils.isEmpty(signType)) {
            return true;
        }
        return !"any".equalsIgnoreCase(signType.trim());
    }
}
```

- [ ] **Step 4: Replace duplicated private helpers in `WfProcessServiceImpl`**

Inject the support class into `WfProcessServiceImpl.java`:

```java
@Autowired
private WfTaskLifecycleSupport wfTaskLifecycleSupport;
```

Replace calls like:

```java
List<WfTask> recheckTasks = createPendingTasksForNode(instance.getInstanceId(), targetNodeId,
        targetNode.getName(), targetAssignees, instance.getDefKey(), now, username,
        WfConstants.TASK_TYPE_RECHECK, task.getTaskId());
```

With:

```java
List<WfTask> recheckTasks = wfTaskLifecycleSupport.createPendingTasksForNode(instance.getInstanceId(),
        targetNodeId, targetNode.getName(), targetAssignees, instance.getDefKey(), now, username,
        WfConstants.TASK_TYPE_RECHECK, task.getTaskId());
```

Replace calls to:

- `resolveDelegatedAssignee(...)`
- `recordTaskOperation(...)`
- `ensureReturnTargetBeforeCurrent(...)`
- `taskNodeOrder(...)`
- `isAllSignMode(...)`

with `wfTaskLifecycleSupport.*` equivalents, then delete those private methods from `WfProcessServiceImpl.java`.

- [ ] **Step 5: Run the lifecycle support and process tests**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfTaskLifecycleSupportTest,WfProcessServiceImplStartProcessTest,WfProcessServiceImplCompleteTaskTest test
```

Expected: PASS.

- [ ] **Step 6: Commit the task lifecycle extraction**

```bash
git add ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupport.java \
  ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java \
  ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfTaskLifecycleSupportTest.java

git commit -m "refactor: extract workflow task lifecycle support"
```

---

### Task 4: Extract terminal instance handling and CC creation

**Files:**

- Create:
  `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupport.java`
- Modify: `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java`
- Modify: `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfInstanceQueryServiceImpl.java`
- Create:
  `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupportTest.java`

- [ ] **Step 1: Write the failing instance lifecycle test**

Create
`ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupportTest.java`:

```java
package com.ruoyi.workflow.service.support;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfCcService;

@ExtendWith(MockitoExtension.class)
class WfInstanceLifecycleSupportTest {

    @Mock
    private WfInstanceMapper wfInstanceMapper;
    @Mock
    private WfTaskMapper wfTaskMapper;
    @Mock
    private IWfCcService wfCcService;

    @InjectMocks
    private WfInstanceLifecycleSupport support;

    @Test
    void testArchiveTerminalInstanceCopiesHistoryAndClearsRuntimeData() {
        WfInstance instance = new WfInstance();
        instance.setInstanceId(601L);
        instance.setStatus(WfConstants.INSTANCE_APPROVED);

        support.archiveAndClearTerminalInstance(instance);

        verify(wfInstanceMapper).insertHistoricByInstanceId(601L);
        verify(wfTaskMapper).insertHistoricByInstanceId(601L);
        verify(wfTaskMapper).deleteByInstanceId(601L);
        verify(wfInstanceMapper).deleteWfInstanceById(601L);
    }

    @Test
    void testCreateEndCcRecordsUsesEmptyListWhenNoConfig() {
        support.createEndCcRecords(601L, "{}", new java.util.Date());
        verify(wfCcService).createCcRecords(eq(601L), eq(null), eq(java.util.List.of()), any());
    }
}
```

- [ ] **Step 2: Run the instance lifecycle test to verify it fails**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfInstanceLifecycleSupportTest test
```

Expected: FAIL with `WfInstanceLifecycleSupport` class not found.

- [ ] **Step 3: Implement the lifecycle support class**

Create `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupport.java`:

```java
package com.ruoyi.workflow.service.support;

import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Component;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfCcService;
import com.ruoyi.workflow.utils.WfCcUtils;

@Component
public class WfInstanceLifecycleSupport {

    private final WfInstanceMapper wfInstanceMapper;
    private final WfTaskMapper wfTaskMapper;
    private final IWfCcService wfCcService;

    public WfInstanceLifecycleSupport(WfInstanceMapper wfInstanceMapper, WfTaskMapper wfTaskMapper,
            IWfCcService wfCcService) {
        this.wfInstanceMapper = wfInstanceMapper;
        this.wfTaskMapper = wfTaskMapper;
        this.wfCcService = wfCcService;
    }

    public void createNodeCcRecords(Long instanceId, String nodeId, String variablesJson, Date now) {
        List<Long> ccUserIds = WfCcUtils.extractNodeCcUserIds(variablesJson, nodeId);
        wfCcService.createCcRecords(instanceId, nodeId, ccUserIds, now);
    }

    public void createEndCcRecords(Long instanceId, String variablesJson, Date now) {
        List<Long> ccUserIds = WfCcUtils.extractEndCcUserIds(variablesJson);
        wfCcService.createCcRecords(instanceId, null, ccUserIds, now);
    }

    public void archiveAndClearTerminalInstance(WfInstance instance) {
        if (instance == null || instance.getInstanceId() == null) {
            return;
        }
        if (WfConstants.INSTANCE_RUNNING.equals(instance.getStatus())) {
            return;
        }
        wfInstanceMapper.insertHistoricByInstanceId(instance.getInstanceId());
        wfTaskMapper.insertHistoricByInstanceId(instance.getInstanceId());
        wfTaskMapper.deleteByInstanceId(instance.getInstanceId());
        wfInstanceMapper.deleteWfInstanceById(instance.getInstanceId());
    }

    public void archiveAndClearCancelledInstance(WfInstance instance) {
        if (instance == null || instance.getInstanceId() == null) {
            return;
        }
        if (!WfConstants.INSTANCE_CANCELLED.equals(instance.getStatus())) {
            return;
        }
        wfInstanceMapper.insertHistoricByInstanceId(instance.getInstanceId());
        wfTaskMapper.insertHistoricByInstanceId(instance.getInstanceId());
        wfTaskMapper.deleteByInstanceId(instance.getInstanceId());
        wfInstanceMapper.deleteWfInstanceById(instance.getInstanceId());
    }
}
```

- [ ] **Step 4: Rewire both services to use the new lifecycle support**

In `WfProcessServiceImpl.java`, inject:

```java
@Autowired
private WfInstanceLifecycleSupport wfInstanceLifecycleSupport;
```

Replace:

```java
createNodeCcRecords(instance.getInstanceId(), nextNodeId, instance.getVariablesJson(), now);
createEndCcRecords(instance.getInstanceId(), instance.getVariablesJson(), now);
archiveAndClearTerminalInstance(instance);
```

With:

```java
wfInstanceLifecycleSupport.createNodeCcRecords(instance.getInstanceId(), nextNodeId, instance.getVariablesJson(), now);
wfInstanceLifecycleSupport.createEndCcRecords(instance.getInstanceId(), instance.getVariablesJson(), now);
wfInstanceLifecycleSupport.archiveAndClearTerminalInstance(instance);
```

In `WfInstanceQueryServiceImpl.java`, inject the same support class and replace:

- `createEndCcRecords(instance)`
- `archiveAndClearCancelledInstance(instance)`

with:

```java
wfInstanceLifecycleSupport.createEndCcRecords(instance.getInstanceId(), instance.getVariablesJson(), DateUtils.getNowDate());
wfInstanceLifecycleSupport.archiveAndClearCancelledInstance(instance);
```

Then delete the duplicated private helper methods from both service classes.

- [ ] **Step 5: Run the lifecycle and process tests**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfInstanceLifecycleSupportTest,WfProcessServiceImplStartProcessTest,WfProcessServiceImplCompleteTaskTest test
```

Expected: PASS.

- [ ] **Step 6: Commit the instance lifecycle extraction**

```bash
git add ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupport.java \
  ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java \
  ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfInstanceQueryServiceImpl.java \
  ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/support/WfInstanceLifecycleSupportTest.java

git commit -m "refactor: extract workflow instance lifecycle support"
```

---

### Task 5: Shrink `WfProcessServiceImpl` into an orchestration façade

**Files:**

- Modify: `ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java`
- Modify:
  `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplStartProcessTest.java`
- Modify:
  `ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplCompleteTaskTest.java`

- [ ] **Step 1: Update the tests to inject the new collaborators explicitly**

Change both existing test classes from `@InjectMocks` to explicit construction so the façade dependencies stay visible:

```java
private WfProcessServiceImpl service;

@BeforeEach
void setUp() {
    service = new WfProcessServiceImpl();
    ReflectionTestUtils.setField(service, "wfDefinitionMapper", wfDefinitionMapper);
    ReflectionTestUtils.setField(service, "wfInstanceMapper", wfInstanceMapper);
    ReflectionTestUtils.setField(service, "wfTaskMapper", wfTaskMapper);
    ReflectionTestUtils.setField(service, "wfCcService", wfCcService);
    ReflectionTestUtils.setField(service, "wfAssigneeResolver", wfAssigneeResolver);
    ReflectionTestUtils.setField(service, "wfTaskLifecycleSupport", wfTaskLifecycleSupport);
    ReflectionTestUtils.setField(service, "wfInstanceLifecycleSupport", wfInstanceLifecycleSupport);
}
```

- [ ] **Step 2: Remove the now-dead private helper region from `WfProcessServiceImpl.java`**

After Tasks 2-4, the only private methods that should remain in `WfProcessServiceImpl.java` are the ones that are still
purely orchestration-specific:

```java
private WfTask requirePendingTaskForAssignee(Long taskId, Long userId, String noPermMsg) { ... }
private boolean duplicateCompleteAllowsReturn(WfCompleteTaskDTO dto, WfTask snap, Long userId) { ... }
private boolean duplicateCompleteAllowsReturnFromAny(WfCompleteTaskDTO dto, Long taskId, Long userId) { ... }
private void handleCompleteTaskCasLostRace(Long taskId, Long userId) { ... }
```

Delete the extracted helpers and keep the class focused on:

- loading current state
- delegating to support classes
- updating process-level status
- enforcing transaction boundaries

- [ ] **Step 3: Make collaborator calls obvious in the happy path**

Refactor the middle of `completeTask(...)` to look like this:

```java
WfNodeSpec nextTask = WfGraphEngine.requireTaskNode(graph, nextNodeId);
List<Long> nextAssigneeIds = wfAssigneeResolver.resolveAssigneeUserIds(instance.getDefId(),
        instance.getStartUserId(), instance.getVariablesJson(), nextNodeId,
        nextTask.getAssigneeUserId(), nextTask.getAssigneeUserIds());
if (nextAssigneeIds.isEmpty()) {
    throw new ServiceException("Task node has no assigneeUserId: " + nextNodeId);
}
instance.setCurrentNodeId(nextNodeId);
instance.setCurrentNodeName(nextTask.getName());
instance.setUpdateBy(username);
instance.setUpdateTime(now);
wfInstanceMapper.updateWfInstance(instance);
wfTaskLifecycleSupport.createPendingTasksForNode(instance.getInstanceId(), nextNodeId, nextTask.getName(),
        nextAssigneeIds, instance.getDefKey(), now, username, WfConstants.TASK_TYPE_NORMAL, null);
wfInstanceLifecycleSupport.createNodeCcRecords(instance.getInstanceId(), nextNodeId, instance.getVariablesJson(), now);
```

- [ ] **Step 4: Run the full workflow module tests for this plan slice**

Run:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am test
```

Expected: PASS with the new unit tests; if the module contains no other tests, Maven should report the four new test
classes passing.

- [ ] **Step 5: Commit the façade cleanup**

```bash
git add ruoyi-modules/ruoyi-workflow/src/main/java/com/ruoyi/workflow/service/impl/WfProcessServiceImpl.java \
  ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplStartProcessTest.java \
  ruoyi-modules/ruoyi-workflow/src/test/java/com/ruoyi/workflow/service/impl/WfProcessServiceImplCompleteTaskTest.java

git commit -m "refactor: slim workflow process service façade"
```

---

## Verification checklist

Run these commands in order after finishing all tasks:

```bash
mvn -pl ruoyi-modules/ruoyi-workflow -am -Dtest=WfProcessServiceImplStartProcessTest,WfProcessServiceImplCompleteTaskTest,WfAssigneeResolverTest,WfTaskLifecycleSupportTest,WfInstanceLifecycleSupportTest test
mvn -pl ruoyi-modules/ruoyi-workflow -am test
```

Expected results:

- all new tests pass
- `WfProcessServiceImpl` no longer contains审批人解析、任务创建/委托审计、实例终态归档/抄送的大段私有实现
- `WfInstanceQueryServiceImpl` 不再重复维护撤销归档和结束抄送逻辑

## Follow-up plans (do not implement in this plan)

- `WfDefinitionServiceImpl` 拆分与事务边界补强
- `WfTaskMapper.xml` / `WfInstanceMapper.xml` 运行态与历史态查询收敛
- 数据级权限校验补强
- BPMN 化演进计划
