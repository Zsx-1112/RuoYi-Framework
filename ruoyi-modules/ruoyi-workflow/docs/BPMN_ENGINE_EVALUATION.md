# BPMN engine evaluation (when linear JSON is not enough)

Current `WfGraphEngine` supports a **single linear chain**: `start -> task -> ... -> end`.

Consider embedding **Flowable**, **Camunda BPM**, or **Activiti** when you need:

- Parallel branches (multiple approvers in parallel, join gateways)
- Conditional gateways driven by business variables
- Call activities / subprocesses
- BPMN 2.0 interoperability with external modelers
- Long-running compensation / event subprocesses

## Implemented dual-engine baseline (2026-05, updated 2026-09)

- `wf_definition.engine_type`: `LINEAR` (default) or `BPMN`
- `wf_instance.engine_instance_id`: Flowable `processInstanceId` when `BPMN`
- `wf_task.engine_task_id`: mirrored Flowable task id for todo API compatibility
- Routing: `WfProcessServiceImpl` -> `WfEngineRouter` -> `WfLinearProcessEngine` / `WfFlowableProcessEngine`
- DDL: `wf_` tables and seed data live in `sql/20260922/ry-cloud.sql`; index/unique fixes in
  `sql/ry_workflow_fix_20260930.sql`
- Flowable: `flowable-spring-boot-starter-process` 7.2.0, config in this module's `bootstrap.yml`
  (`database-schema-update` should stay `false` in production)

## Engine semantic contract (LINEAR vs BPMN)

Both engines share the same API facade and are expected to behave consistently:

| 行为                     | LINEAR                                                          | BPMN                                                          |
|--------------------------|-----------------------------------------------------------------|---------------------------------------------------------------|
| 或签（任一人通过即推进） | 节点 `signType: "any"`                                          | userTask `<documentation>` 约定 `signType=any`（默认全会签）  |
| 重复完成同向提交         | 幂等静默返回                                                    | 幂等静默返回（已对齐）                                        |
| 首节点多审批人           | 一人一任务                                                      | 仅取第一个（`flowable:assignee` 单经办人建模），启动时打 WARN |
| 发起人撤回               | `cancelInstance` 归档镜像表                                     | `cancelInstance` 先删 Flowable 运行时再归档（避免孤儿流程）   |
| 任务 CAS                 | `updateWfTaskFinishIfPending` / `updateWfTaskTransferIfPending` | 同左（镜像表），Flowable 侧另有自身乐观锁                     |

注意：LINEAR 轨道没有表达式求值，条件分支仅存在于 BPMN 轨道（Flowable JUEL）。
发起人可通过 `variablesJson.wfNodeApprovers` 为 **未配置 `wf_node_assignee` 的节点**指定审批人
（配置了候选集时仍会校验），该语义为"发起时自选审批人"的设计约定。

## Migration outline

1. Keep `wf_instance.business_key` / business tables as system of record.
2. Store engine-specific `process_instance_id` in `wf_instance.engine_instance_id`.
3. Migrate published definitions from JSON graph to BPMN XML in phases (per `def_key`).
4. Dual-run: route new definitions to BPMN, keep historic linear instances read-only in historic tables.

## BPMN pilot checklist

1. Ensure Flowable `ACT_*` tables exist (created on first Flowable startup when
   `database-schema-update: true`; production should pre-create them manually).
2. Create definition with `engine_type=BPMN`, `content` = BPMN XML (`process id` must match `def_key`).
3. Publish definition (deploys to Flowable).
4. Start instance via existing `/instance/start` API; tasks appear in `/task/todoList` via `wf_task` mirror.
5. Transfer / return / add-sign on BPMN instances: supported; add-sign tasks are mirror-only (`engine_task_id` empty)
   and cannot transfer/initiate return.

Sample BPMN: `src/test/resources/bpmn/leave_flow.bpmn20.xml`
