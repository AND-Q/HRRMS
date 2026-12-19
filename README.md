# HRRMS

HRRMS（Human Resources Recruitment Management System）是一个基于 Spring Cloud、Spring AI 与 Vue 3 的人力资源招聘管理系统，覆盖岗位发布、投递申请、异步简历解析、面试安排、录用管理和招聘统计等全流程。

## 功能概览

- **用户与权限**：HR 与应聘者注册登录，密码使用 PBKDF2 哈希；网关统一做 JWT 验签与 `tokenVersion` 校验，并拦截内部接口路径
- **岗位管理**：岗位发布、草稿/发布/关闭状态流转与分页查询
- **简历管理**：支持 PDF / Word 上传、本地存储与 Cloudflare R2 切换、下载与筛选
- **异步 AI 简历解析**：基于 MySQL 任务表与专用线程池异步执行，支持 SHA-256 去重复用、租约超时回收、指数退避重试，以及 Spring AI + DeepSeek 结构化抽取
- **投递与申请流程**：应聘者岗位投递、简历绑定与全流程状态跟踪
- **面试与录用管理**：面试安排与结果登记，Offer 状态流转、合同与入职材料跟踪
- **招聘统计**：基于 OpenFeign 聚合岗位维度的简历、面试与录用统计数据

## 系统架构

```mermaid
flowchart TB
    FE["hrrms-frontend :3000（Vue 3：HR 端 / 应聘者端）"]
    GW["hrrms-gateway :8081（统一路由 / JWT 验签 / tokenVersion）"]

    subgraph Services["业务微服务（OpenFeign 服务间调用）"]
        USER["hrrms-user :9001"]
        JOB["hrrms-job :9002"]
        RESUME["hrrms-resume :9003"]
        INTERVIEW["hrrms-interview :9004"]
        HIRE["hrrms-hire :9005"]
        STAT["hrrms-statistics :9006"]
        APP["hrrms-application :9007"]
    end

    NACOS["Nacos :8848（服务注册与配置）"]
    MYSQL["MySQL 8（业务数据 / 解析任务表 / 调用日志）"]
    LLM["DeepSeek API（Spring AI 结构化抽取）"]
    STORAGE["Cloudflare R2 / 本地存储"]

    FE --> GW
    GW --> Services
    GW -.-> NACOS
    Services -.-> NACOS
    Services --> MYSQL
    RESUME --> LLM
    RESUME --> STORAGE
```

## 异步简历解析

针对同步调用大模型耗时长、重复提交解析及进程中断卡死的问题，简历解析采用 **MySQL 任务表（`resume_parse_task`）+ 专用线程池 + 定时巡检** 实现，不额外引入 MQ 中间件：

```mermaid
flowchart LR
    SUBMIT["提交解析（HTTP 202）"] --> CHECK{"活跃任务或 SHA-256 命中?"}
    CHECK -->|是| HIT["幂等返回或复用结果（cache_hit）"]
    CHECK -->|否| PENDING["PENDING（写入任务表）"]
    PENDING -->|"原子抢占 + 120s 租约"| PARSING["PARSING（线程池执行）"]
    PARSING -->|"抽取与校验通过（CAS 写回）"| SUCCEEDED["SUCCEEDED（回写 JSON 与旧字段）"]
    PARSING -->|"可重试异常 / 租约超时回收"| RETRY{"未达最大重试次数（3 次）?"}
    RETRY -->|"是（退避 30s / 120s / 300s）"| PENDING
    RETRY -->|否| DEAD["DEAD（标记解析失败）"]
    PARSING -->|"不可重试错误（如扫描件）"| DEAD
```

- **去重与缓存复用**：上传时计算文件 SHA-256；提交解析时对进行中任务幂等返回，若命中已有同 SHA-256 解析结果（且非 `force=true`）则直接复用，避免重复调用大模型。
- **超时回收与防覆盖**：Worker 通过数据库原子 `UPDATE` 抢占任务并设置 120s 租约；定时任务每 30s 巡检回收过期租约，结果写回时以 `attempt_count` 做条件更新（CAS），防止慢 Worker 覆盖新结果。
- **结构化抽取与兼容回填**：通过 Spring AI `BeanOutputConverter` 约束 JSON Schema（`temperature=0.0`），校验失败时自动携带错误信息回喂修复（最多 2 轮），记录 `llm_call_log`，并同步回填 `candidate_name`、`phone`、`skills` 等原有字段保证列表查询兼容。

## 模块说明

| 模块 | 端口 | 说明 |
|---|---:|---|
| `hrrms-gateway` | 8081 | WebFlux 网关、统一路由、JWT 与 `tokenVersion` 鉴权 |
| `hrrms-user` | 9001 | 用户注册登录、PBKDF2 密码校验、`tokenVersion` 管理 |
| `hrrms-job` | 9002 | 岗位管理 |
| `hrrms-resume` | 9003 | 简历上传、本地 / R2 存储、异步 AI 解析 |
| `hrrms-interview` | 9004 | 面试管理 |
| `hrrms-hire` | 9005 | Offer、合同与入职材料管理 |
| `hrrms-statistics` | 9006 | 招聘统计（OpenFeign 聚合） |
| `hrrms-application` | 9007 | 投递与申请流程 |
| `hrrms-common` | - | 通用返回体、异常、认证与密码工具 |
| `hrrms-frontend` | 3000 | Vue 3 前端（HR 端 + 应聘者端） |

## 技术栈

- **后端**：Java 21、Spring Boot 3.4.7、Spring Cloud 2024.0.1、Spring Cloud Alibaba 2023.0.3.3
- **微服务组件**：Spring Cloud Gateway（WebFlux）、Nacos、OpenFeign、LoadBalancer
- **AI 与文档解析**：Spring AI 1.0.0-M6、DeepSeek（OpenAI 兼容接口）、Apache PDFBox、Apache POI
- **数据与存储**：MySQL 8、MyBatis-Plus 3.5.12、Cloudflare R2（AWS S3 SDK）/ 本地文件存储
- **前端**：Vue 3、Vue Router、Element Plus、Vite、Axios

## 快速开始

### 1. 环境准备

- JDK 21
- Maven 3.9+
- Node.js 18+
- MySQL 8+
- Nacos 2.x（默认 `localhost:8848`）

### 2. 配置环境变量

```bash
cp .env.example .env
```

编辑 `.env`，核心变量如下：

```bash
DB_PASSWORD=你的 MySQL 密码
AUTH_SECRET=至少 32 位随机字符串
HRRMS_SERVICE_HOST=127.0.0.1
MY_BASE_URL=OpenAI 兼容接口地址
MY_API_KEY=接口密钥
MY_MODEL=模型名称
FILE_STORAGE_TYPE=local   # 代码默认值为 r2；本地运行不配 R2 时请设为 local
```

使用 Cloudflare R2 时，设置 `FILE_STORAGE_TYPE=r2` 并配置 `R2_ACCOUNT_ID`、`R2_ACCESS_KEY_ID`、`R2_SECRET_ACCESS_KEY`。

在启动服务的终端先加载环境变量：

```bash
set -a
source .env
set +a
```

### 3. 初始化数据库

新建数据库并导入全量脚本：

```bash
mysql -h127.0.0.1 -uroot -p -e "CREATE DATABASE IF NOT EXISTS hrrms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -h127.0.0.1 -uroot -p hrrms < sql/hrrms.sql
```

已有旧库升级异步解析表结构：

```bash
mysql -h127.0.0.1 -uroot -p hrrms < sql/migration_step1_async_parse.sql
```

### 4. 构建与测试

先将多模块（含 `hrrms-common`）安装到本地 Maven 仓库：

```bash
mvn clean test
mvn clean install -DskipTests
```

### 5. 启动后端服务

确认 MySQL 与 Nacos 已启动后，依次启动业务服务，最后启动网关：

```bash
mvn -pl hrrms-user spring-boot:run
mvn -pl hrrms-job spring-boot:run
mvn -pl hrrms-resume spring-boot:run
mvn -pl hrrms-interview spring-boot:run
mvn -pl hrrms-hire spring-boot:run
mvn -pl hrrms-statistics spring-boot:run
mvn -pl hrrms-application spring-boot:run
mvn -pl hrrms-gateway spring-boot:run
```

### 6. 启动前端

```bash
cd hrrms-frontend
npm install
npm run dev
```

默认访问 `http://localhost:3000`，接口请求经网关 `http://localhost:8081/api` 转发。

## 测试与构建

- **后端单元测试**：共 67 个单元测试（覆盖认证工具、核心业务与异步简历解析管线），执行 `mvn test` 全部通过。
- **前端构建**：在 `hrrms-frontend` 目录下执行 `npm run build` 完成生产构建。

## 安全说明

- 禁止提交真实 `.env`、数据库密码、大模型 API Key、R2 密钥或真实简历文件。
- 下游业务服务默认仅绑定 `127.0.0.1`，外部流量统一经网关进入。
- `sql/hrrms.sql` 中的账号、手机号、邮箱与简历内容均为脱敏示例数据。

## License

本项目仅用于学习和研究。
