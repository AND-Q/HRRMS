-- Patch: add real job application records and make application detail view application-centric.
-- Safe to run on an existing HRRMS database.

CREATE TABLE IF NOT EXISTS `job_application` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `candidate_id` bigint NOT NULL COMMENT '候选人ID',
  `job_id` bigint NOT NULL COMMENT '岗位ID',
  `resume_id` bigint DEFAULT NULL COMMENT '绑定的简历ID',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'applied' COMMENT '申请状态',
  `apply_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_job_application_candidate_job` (`candidate_id`,`job_id`) USING BTREE,
  KEY `idx_job_application_candidate_id` (`candidate_id`) USING BTREE,
  KEY `idx_job_application_job_id` (`job_id`) USING BTREE,
  KEY `idx_job_application_resume_id` (`resume_id`) USING BTREE,
  KEY `idx_job_application_status` (`status`) USING BTREE,
  KEY `idx_job_application_apply_time` (`apply_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='岗位申请表';

INSERT INTO `job_application` (`candidate_id`,`job_id`,`resume_id`,`status`,`apply_time`,`create_time`,`update_time`)
SELECT
  `r`.`candidate_id`,
  `r`.`job_id`,
  `r`.`id`,
  'applied',
  `r`.`create_time`,
  `r`.`create_time`,
  COALESCE(`r`.`update_time`, `r`.`create_time`)
FROM `resume` `r`
WHERE `r`.`candidate_id` IS NOT NULL
  AND `r`.`job_id` IS NOT NULL
ON DUPLICATE KEY UPDATE
  `resume_id` = COALESCE(`job_application`.`resume_id`, VALUES(`resume_id`)),
  `apply_time` = LEAST(`job_application`.`apply_time`, VALUES(`apply_time`)),
  `update_time` = GREATEST(`job_application`.`update_time`, VALUES(`update_time`));

CREATE OR REPLACE VIEW `v_application_detail` AS
SELECT
  CONCAT('A', `ja`.`id`) AS `id`,
  `ja`.`candidate_id` AS `candidate_id`,
  COALESCE(`u`.`name`, `r`.`candidate_name`) AS `candidate_name`,
  `ja`.`job_id` AS `job_id`,
  COALESCE(`j`.`job_title`, '申请职位') AS `job_title`,
  COALESCE(`j`.`department_name`, '待确认') AS `department_name`,
  COALESCE(`j`.`work_location`, '待确认') AS `work_location`,
  CASE
    WHEN `o`.`offer_status` = 1 THEN 'accepted'
    WHEN `o`.`offer_status` = 2 THEN 'declined'
    WHEN `i`.`interview_status` = 1 AND `i`.`interview_result` = 1 THEN 'interviewed_access'
    WHEN `i`.`interview_status` = 1 AND `i`.`interview_result` = 0 THEN 'interviewed_rejected'
    WHEN `i`.`id` IS NOT NULL AND `i`.`interview_status` = 0 THEN 'interview_pending'
    ELSE `ja`.`status`
  END AS `status`,
  CASE
    WHEN `o`.`offer_status` = 1 THEN '已接受'
    WHEN `o`.`offer_status` = 2 THEN '已拒绝'
    WHEN `i`.`interview_status` = 1 AND `i`.`interview_result` = 1 THEN '面试通过'
    WHEN `i`.`interview_status` = 1 AND `i`.`interview_result` = 0 THEN '面试未过'
    WHEN `i`.`id` IS NOT NULL AND `i`.`interview_status` = 0 THEN '待面试'
    WHEN `ja`.`status` = 'applied' THEN '已申请'
    ELSE '未知'
  END AS `status_display`,
  `ja`.`apply_time` AS `apply_time`,
  `i`.`interview_time` AS `interview_time`,
  `o`.`start_date` AS `start_date`,
  `ja`.`resume_id` AS `resume_id`,
  `i`.`id` AS `interview_id`,
  `o`.`id` AS `offer_id`,
  `r`.`candidate_name` AS `resume_candidate_name`,
  `r`.`phone` AS `candidate_phone`,
  `r`.`education_background` AS `education_background`,
  `r`.`work_experience` AS `work_experience`,
  `r`.`skills` AS `skills`,
  `i`.`interview_location` AS `interview_location`,
  `hr`.`name` AS `interviewer`,
  `i`.`comments` AS `comments`,
  `i`.`interview_result` AS `interview_result`,
  `o`.`salary` AS `salary`,
  `o`.`offer_status` AS `offer_status`,
  `o`.`contract_signed` AS `contract_signed`,
  `o`.`documents_submitted` AS `documents_submitted`,
  `ja`.`create_time` AS `create_time`,
  COALESCE(`o`.`update_time`, `i`.`update_time`, `r`.`update_time`, `ja`.`update_time`) AS `update_time`
FROM `job_application` `ja`
LEFT JOIN `resume` `r` ON `ja`.`resume_id` = `r`.`id`
LEFT JOIN `user` `u` ON `ja`.`candidate_id` = `u`.`id`
LEFT JOIN `job` `j` ON `ja`.`job_id` = `j`.`id`
LEFT JOIN `interview` `i` ON `ja`.`resume_id` = `i`.`resume_id` AND `ja`.`job_id` = `i`.`position_id`
LEFT JOIN `user` `hr` ON `i`.`interviewer_id` = `hr`.`id`
LEFT JOIN `offer` `o` ON `i`.`id` = `o`.`offer_id`
WHERE `ja`.`candidate_id` IS NOT NULL
ORDER BY COALESCE(`o`.`update_time`, `i`.`update_time`, `r`.`update_time`, `ja`.`update_time`) DESC;
