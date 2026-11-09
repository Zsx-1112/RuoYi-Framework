<p align="center">
	<img alt="logo" src="https://oscimg.oschina.net/oscnet/up-b99b286755aef70355a7084753f89cdb7c9.png">
</p>
<h1 align="center" style="margin: 30px 0 30px; font-weight: bold;">RuoYi-Framework v3.6.8</h1>
<h4 align="center">基于 Vue/Element UI 和 Spring Boot/Spring Cloud & Alibaba 前后端分离的分布式微服务架构</h4>
<p align="center">
	<a href="https://gitee.com/y_project/RuoYi-Cloud/stargazers"><img src="https://gitee.com/y_project/RuoYi-Cloud/badge/star.svg?theme=dark"></a>
	<a href="https://gitee.com/y_project/RuoYi-Cloud"><img src="https://img.shields.io/badge/RuoYi-v3.6.8-brightgreen.svg"></a>
	<a href="https://gitee.com/y_project/RuoYi-Cloud/blob/master/LICENSE"><img src="https://img.shields.io/github/license/mashape/apistatus.svg"></a>
</p>

---

## 目录

- [一、这个项目是什么](#一这个项目是什么)
- [二、技术栈](#二技术栈)
- [三、仓库结构](#三仓库结构)
- [四、服务端口速查表](#四服务端口速查表)
- [五、快速开始（新手必读）](#五快速开始新手必读)
  - [5.1 环境要求](#51-环境要求)
  - [5.2 第一步：启动基础设施](#52-第一步启动基础设施)
  - [5.3 第二步：初始化数据库](#53-第二步初始化数据库)
  - [5.4 第三步：导入 Nacos 配置](#54-第三步导入-nacos-配置)
  - [5.5 第四步：编译并启动服务](#55-第四步编译并启动服务)
  - [5.6 第五步：启动前端](#56-第五步启动前端)
  - [5.7 验证是否成功](#57-验证是否成功)
- [六、常见问题与已知坑](#六常见问题与已知坑)
- [七、网关路由对照表](#七网关路由对照表)
- [八、本项目扩展模块](#八本项目扩展模块)
- [九、内置功能](#九内置功能)
- [十、上线前必读（安全整改）](#十上线前必读安全整改)
- [附录 A：版本分支](#附录-a版本分支)
- [附录 B：前端项目选择](#附录-b前端项目选择)
- [附录 C：架构图与演示](#附录-c架构图与演示)

---

## 一、这个项目是什么

若依（RuoYi）是一套全部开源的快速开发平台，免费提供给个人及企业使用。本仓库是 **RuoYi-Cloud 的 Spring Boot 3 版本**，在此基础上做了扩展。

**如果你第一次接触本项目，请先记住这四件事：**

1. **这是一个纯后端仓库。** 仓库里**没有前端代码**（没有 `ruoyi-ui/`、没有 `package.json`）。前端需要从[附录 B](#附录-b前端项目选择)列出的地址单独克隆。
2. **9 个独立的 Spring Boot 服务，各自独立启动、独立部署。** 它们之间通过 Nacos 互相发现，通过网关 `ruoyi-gateway` 统一对外暴露。
3. **配置不在代码里，全部在 Nacos 配置中心。** 每个服务只保留一个 `bootstrap.yml` 用于声明端口和服务名，真正的配置（数据库地址、Redis、ES 等）在 Nacos 中。
4. **本仓库的开发方式是：中间件用 Docker 跑，Java 服务用 IDE 在本机跑。** 不要试图用 `docker-compose.yml` 一键起全部 Java 服务——文件里的端口和 Nacos 地址都是过时的（详见[第六节](#六常见问题与已知坑)）。

### 扩展了什么

| 扩展模块 | 说明 |
|:---|:---|
| `ruoyi-workflow` (9205) | 流程审批引擎，支持 Flowable BPMN 与自研线性流程双引擎 |
| `ruoyi-ai-edu` (9206) | AI 教育平台：会员权益、课时套餐与订单支付、课程排期、班级考勤、作业批改、AI 出题、家长端沟通、预警规则、看板统计 |
| `ruoyi-common-elasticsearch` | ES 8.x 客户端与索引管理公共模块 |

---

## 二、技术栈

版本号来自根 `pom.xml`，均为**锁定版本**，不是"最新版"：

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
| 持久层 PageHelper | 2.1.0 | |
| 接口文档 springdoc | 2.8.16 | |
| Elasticsearch | 8.13.4 | 容器镜像版本；Java 客户端随 Spring Boot 传递引入 |
| Nacos | 3.x | 容器镜像 `v3.0.2` |
| 数据库 | MySQL 8.x | |

> **注意**：根 `pom.xml` 中**没有** `elasticsearch.version` / `mysql.version` 属性，ES 与 MySQL 的客户端版本是从 `spring-boot-dependencies` 传递继承的。如需升级 ES 客户端版本，需自行添加属性覆盖。

---

## 三、仓库结构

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
│   ├── ruoyi-common-seata            # Seata 分布式事务（当前无实际使用，见第六节）
│   ├── ruoyi-common-sensitive        # 数据脱敏
│   ├── ruoyi-common-swagger          # 接口文档
│   └── ruoyi-common-elasticsearch    # ES 客户端与索引管理 ★本仓库扩展
├── ruoyi-modules/         # 业务模块
│   ├── ruoyi-system        # 系统管理 [9201]   用户/角色/菜单/部门/岗位/字典/日志
│   ├── ruoyi-gen           # 代码生成 [9202]
│   ├── ruoyi-job           # 定时任务 [9204]
│   ├── ruoyi-file          # 文件服务 [9303]   本地/MinIO/FastDFS
│   ├── ruoyi-workflow      # 流程审批 [9205] ★本仓库扩展
│   └── ruoyi-ai-edu        # AI 教育  [9206] ★本仓库扩展
├── ruoyi-visual/
│   └── ruoyi-monitor       # 服务监控 [9100]   Spring Boot Admin
├── bin/                   # Windows 构建/启动脚本
├── docker/                # 中间件容器编排 + 各服务 Dockerfile
├── nacos/                 # Nacos 配置中心导出包（zip）
├── sql/                   # 数据库脚本 ★
├── docs/                  # 项目文档（运维清单等）
└── pom.xml                # 根 pom，统一管理版本与依赖
```

> `ruoyi-api/` 和 `ruoyi-common/` 下的目录**不能单独启动**，它们只是被依赖的 jar 库。你只需要启动 `ruoyi-gateway`、`ruoyi-auth` 和 `ruoyi-modules/`、`ruoyi-visual/` 下的 7 个服务。

---

## 四、服务端口速查表

**端口以各服务的 `bootstrap.yml` 为准**（`docker-compose.yml` 中有 4 处不一致，见第六节）：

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

中间件端口：MySQL `3306`、Redis `6379`、Nacos `8848`(+`9848`/`9849`/`8899`)、Elasticsearch `9200`/`9300`、Nginx `80`。

> **端口冲突提醒**：`ruoyi-file` 的文件访问域名配置和 ES 的宿主机端口都用到了 `9200`，改端口时请注意。

---

## 五、快速开始（新手必读）

> 约定：以下命令中 `$P` 代表仓库根目录 `D:\projects\RuoYi-Framework`。
> 全部服务默认使用 `dev` profile，Nacos 地址硬编码为 `localhost:8848`。

### 5.1 环境要求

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

### 5.2 第一步：启动基础设施

只启动中间件，**不要**用 `docker-compose.yml` 启动 Java 服务（原因见第六节）。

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

### 5.3 第二步：初始化数据库

按顺序执行以下 SQL 到 **`ry-cloud`** 库：

| 顺序 | 脚本 | 是否必需 | 说明 |
|:---:|:---|:---:|:---|
| 1 | `sql/20260922/ry-cloud.sql` | **必需** | 全量库结构 + 基础数据（100 张表：`sys_*`/`gen_*` 19 张、Flowable `act_*`/`flw_*` 与 workflow `wf_*` 54 张、`ai_edu_*` 25 张等）。约 810KB，用 Navicat/DBeaver 导入 |
| 2 | `sql/ry_workflow_fix_20260930.sql` | **必需** | workflow 索引迁移。**跳过会导致 `ruoyi-workflow` 拒绝启动**，脚本幂等可重复执行 |
| 3 | `sql/quartz.sql` | 可选 | 仅当你启用 Quartz JDBC 任务存储时才需要，默认用内存存储，**不需要** |

再执行到 **`ry-config`** 库：

| 顺序 | 脚本 | 是否必需 | 说明 |
|:---:|:---|:---:|:---|
| 4 | `sql/20260922/ry-config.sql` | 必需 | Nacos 配置数据（含 10 个 Data ID） |

> **⚠️ 不要执行这些脚本：**
> - `sql/ry_20260417.sql` —— 已被 `ry-cloud.sql` 取代，且会 `DROP TABLE` 覆盖已有数据
> - `sql/ry_config_20260310.sql` —— 旧版 Nacos 导出，口令是错的，且缺 ES 配置和 ai-edu 路由
> - `sql/ry_seata_20210128.sql` —— Seata 当前未被使用（见第六节）
>
> **⚠️ `ruoyi-ai-edu/src/main/resources/db/migration/V*.sql` 不要执行。**
> 这些是给旧版本升级用的增量脚本，新环境已由 `ry-cloud.sql` 一次性建好全部 `ai_edu_*` 表；
> 且仓库中**没有引入 Flyway**，不会自动执行，手工执行反而会报表已存在。

### 5.4 第三步：导入 Nacos 配置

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

> **为什么必须先确认**：除 `ruoyi-ai-edu` 外，其余 8 个服务的 `bootstrap.yml` 都用的是**强依赖**的 `nacos:` 导入（不带 `optional:`），Data ID 缺失会直接启动失败。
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

### 5.5 第四步：编译并启动服务

```powershell
cd $P
mvn clean install -DskipTests
```

> 首次构建依赖较多，约 5-10 分钟。`bin\package.bat` 是等价的 Windows 脚本。

**启动顺序很重要**，因为网关用 `lb://服务名` 做负载均衡，目标服务未注册会导致路由失败：

```
第 1 批  ruoyi-system      (9201)   ← 必须最先。ruoyi-auth 登录时通过 Feign 查它校验用户
第 2 批  ruoyi-file  (9303)  ruoyi-gen (9202)  ruoyi-job (9204)   ← 互相独立，任意顺序
第 3 批  ruoyi-workflow    (9205)   ← 启动时会校验 DB 索引，见 5.3 第 2 步
         ruoyi-ai-edu      (9206)   ← 可选，不启动也不影响其他服务
第 4 批  ruoyi-auth         (9203)   ← 依赖 ruoyi-system
第 5 批  ruoyi-gateway     (8089)   ← 最后启动，确保所有 lb:// 目标已注册
         ruoyi-monitor     (9100)   ← 独立，随时启动
```

启动方式：IDE 中直接运行各模块的 `*Application` 主类，或用命令行：

```powershell
cd $P\bin
.\run-modules-system.bat     # 其余：run-auth / run-gateway / run-modules-file /
                             # run-modules-gen / run-modules-job / run-monitor
```

> **`bin/` 下没有 `ruoyi-workflow` 和 `ruoyi-ai-edu` 的启动脚本**，这两个服务请在 IDE 中手动运行主类：
> `com.ruoyi.workflow.RuoYiWorkflowApplication` / `com.ruoyi.aiedu.RuoYiAiEduApplication`

### 5.6 第五步：启动前端

本仓库不含前端。克隆对应前端项目后，把开发代理指向网关 **8089**：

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

### 5.7 验证是否成功

1. 浏览器访问 <http://localhost:8089>（或 nginx 的 80 端口）
2. 用 `admin / admin123` 登录
3. 检查各服务日志：
   - `ruoyi-system`、`ruoyi-auth`、`ruoyi-gateway` 均无 ERROR
   - `ruoyi-workflow` 日志出现 `Workflow schema validation passed`（说明索引校验通过）
4. 打开 <http://localhost:9100>（Spring Boot Admin）能看到已注册服务

**最快的冒烟路径**：MySQL + Redis + Nacos → 导 SQL → `ruoyi-system` → `ruoyi-auth` → `ruoyi-gateway` → 登录成功。

---

## 六、常见问题与已知坑

> 以下问题均已在本仓库核实存在。标注 ⚠️ 的会导致启动直接失败。

### ⚠️ 1. Nacos 起不来：数据库地址是别人机器的 IP

`docker/nacos/conf/application.properties:3` 写死了 `192.168.40.235:3306`（原作者局域网地址）。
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

- `aiedu.ai.enabled` 默认 `false`。必须在 Nacos 中配好 `aiedu.ai.apiKey` 后再开启，否则接口返回降级文案。模板见 `ruoyi-modules/ruoyi-ai-edu/src/main/resources/nacos-sample.yml`。
- `aiedu.pay.callback-ip-whitelist` **未配置时会拒绝全部支付回调请求**。支持单 IP 与 IPv4 网段（如 `10.0.0.0/8`）。

### 13. `bin/` 缺少两个服务的启动脚本

`bin/` 下只有 7 个 `run-*.bat`（auth / gateway / file / gen / job / system / monitor），
**没有 workflow 和 ai-edu**，需在 IDE 中手动运行。

---

## 七、网关路由对照表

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

## 八、本项目扩展模块

### 8.1 workflow 流程审批（9205）

- 双引擎设计：`WfLinearProcessEngine`（线性流程，无需 BPMN）与 `WfFlowableProcessEngine`（Flowable BPMN）
- **启动时强校验数据库索引**（`WfSchemaValidator`），5 个唯一索引缺一不可，否则拒绝启动
  - `wf_instance.uk_business` — 并发发起流程防重
  - `wf_task.uk_engine_task` — Flowable 任务镜像幂等
  - `wf_definition.uk_def_key_version` — 并发发布防重
  - `wf_historic_instance.uk_instance_id`、`wf_historic_task.uk_task_id` — 归档幂等
- 详见 `docs/workflow-ops-checklist.md`（上线运维清单，含完整的索引补齐指引）

### 8.2 Elasticsearch 集成

- 索引与所属模块：
  | 索引 | 模块 | 用途 |
  |:---|:---|:---|
  | `sys_oper_log` | `ruoyi-system` | 操作日志 |
  | `sys_logininfor` | `ruoyi-system` | 登录日志 |
  | `ai_schedule` | `ruoyi-ai-edu` | 课程排期（唯一索引会在启动时自动创建） |
- 日志写入走独立线程池 `esLogExecutor`，队列满时直接丢弃，**ES 抖动不影响业务接口可用性**
- 不需要 ES 的服务可设置 `ruoyi.elasticsearch.enabled=false` 关闭自动配置
- `spring.elasticsearch.trust-all-certs` 仅供自签名证书的开发环境使用，**生产必须为 `false`**
- 索引不存在时会自动创建，一般无需手工干预

### 8.3 AI 教育模块（9206）

| 项目 | 位置 / Data ID |
|:---|:---|
| 启动配置 | `ruoyi-modules/ruoyi-ai-edu/src/main/resources/bootstrap.yml` |
| Nacos 配置模板 | `ruoyi-modules/ruoyi-ai-edu/src/main/resources/nacos-sample.yml`（Data ID: `ruoyi-ai-edu-dev.yml`） |
| 数据库增量脚本 | `ruoyi-modules/ruoyi-ai-edu/src/main/resources/db/migration/V*.sql`（升级用，新环境勿执行） |
| 端口 / 网关前缀 | 9206 / `/ai-edu/**` |

该服务使用 `optional:nacos:` 导入配置，**Data ID 缺失也能启动**，是唯一一个如此配置的模块。
核心包结构：`com.ruoyi.aiedu.{controller,service,domain,mapper,config,es,util,limiter}`

---

## 九、内置功能

1. 用户管理：用户是系统操作者，该功能主要完成系统用户配置。
2. 部门管理：配置系统组织机构（公司、部门、小组），树结构展现支持数据权限。
3. 岗位管理：配置系统用户所属担任职务。
4. 菜单管理：配置系统菜单，操作权限，按钮权限标识等。
5. 角色管理：角色菜单权限分配、设置角色按机构进行数据范围权限划分。
6. 字典管理：对系统中经常使用的一些较为固定的数据进行维护。
7. 参数管理：对系统动态配置常用参数。
8. 通知公告：系统通知公告信息发布维护。
9. 操作日志：系统正常操作日志记录和查询；系统异常信息日志记录和查询。
10. 登录日志：系统登录日志记录查询包含登录异常。
11. 在线用户：当前系统中活跃用户状态监控。
12. 定时任务：在线（添加、修改、删除)任务调度包含执行结果日志。
13. 代码生成：前后端代码的生成（java、html、xml、sql）支持CRUD下载 。
14. 系统接口：根据业务代码自动生成相关的api接口文档。
15. 服务监控：监视当前系统CPU、内存、磁盘、堆栈等相关信息。
16. 在线构建器：拖动表单元素生成相应的HTML代码。
17. 连接池监视：监视当前系统数据库连接池状态，可进行分析SQL找出系统性能瓶颈。

---

## 十、上线前必读（安全整改）

本仓库的开发配置大量使用**默认/弱口令**，仅适用于本地开发。生产上线前必须整改，
完整清单见 `docs/workflow-ops-checklist.md`。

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

## 附录 A：版本分支

RuoYi-Cloud 后端项目提供 Spring Boot 2.x / 3.x / 4.x 多版本分支的并行维护。

| 名称 | 说明 | 地址 |
|:---|:---|:---|
| master 默认分支 | Spring Boot 4.x (JDK 17+、Nacos 3.x) | https://gitee.com/y_project/RuoYi-Cloud |
| springboot3 分支 | Spring Boot 3.x (JDK 17+、Nacos 3.x) | https://gitee.com/y_project/RuoYi-Cloud/tree/springboot3 |
| springboot2 分支 | Spring Boot 2.x (JDK 8+、Nacos 2.x) | https://gitee.com/y_project/RuoYi-Cloud/tree/springboot2 |

## 附录 B：前端项目选择

RuoYi-Cloud 前端项目提供 Vue 2.x / 3.x / JavaScript TypeScript 版本均可混用搭配

| 项目名称 | **RuoYi-Cloud** | **RuoYi-Cloud-Vue3** | **RuoYi-Cloud-Vue3-TypeScript** |
|:---|:---|:---|:---|
| **前端框架** | Vue 2 | Vue 3 | Vue 3 |
| **脚本语言** | JavaScript | JavaScript | TypeScript |
| **构建工具** | Vue CLI | Vite | Vite |
| **UI 组件库** | Element UI | Element Plus | Element Plus |
| **状态管理** | Vuex | Pinia | Pinia |
| **路由管理** | Vue Router 3 | Vue Router 4 | Vue Router 4 |
| **核心特点** | 1. 技术栈经典稳定<br>2. 社区资料丰富<br>3. 当前维护重心已转移 | 1. 现代前端技术栈<br>2. 开发体验与性能更优<br>3. 官方主推的活跃版本 | 1. 类型加持，减少沟通成本<br>2. 开发时有提示，效率更高<br>3. 多人协作企业级开发项目 |
| **仓库地址** | [RuoYi-Cloud](https://gitee.com/y_project/RuoYi-Cloud) | [RuoYi-Cloud-Vue3](https://gitcode.com/yangzongzhuan/RuoYi-Cloud-Vue3) | [RuoYi-Cloud-Vue3-TypeScript](https://gitcode.com/yangzongzhuan/RuoYi-Cloud-Vue3/tree/typescript) |

## 附录 C：架构图与演示

### 架构图

<img src="https://oscimg.oschina.net/oscnet/up-82e9722ecb846786405a904bafcf19f73f3.png"/>

### 在线体验

- admin / admin123
- 演示地址：http://ruoyi.vip
- 文档地址：http://doc.ruoyi.vip

### 演示图

<table>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/cd1f90be5f2684f4560c9519c0f2a232ee8.jpg"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/1cbcf0e6f257c7d3a063c0e3f2ff989e4b3.jpg"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/up-8074972883b5ba0622e13246738ebba237a.png"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/up-9f88719cdfca9af2e58b352a20e23d43b12.png"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/up-39bf2584ec3a529b0d5a3b70d15c9b37646.png"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/up-4148b24f58660a9dc347761e4cf6162f28f.png"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/up-b2d62ceb95d2dd9b3fbe157bb70d26001e9.png"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/up-d67451d308b7a79ad6819723396f7c3d77a.png"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/5e8c387724954459291aafd5eb52b456f53.jpg"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/644e78da53c2e92a95dfda4f76e6d117c4b.jpg"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/up-837a0d02977eebf6dbf854c8450293c937.png"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/up-49003ed83f60f633e7153609a53a2b644f7.png"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/up-d4fe726319ece268d4746602c39cffc0621.png"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/up-c195234bbcd30be6927f037a6755e6ab69c.png"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/up-ece3fd37a3d4bb75a3926e905a3c5629055.png"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/up-92ffb7f3835855cff100fa0f754a6be0d99.png"/></td>
    </tr>
    <tr>
        <td><img src="https://oscimg.oschina.net/oscnet/up-ff9e3066561574aca73005c5730c6a41f15.png"/></td>
        <td><img src="https://oscimg.oschina.net/oscnet/up-5e4daac0bb59612c5038448acbcef235e3a.png"/></td>
    </tr>
</table>

### 若依微服务交流群

QQ群： [![加入QQ群](https://img.shields.io/badge/已满-42799195-blue.svg)](https://jq.qq.com/?_wv=1027&k=yqInfq0S) [![加入QQ群](https://img.shields.io/badge/已满-170157040-blue.svg)](https://jq.qq.com/?_wv=1027&k=Oy1mb3p8) [![加入QQ群](https://img.shields.io/badge/已满-130643120-blue.svg)](https://jq.qq.com/?_wv=1027&k=rvxkJtXK) [![加入QQ群](https://img.shields.io/badge/已满-225920371-blue.svg)](https://jq.qq.com/?_wv=1027&k=0Ck3PvTe) [![加入QQ群](https://img.shields.io/badge/已满-201705537-blue.svg)](https://jq.qq.com/?_wv=1027&k=FnHHP4TT) [![加入QQ群](https://img.shields.io/badge/已满-236543183-blue.svg)](https://jq.qq.com/?_wv=1027&k=qdT1Ojpz) [![加入QQ群](https://img.shields.io/badge/已满-213618602-blue.svg)](https://jq.qq.com/?_wv=1027&k=nw3OiyXs) [![加入QQ群](https://img.shields.io/badge/已满-148794840-blue.svg)](https://jq.qq.com/?_wv=1027&k=kiU5WDls) [![加入QQ群](https://img.shields.io/badge/已满-118752664-blue.svg)](https://jq.qq.com/?_wv=1027&k=MtBy6YfT) [![加入QQ群](https://img.shields.io/badge/已满-101038945-blue.svg)](https://jq.qq.com/?_wv=1027&k=FqImHgH2) [![加入QQ群](https://img.shields.io/badge/已满-128355254-blue.svg)](https://jq.qq.com/?_wv=1027&k=G4jZ4EtdT50PhnMBudTnEwgonxkXOscJ) [![加入QQ群](https://img.shields.io/badge/已满-179219821-blue.svg)](https://jq.qq.com/?_wv=1027&k=irnwcXhbLOQEv1g-TwGifjNTA_f4wZiA) [![加入QQ群](https://img.shields.io/badge/已满-158753145-blue.svg)](https://jq.qq.com/?_wv=1027&k=lx1uEdEDuxeM7rUvF3qmlFdqKqdJ5Z-R)
点击按钮入群。