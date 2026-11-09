# ruoyi-workflow 全量修复计划（P0×2 + P1×5 + P2×8 + P3×4）

范围：报告中全部 19 项问题。改动集中在 `ruoyi-modules/ruoyi-workflow`、`ruoyi-api/ruoyi-api-workflow`、
`ruoyi-common/ruoyi-common-security`（向后兼容的小改动）+ 新增迁移 SQL 与运维清单文档。全程不改动现有功能语义（LINEAR
轨道行为保持），新增能力均有开关或默认值。

## W1【P0-1】移除启动锁行机制，靠 uk_business 互斥

- `WfLinearProcessEngine.startProcess`、`WfFlowableProcessEngine.startProcess`：删除 `insertRunningBusinessLock` try/catch
  与 `unlockBusinessIfNoRunning` 调用；`insertWfInstance` 包 try/catch `DuplicateKeyException` →
  `ServiceException("A running instance already exists for this business key")`。
- `WfInstanceMapper.java/.xml`：删除两个锁行 statement。
- 新增 `WfSchemaValidator`（ApplicationRunner）：启动时用 DatabaseMetaData 校验 `wf_instance.uk_business` 等关键唯一索引存在，缺失则
  fail-fast 并提示执行迁移 SQL（防止线上库无索引时防重静默失效）。
- 更新 `WfProcessServiceImplStartProcessTest`（删锁行断言），新增 DuplicateKeyException→业务异常用例。

## W2【P0-2】撤回按引擎路由

- `WfProcessEngine` 接口新增 `cancelInstance(WfInstance, String username, String reason)`。
- LINEAR 实现：置 CANCELLED → cancelPendingByInstanceId → updateWfInstance → createEndCcRecords →
  archiveAndClearCancelledInstance。
- BPMN 实现：同上，但先 `runtimeService.deleteProcessInstance(engineInstanceId, reason)`。
- `WfInstanceQueryServiceImpl.cancelByStarter`：validateCancelable 后
  `wfEngineRouter.requireForInstance(instance).cancelInstance(...)`。

## W3【P1-3】委托管理属主校验

- `IWfUserDelegateService` 四个写方法签名增加 `Long userId`。
- `WfUserDelegateServiceImpl`：非 admin（`SecurityUtils.isAdmin(userId)`）时 insert 强制 `delegatorId=userId`
  ；update/updateEnabled/delete 逐条校验 `db.delegatorId==userId or admin`，否则抛 ServiceException。
- `WfUserDelegateController`：list 强制 `query.setDelegatorId(userId)`（admin 不限）；getInfo 增加属主校验；delete 传当前用户。
- 新增属主校验单元测试。

## W4【P1-4】内部接口加固

- `WfInstanceController.startInner` 加 `@Hidden`（io.swagger），不再出现在 API 文档。
- `ruoyi-common-security`：`InnerAuthAspect` 支持可选共享密钥（配置项 `security.inner.secret` 非空时额外校验请求头
  `X-Inner-Secret`）；`FeignRequestInterceptor` 配置非空时自动附带该头。 **默认空=行为完全不变**，对其他微服务向后兼容。

## W5【P1-5】转让/退回/镜像取消 CAS 化

- `WfTaskMapper` 新增条件更新：transfer 用 `updateWfTaskTransferIfPending(taskId, expectAssigneeUserId, ...)`（WHERE
  task_id+assignee+status='0'）；returnTask 复用现有 `updateWfTaskFinishIfPending`（TASK_RETURNED）；镜像取消新增
  `cancelPendingByEngineTaskIdIfPending(engineTaskId, ...)`。
- LINEAR/BPMN 的 `transferTask`/`returnTask`、`WfFlowableTaskMirror.syncOpenTasks` 取消分支改用条件更新，返回 0 抛
  `ServiceException("任务状态已变化，请刷新后重试")`。
- 新增 CAS 失败路径测试。

## W6【P1-6】CC 列表/操作历史 SQL 两步化

- `WfCcMapper.xml`：拆为 `selectMyCcPage`（仅 wf_cc 单表 + 过滤；instanceTitle/businessType 条件用 EXISTS，仅搜索时才触达
  union）+ `selectCcDisplayByCcIds`（按当页 cc_id 集合回表 join 展示字段）。`WfCcServiceImpl.selectMyCcList` 内部
  startPage→两步组装；`WfCcController.myList` 去掉 startPage。
- `WfTaskMapper.xml selectInstanceTaskOperationHistory`：instance_id 谓词下推进 union 两分支。

## W7【P2-8/P2-15】会签竞态与加签并发串行化

- `WfInstanceMapper` 新增 `lockWfInstanceById`（`select ... for update`）。
- 两引擎 `completeTask`（CAS 后、count 前）与 `addSignTask`（检查前）先锁实例行，使"最后完成者"判定与加签 check-then-insert
  串行化。

## W8【P1-7】businessKey 必填

- `WfStartProcessBody.businessKey`、`WfStartProcessDTO.businessKey` 加 `@NotBlank`；引擎内 UUID 兜底逻辑保留（不可达的防御代码）。

## W9【P2-9】实例读取参与人校验

- `WfTaskMapper` 新增 `countTaskParticipation(instanceId, userId)`（union 运行/历史任务 assignee）+ `WfCcMapper` 新增
  `countCcByInstanceAndUser`。
- `WfInstanceQueryServiceImpl` 新增 `checkInstanceViewer(instanceId, userId)`：admin / 发起人 / 任务参与者 / 抄送人放行，否则抛错；
  `getInfo`、`instanceHistory`、`instanceOperationHistory` 三个端点接入。

## W10【P2-10】双引擎语义对齐

- BPMN 重复完成幂等：completeTask 前置"已完成同向重复提交静默返回"（复用 LINEAR 的判定逻辑，抽到 `WfTaskLifecycleSupport`）。
- BPMN 或签：`WfFlowableBpmnSupport` 解析 userTask `<documentation>` 约定 `signType=any`（默认 all 不变）；completeTask
  restPending>0 且 any 时取消同节点其余 pending 镜像任务后继续推进。
- BPMN 首节点多审批人：维持取第一个，startProcess 时多人 log.warn + docs 明示（Flowable 建模差异，不改行为）。

## W11【P2-11/P2-12】索引与定义版本唯一约束

- 新增 `sql/ry_workflow_fix_20260930.sql`：wf_task 删 `idx_node_status`、增
  `idx_instance_node_status(instance_id,node_id,status)`、
  `idx_assignee_status_finish(assignee_user_id,status,finish_time)`；wf_definition 增
  `uk_def_key_version(def_key,version)`（附查重语句）；附 sys_menu 新增 `workflow:definition:publish` 权限码的 SQL
  模板（注释态，需按实际菜单 ID 调整）。
- `WfDefinitionServiceImpl.insertWfDefinition/createDraftVersion`：insert 捕获 DuplicateKeyException →
  ServiceException；publish/archive/draftVersion 的 controller 注解预留 `workflow:definition:publish` 说明（默认仍挂
  edit，待菜单 SQL 执行后切换）。

## W12【P2-13】终态回调加固

- `WfInstanceTerminalEventListener` 回调方法加 `@Async`；`RedisPubSubWfInstanceTerminalCallback` catch 范围扩为 Exception
  并记录。
- 新增 `WfJsonUtils`（静态 ObjectMapper：注册 JavaTimeModule、日期格式 yyyy-MM-dd HH:mm:ss），统一替换
  callback/WfCcUtils/WfAssigneeResolver/WfDefinitionServiceImpl 中 4 处裸 ObjectMapper；WfCcUtils 手写 substring/split
  数组解析改用 Jackson，`RuntimeException` → `ServiceException`。

## W13【P2-14】配置收紧

- `bootstrap.yml`：`flowable.database-schema-update: false`。
- nacos 侧弱口令/网关白名单/Druid 监控台不在仓库内：新增 `docs/workflow-ops-checklist.md` 列明需在 nacos 控制台执行的变更（含迁移
  SQL 执行顺序、孤儿 ACT_RU 排查语句）。

## W14【P3-16】测试补强

- 更新受影响测试（StartProcessTest、Flowable 集成测试中 mock 的 mapper 方法）。
- 新增：委托属主校验、transfer/return CAS 失败、cancelInstance 双引擎（LINEAR mock + BPMN in-mem H2）、P0-1 异常路径、schema
  validator 单测。
- 不引入 Testcontainers（避免 Docker 环境依赖）；真实 DB 回归写入 ops-checklist。

## W15【P3-17】分页修正

- `myList`/`doneList`：controller 去 startPage，service 内 PageHelper（固定排序）；limit 计算
  clamp（pageSize≤200、pageNum≤10000）；CC 列表分页随 W6 移入 service。

## W16【P3-18】规范清理

- `RuoYiWorkflowApplication` System.out→log；`logback.xml` 合并单 root、file_info 改 ThresholdFilter（WARN 落盘）、pattern
  补年月日、加 maxFileSize/totalSizeCap。
- 审批动作补 `@Log`：complete/transfer/return/addSign/cancel/publish/archive/draftVersion/changeEnabled。
- `WfConstants` 增加 enabled 常量替换魔法串（随 P0-1 移除 '9'）；`RemoteWorkflowFallbackFactory` 改 `log.error(msg, cause)`
  ；修复 domain 乱码注释；pom 移除未使用的 `ruoyi-common-datascope` 与冗余 `mockito-junit-jupiter`。

## W17【P3-19】耦合与异常

- `WfProcessServiceImpl.completeTask`：运行表查不到任务时先查历史任务→实例→`requireForInstance` 路由，无法判定才 LINEAR
  兜底（替代硬编码）。
- `WfAssigneeResolver.extractConfigApproverUserIds`：去掉宽泛 catch (Exception)→空列表，DB 异常上抛为
  ServiceException（fail-fast，避免故障被伪装成"无配置"）。
- 更新 `docs/BPMN_ENGINE_EVALUATION.md`：修正失效引用、补充"发起人 wfNodeApprovers 可为未配置节点指定审批人"的语义说明与
  BPMN signType 约定。

## 执行顺序与验证

1. W1→W2→W7→W5（核心正确性）→ W3/W4/W8/W9（安全）→ W6/W10/W11/W12 → W13-W17（配置/测试/规范）。
2. 每完成一组跑 `mvn -pl ruoyi-modules/ruoyi-workflow -am compile`；全部完成后
   `mvn -pl ruoyi-modules/ruoyi-workflow test` + 根目录 `mvn compile`（common-security 改动影响全仓库，需整体编译验证）。
3. 交付物：代码修改 + `sql/ry_workflow_fix_20260930.sql` + `docs/workflow-ops-checklist.md`，最后汇总修复清单（问题→改动→文件）。

## 风险声明

- W1 依赖 `uk_business` 唯一索引存在，迁移 SQL 必须在上线时执行（ops-checklist 第一条）；W13 将 schema-update 改 false
  后新环境需先手工建表（Flowable 表已有则无影响）。
- W4 触及公共安全模块，默认关闭不影响现有服务；W10 的 BPMN 或签依赖 documentation 约定，旧定义默认 all-sign 行为不变。
- publish 独立权限码需 DB 菜单数据配合，本次仅提供 SQL 模板。