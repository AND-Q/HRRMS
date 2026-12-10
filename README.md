# HRRMS

HRRMS 是一个基于 Spring Cloud 微服务架构的招聘管理系统，覆盖岗位发布、简历解析、面试安排、录用管理和招聘统计等流程。

公开仓库：<https://github.com/AND-Q/HRRMS>

## 功能概览

- **用户与权限**：HR / 应聘者注册登录，网关统一验签与 `tokenVersion` 校验
- **岗位管理**：岗位发布、状态流转、分页查询
- **简历管理**：PDF / Word 上传、本地或 Cloudflare R2 存储、SHA-256 去重
- **AI 简历解析**：Spring AI + DeepSeek 结构化抽取，异步任务表、租约、退避重试、自修复
- **面试管理**：面试安排、结果登记、状态跟踪
- **录用管理**：Offer 状态流转、合同与入职材料跟踪
- **申请流程**：应聘者投递、申请状态查询
- **统计报表**：岗位维度的简历、面试、录用统计

## 架构

![HRRMS 架构图](docs/images/architecture.svg)

```text
Vue 3 + Element Plus
        │
        ▼
hrrms-gateway :8081        JWT 验签 / tokenVersion / 路由
        │
        ├── hrrms-user :9001
        ├── hrrms-job :9002
        ├── hrrms-resume :9003      异步解析 / R2 或本地存储
        ├── hrrms-interview :9004
        ├── hrrms-hire :9005
        ├── hrrms-statistics :9006
        └── hrrms-application :9007
        │
        ├── MySQL 8
        └── Nacos（注册 / 配置）
```

## 模块

| 模块 | 端口 | 说明 |
|---|---:|---|
| `hrrms-gateway` | 8081 | WebFlux 网关、JWT 验签、路由 |
| `hrrms-user` | 9001 | 用户、登录、token 版本管理 |
| `hrrms-job` | 9002 | 岗位管理 |
| `hrrms-resume` | 9003 | 简历上传、存储、异步 AI 解析 |
| `hrrms-interview` | 9004 | 面试管理 |
| `hrrms-hire` | 9005 | Offer / 合同 / 入职材料 |
| `hrrms-statistics` | 9006 | 招聘统计 |
| `hrrms-application` | 9007 | 投递与申请流程 |
| `hrrms-common` | - | 通用返回体、异常、认证工具 |
| `hrrms-frontend` | 3000 | Vue 3 管理端 |

## 技术栈

- Java 21、Spring Boot 3.4.7、Spring Cloud 2024.0.1、Spring Cloud Alibaba 2023.0.3.3
- Spring AI 1.0.0-M6、DeepSeek / OpenAI 兼容接口
- MyBatis-Plus 3.5.12、MySQL 8
- Nacos、OpenFeign、Cloudflare R2（S3 兼容）
- Vue 3、Element Plus、Vite、Axios、ECharts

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

编辑 `.env`，至少配置：

```bash
DB_PASSWORD=你的 MySQL 密码
AUTH_SECRET=至少 32 位随机字符串
HRRMS_SERVICE_HOST=127.0.0.1
MY_BASE_URL=OpenAI 兼容接口地址
MY_API_KEY=接口密钥
MY_MODEL=模型名称
FILE_STORAGE_TYPE=local   # 或 r2
```

使用 R2 时额外配置 `R2_ACCOUNT_ID`、`R2_ACCESS_KEY_ID`、`R2_SECRET_ACCESS_KEY`。

每个启动服务的终端先加载：

```bash
set -a
source .env
set +a
```

### 3. 初始化数据库

新库：

```bash
mysql -h127.0.0.1 -uroot -p hrrms < sql/hrrms.sql
```

已有旧库：

```bash
mysql -h127.0.0.1 -uroot -p hrrms < sql/migration_step1_async_parse.sql
```

### 4. 构建与测试

```bash
mvn clean test
mvn clean package -DskipTests
```

### 5. 启动后端

启动 Nacos 与 MySQL 后，依次启动各业务服务，最后启动网关。例如：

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

默认访问 `http://localhost:3000`，接口经网关 `http://localhost:8081/api` 转发。

## 验证

```text
mvn test
Tests run: 67, Failures: 0, Errors: 0
BUILD SUCCESS
```

前端：

```bash
cd hrrms-frontend
npm run build
```

## 安全说明

- 不提交真实 `.env`、数据库密码、API Key、R2 密钥或简历文件。
- 下游服务默认只监听 `127.0.0.1`，通过网关访问。
- 演示 SQL 中的用户、手机号、邮箱和简历数据均为示例数据。

## License

本项目仅用于学习和研究。