# ruoyi-workflow 修复上线运维清单（2026-09-30）

> 本次代码修复的配套上线动作。 **第 1 项必须执行**，否则防重/归档幂等会静默失效或服务拒绝启动。

## 1. 数据库迁移（必须，先于服务启动）

执行 `sql/ry_workflow_fix_20260930.sql`。脚本已改为**幂等**，可重复执行
（历史库若已跑过 2026-09-30 的首次修复，再跑一次会自动跳过已有索引）。

内容含：

1. `wf_task` 索引修复：删除建错列的 `idx_node_status(node_name,status)`，新增
   `idx_instance_node_status(instance_id,node_id,status)` 与
   `idx_assignee_status_finish(assignee_user_id,status,finish_time)`。
2. `wf_definition` 新增 `uk_def_key_version(def_key,version)` 唯一约束（先查重）。
3. `wf_instance` 新增 `uk_business(business_type,business_key)` 唯一约束（先查重）。
4. `wf_task` 新增 `uk_engine_task(engine_task_id)` 唯一约束（先查重非 NULL 重复）。

**启动校验器 `WfSchemaValidator` 强制要求 5 个唯一索引，缺失任一则服务拒绝启动：**

| 表 | 索引 | 本脚本是否创建 |
| --- | --- | --- |
| `wf_instance` | `uk_business(business_type,business_key)` | 是（第 3 步） |
| `wf_task` | `uk_engine_task(engine_task_id)` | 是（第 4 步） |
| `wf_definition` | `uk_def_key_version(def_key,version)` | 是（第 2 步） |
| `wf_historic_instance` | `uk_instance_id` | 否，见下 |
| `wf_historic_task` | `uk_task_id` | 否，见下 |

后两个归档表索引仅全量初始化脚本 `sql/20260922/ry-cloud.sql` 建立。老库升级若校验报
`wf_historic_instance.uk_instance_id` / `wf_historic_task.uk_task_id` 缺失，需手工补：
```sql
ALTER TABLE wf_historic_instance ADD UNIQUE INDEX `uk_instance_id` (`instance_id`);
ALTER TABLE wf_historic_task     ADD UNIQUE INDEX `uk_task_id` (`task_id`);
```
补齐前先查重：`SELECT instance_id, count(1) FROM wf_historic_instance GROUP BY instance_id HAVING count(1) > 1;`

历史上执行过旧版"锁行"机制的库（`status='9'` 且 `engine_instance_id=''` 的残留行）需先清理，
否则 `uk_business` 查重/加索引会失败。当前代码已不再使用锁行方案：
```sql
DELETE FROM wf_instance WHERE engine_instance_id = '' AND def_id = 0 AND status = '9';
```

验证：脚本执行后启动 workflow，日志应出现 `Workflow schema validation passed`。
若出现 `Workflow recommended indexes are missing` 告警，说明第 1 步的
`idx_instance_node_status` / `idx_assignee_status_finish` 未生效，需重跑脚本。

## 2. nacos 配置整改（nacos 控制台操作，不在仓库内）

- **弱口令**：`ruoyi-workflow-dev.yml` / `application-dev.yml` 中 MySQL `root/root`、
  Druid 监控台 `ruoyi/123456`、ES `elastic/elastic` 全部改为强口令。
- **Druid 监控台**：生产环境 `druid.stat-view-servlet.enabled` 置为 `false`（或限制访问 IP）。
- **网关白名单**：`ruoyi-gateway-dev.yml` 的 `security.ignore.whites` 中移除 `/*/v3/api-docs`
  （或改为仅内网可访问），否则未登录可拉取全量 API 文档。
- **内部共享密钥（推荐）**：所有微服务的 nacos 配置统一增加
  ```yaml
  security:
    inner:
      secret: <强随机密钥>
  ```
  配置后 `@InnerAuth` 接口要求请求头 `X-Inner-Secret` 匹配，Feign 调用自动携带。
  未配置时行为与原来一致（仅校验 from-source 头）。
- **网络隔离**：限制各服务端口（如 workflow 9205）仅集群内网可达，防直连伪造内部头。

## 3. BPMN 定义或签约定（使用 BPMN 引擎时）

节点需要"或签"（任一审批人通过即推进）时，在该 userTask 的 `<documentation>` 中写：
`signType=any`，例：

```xml
<userTask id="approve" name="审批" flowable:assignee="${assigneeUserId}">
  <documentation>signType=any</documentation>
</userTask>
```

未声明默认全会签。注意 BPMN 首节点仅支持单经办人（flowable:assignee 建模），
多审批人只取第一个，启动时会打 WARN 日志。

## 4. 回归验证建议（真实库）

当前模块自动化测试均为 Mockito 级 + Flowable 内存引擎，wf_ 表 SQL 无 DB 层验证，
上线前建议手工回归：

1. 启动流程 → 同 businessKey 并发双击启动（应仅成功一次，第二次提示业务错误）。
2. 会签节点两人同时审批（应正确推进，不卡单）。
3. 转办/退回与完成并发（后到者应收到"任务状态已变化"提示）。
4. BPMN 实例发起人撤回后，检查 `ACT_RU_EXECUTION` 无残留记录。
5. 抄送列表/操作历史在数据量较大时执行计划确认走索引（不再全表 union 聚合）。

## 5. 已知遗留事项（后续迭代）

- 终态通知仍为 Redis Pub/Sub（无 ACK、无持久化），不可丢场景应迁移 Redis Stream/本地消息表。
- 读取端点已加"参与人可见性"校验；如需更细的数据权限（按部门/角色）需另行设计。
- wf_ 表无 DB 层自动化测试（Testcontainers），建议纳入下阶段工程化。
- `workflow:definition:publish` 独立权限码需按迁移 SQL 第 5 节配置菜单后生效。
