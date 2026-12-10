-- Step 1: 简历异步结构化解析管线增量迁移
-- 适用：MySQL 8.x，原 HRRMS 库（含 R2/本地存储与招聘流程）

ALTER TABLE `resume`
  ADD COLUMN `file_sha256` VARCHAR(64) NULL COMMENT '文件 SHA-256 哈希，用于去重与解析复用' AFTER `file_type`,
  ADD COLUMN `structured_json` JSON NULL COMMENT '强类型结构化解析结果 JSON' AFTER `skills`,
  ADD COLUMN `highest_degree` VARCHAR(32) NULL COMMENT '最高学历（如 BACHELOR/MASTER/PHD/ASSOCIATE/OTHER）' AFTER `structured_json`,
  ADD COLUMN `years_of_experience` DECIMAL(4,1) NULL COMMENT '估算工作年限' AFTER `highest_degree`,
  ADD COLUMN `normalized_skills` JSON NULL COMMENT '归一化去重后的技能标签 JSON 数组' AFTER `years_of_experience`,
  ADD INDEX `idx_resume_file_sha256` (`file_sha256`);

CREATE TABLE IF NOT EXISTS `resume_parse_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `resume_id` BIGINT NOT NULL COMMENT '关联简历ID',
  `file_sha256` VARCHAR(64) NULL COMMENT '简历文件SHA-256',
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PARSING/SUCCEEDED/FAILED/DEAD',
  `attempt_count` INT NOT NULL DEFAULT 0 COMMENT '已尝试次数',
  `max_attempts` INT NOT NULL DEFAULT 3 COMMENT '最大尝试次数',
  `lease_expire_at` DATETIME NULL COMMENT '执行租约过期时间，超时自动回收',
  `next_retry_at` DATETIME NULL COMMENT '下次允许执行/重试时间',
  `cache_hit` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否命中SHA-256缓存复用',
  `error_code` VARCHAR(64) NULL COMMENT '错误码（如 SCANNED_PDF_UNSUPPORTED / LLM_TIMEOUT / SCHEMA_INVALID）',
  `error_message` VARCHAR(1000) NULL COMMENT '失败详情',
  `trace_id` VARCHAR(64) NOT NULL COMMENT '全链路追踪ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_task_resume_status` (`resume_id`, `status`),
  INDEX `idx_task_poll` (`status`, `next_retry_at`),
  INDEX `idx_task_lease` (`status`, `lease_expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历异步解析任务表';

CREATE TABLE IF NOT EXISTS `llm_call_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `trace_id` VARCHAR(64) NOT NULL COMMENT '追踪ID',
  `task_id` BIGINT NULL COMMENT '关联解析任务ID',
  `resume_id` BIGINT NULL COMMENT '关联简历ID',
  `scene` VARCHAR(32) NOT NULL COMMENT '调用场景：RESUME_PARSE / SELF_REPAIR',
  `prompt_version` VARCHAR(32) NOT NULL COMMENT 'Prompt版本号，如 resume-parse-v2',
  `model` VARCHAR(64) NOT NULL COMMENT '模型名称',
  `input_tokens` INT NULL COMMENT '输入Token数',
  `output_tokens` INT NULL COMMENT '输出Token数',
  `total_tokens` INT NULL COMMENT '总Token数',
  `latency_ms` BIGINT NOT NULL COMMENT '单次模型调用耗时(ms)',
  `repair_attempt` INT NOT NULL DEFAULT 0 COMMENT '第几次修复（0=首次抽取，1/2=自修复）',
  `success` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '本次调用及校验是否成功',
  `error_type` VARCHAR(64) NULL COMMENT '错误类型',
  `error_message` VARCHAR(1000) NULL COMMENT '错误信息',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_llm_trace` (`trace_id`),
  INDEX `idx_llm_task` (`task_id`),
  INDEX `idx_llm_resume` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='LLM调用可观测日志表';