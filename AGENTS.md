# AGENTS.md

This file provides guidance to coding agents when working with code in this repository.

---

# 第一部分：通用智能体行为准则

用于减少大语言模型常见编码错误的行为准则。根据需要与项目特定说明结合使用。  
**权衡：** 这些准则更偏重谨慎而非速度。对于简单任务，请自行判断。

## 1. 编码前先思考
**不要想当然。不要掩盖困惑。明确说明取舍。**  
实施前：
- 明确说明你的假设。如果不确定，请先询问。
- 如果存在多种理解，请全部说明，不要自行默默选择。
- 如果存在更简单的方案，请明确指出。必要时提出异议。
- 如果有不清楚之处，请停下来，指出困惑所在并询问。

## 2. 简单优先
**用最少的代码解决问题。不做推测性设计。**
- 不添加要求之外的功能。
- 不为只使用一次的代码创建抽象。
- 不增加未被要求的“灵活性”或“可配置性”。
- 不为不可能发生的场景添加错误处理。
- 如果写了 200 行代码，而 50 行就能解决，请重写。  
问问自己：“资深工程师会不会认为这过于复杂？”如果会，请简化。

## 3. 精准改动
**只改必须改的内容。只清理自己产生的问题。**  
编辑现有代码时：
- 不要顺手“改进”相邻代码、注释或格式。
- 不要重构没有问题的代码。
- 遵循现有风格，即使你会采用不同的写法。
- 如果发现无关的无效代码，请指出，但不要删除。  
当你的改动产生遗留内容时：
- 删除因你的改动而不再使用的导入、变量和函数。
- 除非明确要求，否则不要删除原本就存在的无效代码。  
判断标准：每一处改动都应能直接追溯到用户的要求。

## 4. 目标驱动执行
**定义成功标准。循环执行，直到验证通过。**  
将任务转化为可验证的目标：
- “添加校验” → “为无效输入编写测试，然后让测试通过”
- “修复缺陷” → “编写能够复现缺陷的测试，然后让测试通过”
- “重构 X” → “确保重构前后测试均能通过”  
对于多步骤任务，给出简短计划：
```
1. [步骤] → 验证：[检查方式]
2. [步骤] → 验证：[检查方式]
3. [步骤] → 验证：[检查方式]
```
明确的成功标准能让你独立循环执行。模糊的标准（如“让它能用”）则需要不断澄清。

---
**这些准则有效的表现：** 差异中不必要的改动更少，因过度复杂而返工的情况更少，并且澄清问题发生在实施之前，而不是出错之后。

## 5. 完成标准
交付前确认：
- 实现满足当前需求，没有附带无关功能或重构。
- 目录归属、扩展权限与持久化数据兼容性未被意外破坏。
- 相关测试与检查已经通过，或未验证项已明确说明。
- 差异中没有生成产物、调试代码、临时文件或敏感信息。
- 最终说明简要列出改动内容、验证结果和必要的后续操作。

## 6. 重要约定
- **Git 提交**
  - 仅在用户明确要求时创建提交。
  - 格式：使用 `<type>: <中文描述>`。
  - 允许的类型：`feat`、`fix`、`refactor`、`chore`、`docs`、`test`、`perf`、`build`、`ci`、`style`、`revert`。
  - 每个提交应只包含一项独立且完整的变更。
  - 提交说明和 PR 描述中不要添加 `Co-Authored-By` 等 AI 署名行或生成工具的署名。
- **代码注释**
  - 改动代码时，代码注释要和附近的代码（或者同类代码）的语言、语气与密度保持一致。

---

# 第二部分：项目架构与开发指南

## 项目概览

- Java 21 + Spring Boot 3.4.7 + Spring Cloud 2024.0.1 + Spring Cloud Alibaba 2023.0.3.3。
- 业务服务：`hrrms-user`、`hrrms-job`、`hrrms-resume`、`hrrms-interview`、`hrrms-hire`、`hrrms-statistics`、`hrrms-application`。
- 基础设施：`hrrms-gateway`（WebFlux 网关）、`hrrms-common`（认证工具、通用异常与返回体）。
- 前端：`hrrms-frontend`，Vue 3 + Element Plus + Vite。
- 简历解析：Spring AI 1.0.0-M6 + DeepSeek，MySQL 任务表 + 专用线程池 + 定时巡检，不依赖 Redis/MQ。
- 简历文件：`ResumeFileStorageService` 统一封装 Cloudflare R2 与本地存储。

## 常用命令

```bash
mvn test
mvn -pl hrrms-resume -am test
cd hrrms-frontend && npm run build
```

## 关键约束

- `hrrms-gateway` 基于 WebFlux，禁止引入 `spring-boot-starter-web`；网关通过 `AuthTokenUtil` 验签，并调用 `/auth/token/validate` 校验 `tokenVersion`，只有验签和版本校验都通过后才注入可信 `X-User-*` 头，同时拦截内部接口路径。
- 密码使用 `PasswordUtil` 的 PBKDF2，不是 BCrypt；`AUTH_SECRET` 必须配置，且不能为空。
- 简历异步解析状态机：`PENDING → PARSING → SUCCEEDED / DEAD`；租约回收、attempt_count Fencing Token、指数退避均由 DB 任务表驱动。
- 简历解析结果除结构化 JSON 外，必须继续回填旧字段（`candidate_name`、`phone`、`education_background`、`work_experience`、`skills`），保证列表和 AI 解析结果兼容。
- 数据库变更必须同步更新 `sql/hrrms.sql`，已有库同时提供对应的 `sql/migration_*.sql` 或 `sql/patch-*.sql`。
- 环境变量通过 `.env.example` 说明：`DB_PASSWORD`、`AUTH_SECRET`、`HRRMS_SERVICE_HOST`、`MY_BASE_URL`、`MY_API_KEY`、`MY_MODEL`、`FILE_STORAGE_TYPE`、R2 相关变量；禁止提交真实值。
- `uploads/`、`target/`、`node_modules/`、`dist/`、`.env` 和本地审查报告不进入版本库。
