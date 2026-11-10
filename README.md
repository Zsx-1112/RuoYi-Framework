<h1 align="center">AI 教育管理平台</h1>
<p align="center">
  <img src="https://img.shields.io/badge/JDK-17-blue.svg" alt="JDK 17">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.11-brightgreen.svg" alt="Spring Boot 3.5.11">
  <img src="https://img.shields.io/badge/Spring%20Cloud-2025.0.1-brightgreen.svg" alt="Spring Cloud 2025.0.1">
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="MIT License">
</p>
<p align="center">
  面向教育机构的分布式管理平台，覆盖课程排期、班级考勤、课时消耗、订单支付、作业批改、AI 出题、家校沟通、预警与看板，并提供可复用的流程审批能力。
</p>

---

## 目录

- [一、项目简介](#一项目简介)
- [二、功能特性](#二功能特性)
- [三、技术栈](#三技术栈)
- [四、仓库结构](#四仓库结构)
- [五、服务与端口](#五服务与端口)
- [六、快速开始](#六快速开始)
  - [6.1 环境要求](#61-环境要求)
  - [6.2 启动基础设施](#62-启动基础设施)
  - [6.3 初始化数据库](#63-初始化数据库)
  - [6.4 导入 Nacos 配置](#64-导入-nacos-配置)
  - [6.5 编译并启动服务](#65-编译并启动服务)
  - [6.6 前端接入](#66-前端接入)
  - [6.7 验证是否成功](#67-验证是否成功)
- [七、核心模块说明](#七核心模块说明)
  - [7.1 AI 教育业务](#71-ai-教育业务)
  - [7.2 流程审批](#72-流程审批)
  - [7.3 Elasticsearch 集成](#73-elasticsearch-集成)
- [八、网关与鉴权](#八网关与鉴权)
- [九、常见问题与已知坑](#九常见问题与已知坑)
- [十、上线前安全整改](#十上线前安全整改)
- [十一、致谢与许可](#十一致谢与许可)

---

## 一、项目简介

本平台面向教育培训机构，提供从招生报名、课时套餐、排课考勤，到作业批改、家校沟通、经营看板的一体化能力；同时内置流程审批引擎，用于请假、退费、调课等内部审批场景。

项目采用前后端分离的分布式架构，技术底座来自 RuoYi-Cloud，并在其基础上完成了面向教育业务的二次开发与安全加固。

**第一次接触本项目，请先记住这四件事：**

1. **这是一个纯后端仓库。** 仓库里没有前端代码，前端需要单独部署，并将接口代理到网关。
2. **9 个独立的 Spring Boot 服务，各自独立启动、独立部署。** 它们通过 Nacos 互相发现，由网关 `ruoyi-gateway` 统一对外暴露。
3. **配置不在代码里，全部在 Nacos 配置中心。** 每个服务只保留一个 `bootstrap.yml` 用于声明端口和服务名，真正的配置（数据库、Redis、ES 等）在 Nacos 中维护。
4. **推荐的开发方式：中间件用 Docker 跑，Java 服务用 IDE 在本机跑。** 不要用 `docker-compose.yml` 一键启动全部 Java 服务（原因见[第九节](#九常见问题与已知坑)）。

### 平台扩展能力

| 模块 | 说明 |
|:---|:---|
| `ruoyi-workflow` (9205) | 流程审批引擎，支持 Flowable BPMN 与自研线性流程双引擎 |
| `ruoyi-ai-edu` (9206) | AI 教育业务：会员权益、课时套餐与订单支付、课程排期、班级考勤、作业批改、AI 出题、家长端沟通、预警规则、看板统计 |
| `ruoyi-common-elasticsearch` | ES 8.x 客户端与索引管理公共模块 |

---

## 二、功能特性

### 教育业务

- **会员与权益**：会员档案、家长与学生绑定、权益与课时额度管理
- **套餐与订单**：课时套餐配置、下单、支付回调、退款、课时消耗记录
- **教务排课**：学期管理、课程与班级、课表排期、调课与冲突检测
- **考勤与课时**：课堂签到、请假、课时自动扣减（含并发幂等保护）
- **作业与批改**：作业发布、提交、批改反馈、优秀作业模板；过截止时间自动关闭、打回重做、未交名单
- **AI 辅助**：AI 出题、作业预审、课程与教案辅助生成（未配置 API Key 时自动降级）
- **家校沟通**：家长消息、通知公告（学生/家长我的通知、未读数与已读回执、教师查看已读人数）、教师订阅推送、学生成长档案
- **家长端**：家长手机号发起绑定申请 → 学生本人/班主任确认生效；家长中心聚合孩子课时、近期课表、考勤与待办作业；未确认申请不授予任何数据权限
- **预警与看板**：出勤/续费/成绩等预警规则，定时扫描生成预警并推送教师，支持已读/处理/误报；经营与教学看板统计

### 流程审批

- 双引擎：线性流程（无需 BPMN）与 Flowable BPMN
- 流程定义与版本管理、发起/审批/转办/退回/撤回、抄送、委托
- 办理历史归档、参与人可见性校验、并发防重与幂等保护

### 平台基础能力

- 用户、角色、菜单、部门、岗位、字典、参数、通知公告
- 操作日志、登录日志、在线用户、定时任务、代码生成
- 文件服务（本地 / MinIO / FastDFS）、服务监控、接口文档
- 数据权限、数据脱敏、多数据源、Redis 缓存、ES 日志检索

---

## 三、技术栈

版本号来自根 `pom.xml`，均为**锁定版本**，不是“最新版”：

| 组件 | 版本 | 说明 |
|:---|:---|:---|
| JDK | **17** | 必须 17+，低版本无法编译 |
| Spring Boot | **3.5.11** | |
| Spring Cloud | **2025.0.1** | |
| Spring Cloud Alibaba | **2025.0.0.0** | Nacos / Sentinel / Seata 由它引入 |
| Flowable | 7.2.0 | 仅 `ruoyi-workflow` 使用，定义在其自身 pom |
| MyBatis Spring | 3.0.5 | |
| Druid | 1.2.27 | 连接池 |
| Fastjson2 | 2.0.61 | |
| PageHelper | 2.1.0 | 持久层分页 |
| springdoc | 2.8.16 | 接口文档 |
| Elasticsearch | 8.13.4 | 容器镜像版本；Java 客户端随 Spring Boot 传递引入 |
| Nacos | 3.x | 容器镜像 `v3.0.2` |
| MySQL | 8.x | |

> **注意**：根 `pom.xml` 中**没有** `elasticsearch.version` / `mysql.version` 属性，ES 与 MySQL 的客户端版本从 `spring-boot-dependencies` 传递继承。如需升级 ES 客户端版本，需自行添加属性覆盖。

---

## 四、仓库结构

```
RuoYi-Framework
├── ruoyi-gateway          # 网关 [8089]        统一入口、鉴权、限流、路由转发
├── ruoyi-auth             # 认证中心 [9203]     登录、登出、验证码、Token 签发
├── ruoyi-api/             # 服务间调用接口（Feign 契约，不是可启动服务）
│   ├── ruoyi-api-system       # → ruoyi-system 的 Feign 声明
│   └── ruoyi-api-workflow     # → ruoyi-workflow 的 Feign 声明
├── ruoyi-common/          # 公共模块（jar 库，不可启动）
│   ├── ruoyi-common-core             # 核心：统一响应、异常、工具类、注解
│   ├── ruoyi-common-security         # 安全：Token 校验、@InnerAuth、权限判定
│   ├── ruoyi-common-datascope        # 数据权限范围（按部门/角色过滤 SQL）
│   ├── ruoyi-common-datasource       # 多数据源 dynamic-datasource
│   ├── ruoyi-common-redis            # Redis 缓存服务
│   ├── ruoyi-common-log              # 操作日志异步记录
│   ├── ruoyi-common-seata            # Seata 分布式事务（当前无实际使用，见第九节）
│   ├── ruoyi-common-sensitive        # 数据脱敏
│   ├── ruoyi-common-swagger          # 接口文档
│   └── ruoyi-common-elasticsearch    # ES 客户端与索引管理
├── ruoyi-modules/         # 业务模块
│   ├── ruoyi-system        # 系统管理 [9201]   用户/角色/菜单/部门/岗位/字典/日志
│   ├── ruoyi-gen           # 代码生成 [9202]
│   ├── ruoyi-job           # 定时任务 [9204]
│   ├── ruoyi-file          # 文件服务 [9303]   本地/MinIO/FastDFS
│   ├── ruoyi-workflow      # 流程审批 [9205]
│   └── ruoyi-ai-edu        # AI 教育  [9206]
├── ruoyi-visual/
│   └── ruoyi-monitor       # 服务监控 [9100]   Spring Boot Admin
├── bin/                   # Windows 构建/启动脚本
├── docker/                # 中间件容器编排 + 各服务 Dockerfile
├── nacos/                 # Nacos 配置中心导出包（zip）
├── sql/                   # 数据库脚本
├── docs/                  # 项目文档（运维清单等）
└── pom.xml                # 根 pom，统一管理版本与依赖
```

> `ruoyi-api/` 和 `ruoyi-common/` 下的目录**不能单独启动**，它们只是被依赖的 jar 库。需要启动的是 `ruoyi-gateway`、`ruoyi-auth`，以及 `ruoyi-modules/`、`ruoyi-visual/` 下的 7 个服务。

---

## 五、服务与端口

**端口以各服务的 `bootstrap.yml` 为准**（`docker-compose.yml` 中有 4 处不一致，见第九节）：

| 服务 | 端口 | 是否需要数据库 | 需要 Redis | 需要 ES | 网关路由前缀 |
|:---|:---:|:---:|:---:|:---:|:---|
| `ruoyi-gateway` | **8089** | 否 | 否 | 否 | 统一入口 |
| `ruoyi-auth` | 9203 | 否 | 是 | 否 | `/auth/**` |
| `ruoyi-system` | 9201 | 是 | 是 | 是 | `/system/**` |
| `ruoyi-gen` | 9202 | 是 | 否 | 否 | `/code/**` |
| `ruoyi-job` | 9204 | 是 | 否 | 否 | `/schedule/**` |
| `ruoyi-file` | 9303 | 否 | 否 | 否 | `/file/**` |
| `ruoyi-workflow` | 9205 | 是 | 是 | 否 | `/workflow/**` |
| `ruoyi-ai-edu` | 9206 | 是 | 是 | 是 | `/ai-edu/**` |
| `ruoyi-monitor` | 9100 | 否 | 否 | 否 | 无（直连访问） |

中间件端口：MySQL `3306`、Redis `6379`、Nacos `8848`（以及 `9848`/`9849`/`8899`）、Elasticsearch `9200`/`9300`、Nginx `80`。

> **端口冲突提醒**：`ruoyi-file` 的文件访问域名配置和 ES 的宿主机端口都用到了 `9200`，改端口时请注意。

---

## 六、快速开始

> 约定：以下命令中的 `$P` 代表仓库根目录。全部服务默认使用 `dev` profile，Nacos 地址为 `localhost:8848`。

### 6.1 环境要求

| 软件 | 版本 | 检查命令 |
|:---|:---|:---|
| JDK | 17 | `java -version` |
| Maven | 3.6+ | `mvn -v` |
| Docker + Docker Compose | 任意近期版本 | `docker -v` |
| MySQL | 8.x（可用 Docker） | — |
| Node.js | 18+（仅前端需要） | `node -v` |

> **MySQL 数据库必须手动创建**，Docker 只会自动建 `ry-cloud`：
> ```sql
> CREATE DATABASE `ry-cloud`  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
> CREATE DATABASE `ry-config` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
> ```
> `ry-config` 是 Nacos 自己的配置库，**不建它 Nacos 起不来**。

### 6.2 启动基础设施

只启动中间件，**不要**用 `docker-compose.yml` 启动 Java 服务（原因见第九节）。

```powershell
cd $P\docker

# 1) 先起 MySQL 和 Redis（按此顺序，MySQL 起来前不要起 Nacos）
docker compose up -d ruoyi-mysql ruoyi-redis

# 2) 改 Nacos 的数据库地址（必做，否则 Nacos 起不来）
#    编辑 docker\nacos\conf\application.properties 第 3 行
#    把 jdbc:mysql://192.168.40.235:3306/ry-config 改成
#        容器内：jdbc:mysql://ruoyi-mysql:3306/ry-config
#        本机跑：jdbc:mysql://localhost:3306/ry-config
#    同时确认第 4-5 行的 db.user / db.password 与 MySQL 实际密码一致

# 3) 起 Nacos（等待约 30s 完全就绪）
docker compose up -d ruoyi-nacos

# 4) 起 ES（可选，只有 system / ai-edu 需要）
docker compose up -d ruoyi-elasticsearch
```

验证：

- Nacos 控制台 <http://localhost:8848/nacos>（默认 `nacos` / `nacos`）能打开
- <http://localhost:9200> 返回 ES JSON

### 6.3 初始化数据库

按顺序执行以下 SQL 到 **`ry-cloud`** 库：

| 顺序 | 脚本 | 是否必需 | 说明 |
|:---:|:---|:---:|:---|
| 1 | `sql/20260922/ry-cloud.sql` | **必需** | 全量库结构 + 基础数据（101 张表：`sys_*`/`gen_*` 19 张、Flowable `act_*`/`flw_*` 与 workflow `wf_*` 54 张、`ai_edu_*` 26 张等）。约 810KB，用 Navicat/DBeaver 导入 |
| 2 | `sql/ry_workflow_fix_20260930.sql` | **必需** | workflow 索引迁移。**跳过会导致 `ruoyi-workflow` 拒绝启动**，脚本幂等可重复执行 |
| 3 | `sql/ry_aiedu_security_fix_20261009.sql` | **必需** | AI 教育安全修复：补齐课时消耗唯一约束、订正排课状态空值。幂等可重复执行 |
| 4 | `sql/ry_aiedu_phase01_20261110.sql` | **必需** | AI 教育阶段 0+1：收回普通角色后台权限、新增课时调整流水表与 `aiedu:lesson:adjust` 权限、兜底消课唯一约束。幂等可重复执行 |
| 5 | `sql/ry_aiedu_notification_20261110.sql` | **必需**（已初始化环境） | 通知闭环：新增 `ai_edu_notification_read` 已读表。全量脚本已包含该表，仅升级旧库时需要。幂等可重复执行 |
| 6 | `sql/ry_aiedu_parent_portal_20261111.sql` | **必需**（已初始化环境） | 家长端闭环：`ai_edu_parent_student` 增加绑定状态/申请人/确认信息，新增「家长中心」菜单。历史绑定自动置为已生效。幂等可重复执行 |
| 7 | `sql/quartz.sql` | 可选 | 仅当启用 Quartz JDBC 任务存储时需要，默认使用内存存储，**不需要** |

再执行到 **`ry-config`** 库：

| 顺序 | 脚本 | 是否必需 | 说明 |
|:---:|:---|:---:|:---|
| 6 | `sql/20260922/ry-config.sql` | **必需** | Nacos 配置数据（含 10 个 Data ID） |

> **⚠️ 不要执行这些脚本：**
> - `sql/ry_20260417.sql` —— 已被 `ry-cloud.sql` 取代，且会 `DROP TABLE` 覆盖已有数据
> - `sql/ry_config_20260310.sql` —— 旧版 Nacos 导出，口令是错的，且缺 ES 配置和 ai-edu 路由
> - `sql/ry_seata_20210128.sql` —— Seata 当前未被使用（见第九节）
>
> **⚠️ `ruoyi-ai-edu/src/main/resources/db/migration/V*.sql` 不要执行。**
> 这些是旧版本升级用的增量脚本，新环境已由 `ry-cloud.sql` 一次性建好全部 `ai_edu_*` 表；
> 且仓库中**没有引入 Flyway**，不会自动执行，手工执行反而会报表已存在。

### 6.4 导入 Nacos 配置

二选一：

**方式 A（推荐）：Nacos 控制台导入**

1. 打开 <http://localhost:8848/nacos>
2. 进入「配置管理 → 配置列表」
3. 右上角「导入配置」→ 上传 `$P\nacos\nacos_config_export_20260922215428.zip`
4. 确认覆盖到 `DEFAULT_GROUP`

**方式 B：直接执行 SQL**

已执行过 `sql/20260922/ry-config.sql` 的话跳过此步。**若用了方式 A，不要再执行该 SQL**，否则配置会混乱。

导入后**必须确认**以下 Data ID 都存在于 `DEFAULT_GROUP` 下（共 10 个）：

`application-dev.yml`、`ruoyi-gateway-dev.yml`、`ruoyi-auth-dev.yml`、`ruoyi-system-dev.yml`、`ruoyi-gen-dev.yml`、`ruoyi-job-dev.yml`、`ruoyi-file-dev.yml`、`ruoyi-monitor-dev.yml`、`ruoyi-workflow-dev.yml`、`ruoyi-ai-edu-dev.yml`

> **为什么必须先确认**：除 `ruoyi-ai-edu` 外，其余 8 个服务的 `bootstrap.yml` 都使用**强依赖**的 `nacos:` 导入（不带 `optional:`），Data ID 缺失会直接启动失败。
>
> **⚠️ 导入后必改的两处配置**（`application-dev.yml`）：
> ```yaml
> spring:
>   elasticsearch:
>     uris: http://localhost:9200    # 原为 https://，但本地 ES 未开 TLS，会连不上
> ```
> ```yaml
> ruoyi-system / ruoyi-gen / ruoyi-job / ruoyi-workflow / ruoyi-ai-edu 的 datasource:
>   password: 123                    # 原为 root，需与 MySQL 实际 root 密码一致
> ```

### 6.5 编译并启动服务

```powershell
cd $P
mvn clean install -DskipTests
```

> 首次构建依赖较多，约 5-10 分钟。`bin\package.bat` 是等价的 Windows 脚本。

**启动顺序很重要**，因为网关使用 `lb://服务名` 做负载均衡，目标服务未注册会导致路由失败：

```
第 1 批  ruoyi-system      (9201)   ← 必须最先。ruoyi-auth 登录时通过 Feign 查它校验用户
第 2 批  ruoyi-file  (9303)  ruoyi-gen (9202)  ruoyi-job (9204)   ← 互相独立，任意顺序
第 3 批  ruoyi-workflow    (9205)   ← 启动时会校验 DB 索引，见 6.3 第 2 步
         ruoyi-ai-edu      (9206)   ← 可选，不启动也不影响其他服务
第 4 批  ruoyi-auth         (9203)   ← 依赖 ruoyi-system
第 5 批  ruoyi-gateway     (8089)   ← 最后启动，确保所有 lb:// 目标已注册
         ruoyi-monitor     (9100)   ← 独立，随时启动
```

启动方式：在 IDE 中直接运行各模块的 `*Application` 主类，或使用命令行：

```powershell
cd $P\bin
.\run-modules-system.bat     # 其余：run-auth / run-gateway / run-modules-file /
                             # run-modules-gen / run-modules-job / run-monitor
```

> **`bin/` 下没有 `ruoyi-workflow` 和 `ruoyi-ai-edu` 的启动脚本**，这两个服务请在 IDE 中手动运行主类：
> `com.ruoyi.workflow.RuoYiWorkflowApplication` / `com.ruoyi.aiedu.RuoYiAiEduApplication`

### 6.6 前端接入

本仓库不含前端。前端项目单独部署，开发环境将接口代理到网关 **8089**：

```js
// vue.config.js (Vue2) 或 vite.config.js (Vue3)
proxy: {
  '/dev-api': {
    target: 'http://localhost:8089',   // 注意是 8089，不是 8080
    changeOrigin: true,
    pathRewrite: { '^/dev-api': '/' }
  }
}
```

若使用仓库自带的 nginx（`docker/nginx/conf/nginx.conf`），**必须先改两处硬编码 IP**，然后把前端构建产物放到 `docker/nginx/html/dist`：

```nginx
server_name  localhost;                    # 第 15 行，原为 192.168.40.235
proxy_pass   http://localhost:8089/;       # 第 28 行，原为 192.168.40.235:8080
```

### 6.7 验证是否成功

1. 浏览器访问 <http://localhost:8089>（或 nginx 的 80 端口）
2. 使用初始化数据自带的管理员账号 `admin / admin123` 登录（上线前务必修改）
3. 检查各服务日志：
   - `ruoyi-system`、`ruoyi-auth`、`ruoyi-gateway` 均无 ERROR
   - `ruoyi-workflow` 日志出现 `Workflow schema validation passed`（说明索引校验通过）
4. 打开 <http://localhost:9100>（Spring Boot Admin）能看到已注册服务

**最快的冒烟路径**：MySQL + Redis + Nacos → 导 SQL → `ruoyi-system` → `ruoyi-auth` → `ruoyi-gateway` → 登录成功。

---

## 七、核心模块说明

### 7.1 AI 教育业务

**服务信息**：端口 `9206`，网关前缀 `/ai-edu/**`，包结构 `com.ruoyi.aiedu.{controller,service,domain,mapper,config,es,util,limiter}`。

| 业务域 | 主要接口/控制器 | 说明 |
|:---|:---|:---|
| 会员与家长 | `AiMemberController`、`AiParentStudentController`、`AiParentPortalController` | 会员档案、家长绑定申请/确认/解绑、家长中心（孩子课时/课表/考勤/作业概览） |
| 套餐与订单 | `AiAdminPlanController`、`AiOrderController`、`AiPayCallbackController` | 课时套餐、下单、支付回调、退款 |
| 课时消耗 | `AiConsumptionController`、`AiAdminQuotaController` | 课时扣减与额度调整，唯一索引兜底并发重复扣费 |
| 教务排课 | `AiSemesterController`、`AiScheduleController`、`AiLessonController`、`AiClassSessionController` | 学期、课表、课程、上课场次 |
| 班级考勤 | `AiClassController`、`AiAttendanceController` | 班级成员、签到、请假 |
| 作业批改 | `AiAssignmentController`、`AiEssayController`、`AiFeedbackController`、`AiTemplateController` | 作业发布、提交、批改与模板 |
| AI 能力 | `AiQuestionController`、`AiLessonController`、`AiEssayController` | 出题/备课/作文的结构化生成与评分；模型不可用或输出不合法时回落到内置模板并标记 `degraded` |
| 结果导出 | `AiLessonController`、`AiQuestionController`、`AiEssayController` | 服务端生成 `.doc`/`.txt`（`GET /export/{recordId}`），权益校验与文件生成在同一次请求内完成 |
| 家校沟通 | `AiParentMessageController`、`AiNotificationController`、`AiTeacherNotifyController` | 家长消息（同班关系校验 + 限频）、通知发布/我的通知/已读回执、教师订阅推送 |
| 预警与看板 | `AiWarningRuleController`、`AiWarningRecordController`、`AiDashboardController` | 预警规则、预警记录、经营看板 |
| 管理端 | `AiAdminOrderController`、`AiHistoryController` | 订单管理、历史记录 |

**配置位置**：

| 项目 | 位置 / Data ID |
|:---|:---|
| 启动配置 | `ruoyi-modules/ruoyi-ai-edu/src/main/resources/bootstrap.yml` |
| Nacos 配置模板 | `ruoyi-modules/ruoyi-ai-edu/src/main/resources/nacos-sample.yml`（Data ID: `ruoyi-ai-edu-dev.yml`） |
| 数据库增量脚本 | `ruoyi-modules/ruoyi-ai-edu/src/main/resources/db/migration/V*.sql`（升级用，新环境勿执行） |

该服务使用 `optional:nacos:` 导入配置，**Data ID 缺失也能启动**，是唯一一个如此配置的模块。

### 7.2 流程审批

**服务信息**：端口 `9205`，网关前缀 `/workflow/**`。

- 双引擎设计：`WfLinearProcessEngine`（线性流程，无需 BPMN）与 `WfFlowableProcessEngine`（Flowable BPMN）
- **启动时强校验数据库索引**（`WfSchemaValidator`），5 个唯一索引缺一不可，否则拒绝启动：
  - `wf_instance.uk_business` — 并发发起流程防重
  - `wf_task.uk_engine_task` — Flowable 任务镜像幂等
  - `wf_definition.uk_def_key_version` — 并发发布防重
  - `wf_historic_instance.uk_instance_id`、`wf_historic_task.uk_task_id` — 归档幂等
- 详见 [`docs/workflow-ops-checklist.md`](docs/workflow-ops-checklist.md)（上线运维清单，含完整的索引补齐指引）

### 7.3 Elasticsearch 集成

| 索引 | 模块 | 用途 |
|:---|:---|:---|
| `sys_oper_log` | `ruoyi-system` | 操作日志 |
| `sys_logininfor` | `ruoyi-system` | 登录日志 |
| `ai_schedule` | `ruoyi-ai-edu` | 课程排期（唯一索引会在启动时自动创建） |

- 日志写入走独立线程池 `esLogExecutor`，队列满时直接丢弃，**ES 抖动不影响业务接口可用性**
- 不需要 ES 的服务可设置 `ruoyi.elasticsearch.enabled=false` 关闭自动配置
- `spring.elasticsearch.trust-all-certs` 仅供自签名证书的开发环境使用，**生产必须为 `false`**
- 索引不存在时会自动创建，一般无需手工干预

---

## 八、网关与鉴权

路由配置在 Nacos 的 `ruoyi-gateway-dev.yml`（`DEFAULT_GROUP`），不在代码仓库中。
网关已开启服务发现自动路由（`discovery.locator.enabled=true`）。

| 路径前缀 | 目标服务 | 特殊过滤器 |
|:---|:---|:---|
| `/auth/**` | `lb://ruoyi-auth` | `CacheRequestBody`、`ValidateCodeFilter`、去前缀 |
| `/system/**` | `lb://ruoyi-system` | 去前缀 |
| `/code/**` | `lb://ruoyi-gen` | 去前缀 |
| `/schedule/**` | `lb://ruoyi-job` | 去前缀 |
| `/file/**` | `lb://ruoyi-file` | 去前缀 |
| `/workflow/**` | `lb://ruoyi-workflow` | 去前缀 |
| `/ai-edu/**` | `lb://ruoyi-ai-edu` | 去前缀 |

**网关鉴权白名单**（无需 Token 即可访问）包含：
`/auth/login`、`/auth/logout`、`/auth/register`、`/csrf`、`/*/v2/api-docs`、`/*/v3/api-docs`、`/ai-edu/teacher/notify/subscribe`

> ⚠️ `/*/v3/api-docs` 在白名单中意味着**未登录即可拉取全量 API 文档**，生产环境应移除。
> `ruoyi-monitor` 没有网关路由，需直连 9100 端口。

---

## 九、常见问题与已知坑

> 以下问题均已在本仓库核实存在。标注 ⚠️ 的会导致启动直接失败。

### ⚠️ 1. Nacos 起不来：数据库地址是历史遗留 IP

`docker/nacos/conf/application.properties:3` 写死了 `192.168.40.235:3306`。
**必须改成 `localhost:3306`（服务跑在本机）或 `ruoyi-mysql:3306`（全容器部署）**，且要先建好 `ry-config` 库。

### ⚠️ 2. `ruoyi-workflow` 拒绝启动：缺唯一索引

```
Workflow missing required unique indexes: [wf_instance.uk_business, wf_task.uk_engine_task],
please execute sql/ry_workflow_fix_20260930.sql before starting
```

启动校验器 `WfSchemaValidator` 强制要求 5 个唯一索引，缺失即拒绝启动。
执行 `sql/ry_workflow_fix_20260930.sql` 即可（脚本已改为幂等，可重复执行）。
注意：**全新用 `ry-cloud.sql` 建库后同样缺 `wf_definition.uk_def_key_version`**，所以这个脚本对新环境也是必做的。

### ⚠️ 3. ES 连不上：协议写成了 https

Nacos 的 `application-dev.yml` 中是 `uris: https://localhost:9200`，
但 `docker/elasticsearch/elasticsearch.yml` 明确关闭了 TLS（`xpack.security.http.ssl.enabled: false`）。
`trust-all-certs: true` 只能跳过证书校验，**不能让 HTTPS 客户端连明文端口**。
改为 `http://localhost:9200`，同时可删除已失效的 `username`/`password`。

### 4. 端口三处不一致

| 位置 | gateway | auth | job | file |
|:---|:---:|:---:|:---:|:---:|
| 各服务 `bootstrap.yml`（**以此为准**） | **8089** | 9203 | 9204 | 9303 |
| `docker/docker-compose.yml` | 8080 | 9200 | 9203 | 9300 |
| `docker/nginx/conf/nginx.conf` | 8080 | — | — | — |

`docker-compose.yml` 是端口调整前生成的，没有同步更新。
另外 **`ruoyi-ai-edu` 在 compose 中完全没有对应服务**。

### 5. MySQL 密码不一致

| 位置 | 密码 |
|:---|:---|
| `docker/docker-compose.yml:43` `MYSQL_ROOT_PASSWORD` | `123` |
| Nacos 各服务 `datasource`（`sql/20260922/ry-config.sql`） | `root` |
| `docker/nacos/conf/application.properties:5` | `123` |
| 旧版 `sql/ry_config_20260310.sql` | 字面量 `password` |

**统一改成一处**，然后同步 Nacos 中所有服务的 `datasource` 配置。

### 6. `docker-compose.yml` 不能用来一键起全部服务

所有服务的 `bootstrap.yml` 都硬编码 Nacos 地址为 `localhost:8848`。
在容器内，`localhost` 指向容器自己，容器化的服务**永远找不到 Nacos**。
所以：**中间件用 Docker，业务服务用 IDE 跑在宿主机**。这是本仓库唯一可行的开发方式。

### 7. `ruoyi-ai-edu` 的 MyBatis 别名配错了

Nacos 中 `ruoyi-ai-edu-dev.yml` 的 `mybatis.typeAliasesPackage` 是 `com.ruoyi.workflow.domain`，
从 workflow 配置复制粘贴遗留的错误。正确值应为 `com.ruoyi.aiedu.domain`。

### 8. `docker/copy.sh` 已失效

第 12-13 行引用了 `../sql/ry_20260402.sql` 和 `../sql/ry_config_20260311.sql`，
**这两个文件都不存在**（现为 `ry_20260417.sql` / `ry_config_20260310.sql`）。
数据库初始化请手工执行 SQL，不要依赖这个脚本（且 MySQL 初始化脚本仅在数据目录为空时执行一次）。

### 9. `ruoyi-file` 上传路径是 Windows 绝对路径

Nacos 中 `ruoyi-file-dev.yml` 配置 `path: D:/ruoyi/uploadPath`，
该目录不存在会导致文件上传失败。换成本机实际路径。

### 10. Seata 当前是空壳

`ruoyi-common-seata` 只有一个 pom，**没有任何 Java 源码，且没有任何模块依赖它**；
`docker-compose.yml` 里也没有 Seata 服务，Nacos 中无任何 `seata:` 配置。
`sql/ry_seata_20210128.sql` 无需执行。

### 11. Sentinel 控制台不存在

网关 `bootstrap.yml` 配了 `dashboard: 127.0.0.1:8718`，但 compose 中没有 Sentinel 容器，连接不上属正常，不影响功能。

### 12. AI 与支付功能默认关闭

- `aiedu.ai.enabled` 默认 `false`。必须在 Nacos 中配好 `aiedu.ai.apiKey` 后再开启，否则接口返回降级结果：备课与作文的响应里 `degraded=true`，前端据此提示「模板兜底 / 规则评分」，不会把兜底文案当成模型产出。模板见 `ruoyi-modules/ruoyi-ai-edu/src/main/resources/nacos-sample.yml`。
- 自定义 HTTP 渠道的 `aiedu.pay.callback-ip-whitelist` **未配置时会拒绝全部回调请求**。支持单 IP 与 IPv4 网段（如 `10.0.0.0/8`）。仅当 `server.forward-headers-strategy=native` 时才采信 `X-Forwarded-For` / `X-Real-IP`，否则只用 TCP 层地址，避免伪造头绕过白名单。微信 v3 直连不走 IP 白名单（回调靠 RSA 验签）。
- 回调地址必须加入网关 `security.ignore.whites`，否则网关会先做鉴权导致渠道回调全部 401：自定义 HTTP 渠道用 `/ai-edu/pay/callback`，微信 v3 用 `/ai-edu/pay/callback/wechat`（白名单已写成 `/ai-edu/pay/callback/**`）。

### 12.1 交易闭环行为

| 环节 | 行为 |
|:---|:---|
| 订单状态机 | `CREATED/UNPAID` → 支付成功 `PAID/PAID` → 退款 `REFUNDED/REFUNDED`；用户取消 `CANCELLED/CLOSED`；超时关单 `CLOSED/CLOSED`。所有关闭 UPDATE 都带 `pay_status = 'UNPAID'` 守卫，钱已到账时以渠道回调为准 |
| 超时关单 | `AiOrderCloseTask` 每 5 分钟扫描一次（`aiedu.order.close-cron`），关闭创建超过 `aiedu.pay.order-timeout-minutes`（默认 30）仍未支付的订单；多实例用 Redis 锁互斥 |
| 支付渠道 | `IAiPayChannel` 适配层：内置 MOCK 与通用 HTTP 渠道（`aiedu.pay.channels.<code>`）。`POST /ai-edu/order/pay` 返回 `payMode`（MOCK / REDIRECT / QRCODE / PREPAY）+ 唤起参数 |
| 续费叠加 | 同套餐续费 `effective_start = 原到期时间`，`effective_end = 原到期 + 周期`；首次开通或切换套餐从当前时间开始 |
| 退款 | 仅 `PAID` 订单可退；先落 `ai_edu_refund_record`（PROCESSING）→ 调渠道 → 成功后订单置 REFUNDED 并按仍在生效的订单重算权益；渠道失败流水置 FAILED、订单保持已支付 |
| 配置校验 | 生产环境（`prod`/`production`/`master`）开启 Mock 支付、缺少渠道密钥或回调白名单时**直接启动失败** |

### 12.2 课时包闭环

课时与会员额度是两条独立账：课时记在 `ai_edu_class_member`（按班），额度记在 `ai_edu_user_quota_snapshot`（按用户）。

| 环节 | 行为 |
|:---|:---|
| 商品 | `ai_edu_lesson_package`（名称/课时数/售价/上下架/排序），后台「课时包管理」维护，用户端 `GET /ai-edu/lesson/package/list` 只返回上架商品 |
| 下单 | `POST /ai-edu/order/create` 传 `itemType=LESSON_PACKAGE + packageId + classId`，`studentUserId` 缺省为下单人；家长代买时必须是已生效的绑定关系，且学生在该班在册 |
| 支付成功 | 订单 `item_type=LESSON_PACKAGE` 不入会员权益分支，改为按订单把课时充入该班课时账户（流水类型 `PURCHASE`）；订单 `effective_*` 为空，会员套餐解析查询已过滤 `item_type='MEMBERSHIP'` |
| 退款 | 先校验该班剩余课时 ≥ 本单课时（课时已消耗则拒绝整单退款），渠道退款成功后在事务内回冲课时（流水类型 `REFUND`）；渠道侧发起的退款不受此限制，回冲失败只告警供人工对账 |
| 入账容错 | 学生下单后、支付前退班时，课时仍会落在其成员记录上（`tradeAdjustAtomic` 不校验 status），重新入班后余额继续可用 |

### 12.3 权限边界（ai-edu）

系统只有「超级管理员（`user_id=1`）」一个真实角色，普通角色同时持有教师/学生/家长菜单。
因此**后台管理接口用权限码/角色拦截，教学与个人接口用「归属校验」拦截**：

| 接口类型 | 判定方式 | 覆盖范围 |
|:---|:---|:---|
| 后台管理 | `@RequiresPermissions("aiedu:*")`；学期增删改用 `@RequiresRoles("admin")` | 套餐、订单退款、用户额度、课时包管理、课时调整 |
| 教师-班级 | service 内比对 `class.teacher_user_id == 当前用户` | 班级详情/成员/学情/邀请码、排课、考勤手工录入、作业发布/批改、预警规则、通知草稿与发布 |
| 学生-本人 | SQL 条件绑定 `user_id = 当前用户` 或校验在班成员 | 作业提交、课表/签到、课时消耗、订单、AI 记录 |
| 家长-孩子 | `ai_edu_parent_student` 中 `status=1` 的绑定关系 | 孩子课时/考勤/作业概览、代买课时包、反馈 |

本次收敛的边界：

- 反馈：`GET /feedback/class/{classId}` 仅管理员与该班教师；`GET /feedback/{id}` 仅管理员、该班教师、提交人本人。家长只走 `/feedback/parent/{本人ID}`。
- 班级：学生账号不能创建班级；家长账号不能以学生身份入班（避免借邀请码读取班级教学内容）。
- 课时生成：`POST /session/generate-all` 管理员生成全部排课，教师只生成本人班级的课时。
- 越权返回：权限码/角色校验失败返回 **HTTP 403**（响应体 `code=403`），不再以 200 承载。

### 12.4 运营与对账

交易链的最后一环：把订单、支付流水、退款流水按日对齐，差异只**发现**不自动改单。

| 能力 | 口径 / 接口 |
|:---|:---|
| 营收报表 | `GET /ai-edu/admin/report/summary?startDate&endDate`：区间合计、每日明细、渠道拆分；营收 = 当日 `paid_time` 命中且 `pay_status in (PAID, REFUNDED)` 的订单金额，退款 = 当日 `refund_status=SUCCESS` 的退款金额，净收入 = 营收 − 退款 |
| 课时台账 | `GET /ai-edu/admin/report/ledger`：按班汇总在册成员的累计 / 已消耗 / 剩余课时 |
| 逐笔对账 | `POST /ai-edu/admin/report/recon/run?date=`：核对当日订单、成功支付流水、成功退款流水，差异写入 `ai_edu_recon_diff`；同一天重复执行会先清空再写入，结果幂等 |
| 差异类型 | 订单无支付流水、支付流水无订单、支付金额不一致、订单无退款流水、退款流水无订单、退款金额不一致 |
| 跨日处理 | 退款按订单号回查订单，昨日支付今日退款的订单不会被误报 |
| 导出 | `POST /ai-edu/admin/report/export/orders` 订单流水（含退款金额）、`POST .../export/recon` 当日差异，均为 xlsx |
| 定时任务 | `aiedu.recon.enabled`（默认 true）+ `aiedu.recon.cron`（默认每天 03:30 核对昨天），Redis 分布式锁保证多实例只跑一次 |
| 后台入口 | 菜单「AI教育管理 → 对账与报表」，权限码 `aiedu:report:list` / `aiedu:report:recon` / `aiedu:report:export` |

对账差异表由 `V2.7.0__operation_report.sql` 创建，同时给订单和退款流水补了报表用的组合索引。

### 12.5 微信支付 v3 直连

`aiedu.pay.channels.WECHAT.type = WECHAT` 时启用直连实现（`pay/wechat/` 包），不经过任何第三方支付网关：
小程序走 **JSAPI**，PC 走 **Native 扫码**。回调验签使用商户在配置中提供的微信支付平台公钥/证书，
回调解密使用 APIv3 密钥，全部基于 JDK 自带密码学实现，未引入第三方 SDK。

| 能力 | 实现 |
|:---|:---|
| 小程序下单 | 前端 `wx.login()` 取 code 随下单请求上传，后端调 `jscode2session` 换 openid 并按用户缓存 7 天；`POST /v3/pay/transactions/jsapi` 返回 `prepay_id`，再按 `appId
timeStamp
nonceStr
package
` 用商户私钥签名，前端交给 `wx.requestPayment`（`payMode=PREPAY`） |
| PC 扫码 | `POST /v3/pay/transactions/native` 返回 `code_url`；后端用 zxing 把它渲染成 PNG base64 一并返回（`payMode=QRCODE`，`extra.qrCodeBase64`），前端直接展示，无需额外前端依赖 |
| 回调 | `POST /ai-edu/pay/callback/wechat`：校验 `Wechatpay-Timestamp/Nonce/Signature/Serial` 头（时间偏差超过 `aiedu.pay.timestamp-tolerance` 拒绝）→ 用平台公钥验签 → 用 APIv3 密钥 AES-256-GCM 解密 resource → 走与普通回调完全相同的幂等/权益逻辑。验签或处理失败返回 **500**，微信会按退避策略重试 |
| 平台证书 | `platform-cert-path` / `platform-public-key-path` 直配；都留空时启动后首次验签会调用 `/v3/certificates` 自动下载并用 APIv3 密钥解密，缓存 12 小时 |
| 查单 | `GET /v3/pay/transactions/out-trade-no/{orderNo}`，由 `AiPaySyncTask` 每 2 分钟（`aiedu.pay.sync-interval-ms`）对「已下单未支付」的订单主动查单，命中已支付就走与回调相同的 `handleVerified` 补单，防止回调丢失导致钱到账、权限没开 |
| 关单 | 本地超时关单/用户取消时调用 `/close`，渠道报「订单不存在/已关闭」视为成功 |
| 退款 | `POST /v3/refund/domestic/refunds`；微信返回 `PROCESSING` 时本地退款流水保持 `PROCESSING`、**订单仍是已支付**，等 `REFUND.SUCCESS` 回调再置退款并回收权益；`REFUND.ABNORMAL`/`REFUND.CLOSED` 回调把流水置 `FAILED`、订单继续保持已支付（可人工重试）；同步返回 `CLOSED/ABNORMAL` 直接报错 |

必填配置（Nacos `ruoyi-ai-edu-dev.yml`）：

```yaml
aiedu:
  pay:
    notify-url: https://edu.example.com/ai-edu/pay/callback/wechat
    channels:
      WECHAT:
        type: WECHAT
        enabled: true
        app-id: wx0000000000000000
        app-secret: 小程序 AppSecret          # wx.login code 换 openid
        merchant-id: '1900000000'
        serial-no: 商户API证书序列号
        private-key-path: /opt/pay/apiclient_key.pem   # 或 private-key 直接填 PEM
        api-v3-key: 32位APIv3密钥
        platform-cert-path: ''               # 留空自动下载
```

生产环境缺少 `app-id` / `merchant-id` / `serial-no` / 商户私钥 / 32 位 `api-v3-key` / `notify-url` 会**直接启动失败**；
只配置微信渠道时不再要求 `channel-secret` 与 `callback-ip-whitelist`。

联调步骤：

1. 微信商户平台下载 API 证书，把 `apiclient_key.pem` 放到服务器可读路径（不要提交进仓库）；
2. 配置里填商户号、证书序列号、APIv3 密钥、小程序 AppID/AppSecret；
3. 网关白名单确认包含 `/ai-edu/pay/callback/**`；
4. 小程序选商品 → 支付 → `wx.requestPayment` → 回调把订单置 `PAID` 并发放会员/课时；
5. 后台「订单管理」退款 → 微信返回处理中时订单仍显示已支付，收到退款回调后变为已退款；
6. **关掉** `aiedu.pay.mock-enabled`，否则支付方式里仍会出现「模拟支付」。

### 13. `bin/` 缺少两个服务的启动脚本

`bin/` 下只有 7 个 `run-*.bat`（auth / gateway / file / gen / job / system / monitor），
**没有 workflow 和 ai-edu**，需在 IDE 中手动运行。

---

## 十、上线前安全整改

本仓库的开发配置大量使用**默认/弱口令**，仅适用于本地开发。生产上线前必须整改，
完整清单见 [`docs/workflow-ops-checklist.md`](docs/workflow-ops-checklist.md)。

| 项目 | 当前开发默认值 | 位置 |
|:---|:---|:---|
| MySQL root 口令 | `123` / `root` | `docker-compose.yml:43`、Nacos 各服务 datasource |
| Druid 监控台 | `ruoyi` / `123456`，**已启用** | Nacos 各服务 `druid.stat-view-servlet` |
| Spring Boot Admin | `ruoyi` / `123456` | Nacos `ruoyi-monitor-dev.yml` |
| Elasticsearch | `elastic` / `elastic` | Nacos `application-dev.yml` |
| Nacos 认证 | **完全关闭**（`nacos.core.auth.enabled=false`） | `docker/nacos/conf/application.properties:17` |
| Redis | **无密码** | `docker/redis/conf/redis.conf:1` |
| MinIO | `minioadmin` / `minioadmin` | Nacos `ruoyi-file-dev.yml` |
| 网关白名单 | 含 `/*/v3/api-docs`，未登录可读全量 API 文档 | Nacos `ruoyi-gateway-dev.yml` |
| 内网共享密钥 | **未配置**，`@InnerAuth` 仅校验 `from-source` 头，可被伪造 | 所有服务 Nacos 配置 |

**生产必须做的事：**

1. 全部口令改为强口令，并统一 `docker-compose.yml` 与 Nacos 中的配置
2. `druid.stat-view-servlet.enabled` 置为 `false`，或限制访问 IP
3. 网关白名单移除 `/*/v3/api-docs`
4. 所有服务 Nacos 配置增加内网共享密钥：
   ```yaml
   security:
     inner:
       secret: <强随机密钥>
   ```
5. 限制各服务端口仅集群内网可达，防止直连伪造内部请求头
6. `spring.elasticsearch.trust-all-certs` 置为 `false`
7. 补充菜单权限 `workflow:definition:publish`（见迁移 SQL 第 5 节），否则非 admin 角色无法发布/归档流程

---

## 十一、致谢与许可

本项目基于 **RuoYi-Cloud** 二次开发，感谢若依团队提供的开源基础与社区生态。
上游版权声明保留在 [`LICENSE`](LICENSE) 中，本项目新增代码同样遵循 MIT License。

> 本项目已针对教育业务完成独立的模块扩展、数据库设计与安全整改，相关部署、配置与运维说明以本 README 和 [`docs/`](docs/) 目录为准。
