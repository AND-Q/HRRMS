-- Patch: add database-level referential integrity for core recruitment records.
-- Run the preflight SELECTs first. Any non-zero count means the existing data
-- must be fixed before adding the corresponding constraint.

DELIMITER $$

DROP PROCEDURE IF EXISTS `hrrms_add_column_if_missing`$$
CREATE PROCEDURE `hrrms_add_column_if_missing`(
  IN p_table_name VARCHAR(64),
  IN p_column_name VARCHAR(64),
  IN p_column_definition TEXT
)
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM `information_schema`.`columns`
    WHERE `table_schema` = DATABASE()
      AND `table_name` = p_table_name
      AND `column_name` = p_column_name
  ) THEN
    SET @ddl = CONCAT('ALTER TABLE `', p_table_name, '` ADD COLUMN ', p_column_definition);
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$

DELIMITER ;

CALL `hrrms_add_column_if_missing`(
  'user',
  'token_version',
  '`token_version` int NOT NULL DEFAULT ''0'' COMMENT ''登录令牌版本'' AFTER `user_type`'
);

DROP PROCEDURE IF EXISTS `hrrms_add_column_if_missing`;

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
  UNIQUE KEY `uk_job_application_resume_job` (`resume_id`,`job_id`) USING BTREE,
  KEY `idx_job_application_candidate_id` (`candidate_id`) USING BTREE,
  KEY `idx_job_application_job_id` (`job_id`) USING BTREE,
  KEY `idx_job_application_resume_id` (`resume_id`) USING BTREE,
  KEY `idx_job_application_resume_candidate_job` (`resume_id`,`candidate_id`,`job_id`) USING BTREE,
  KEY `idx_job_application_status` (`status`) USING BTREE,
  KEY `idx_job_application_apply_time` (`apply_time`) USING BTREE,
  CONSTRAINT `chk_job_application_status` CHECK (`status` IN ('applied','pending_resume','interview_pending','interviewed','interviewed_access','interviewed_rejected','hired','rejected','accepted','declined'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='岗位申请表';

UPDATE `job_application` `ja`
JOIN `resume` `r`
  ON `ja`.`candidate_id` = `r`.`candidate_id`
 AND `ja`.`job_id` = `r`.`job_id`
SET `ja`.`resume_id` = COALESCE(`ja`.`resume_id`, `r`.`id`),
    `ja`.`update_time` = GREATEST(`ja`.`update_time`, COALESCE(`r`.`update_time`, `r`.`create_time`))
WHERE `r`.`candidate_id` IS NOT NULL
  AND `r`.`job_id` IS NOT NULL;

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
  AND NOT EXISTS (
    SELECT 1
    FROM `job_application` `ja`
    WHERE `ja`.`candidate_id` = `r`.`candidate_id`
      AND `ja`.`job_id` = `r`.`job_id`
  );

ALTER TABLE `interview`
  MODIFY COLUMN `interview_result` tinyint DEFAULT NULL COMMENT '面试结果：NULL-未评定，0-不通过，1-通过';

UPDATE `interview`
SET `interview_result` = NULL
WHERE `interview_status` = 0;

UPDATE `offer`
SET `contract_signed` = 0,
    `documents_submitted` = 0
WHERE `offer_status` <> 1;

SELECT 'orphan_job_recruiter' AS check_name, COUNT(*) AS invalid_count
FROM `job` `j`
LEFT JOIN `user` `u` ON `j`.`recruiter_id` = `u`.`id`
WHERE `u`.`id` IS NULL;

SELECT 'invalid_user_type' AS check_name, COUNT(*) AS invalid_count
FROM `user`
WHERE `user_type` NOT IN (0,1);

SELECT 'invalid_user_token_version' AS check_name, COUNT(*) AS invalid_count
FROM `user`
WHERE `token_version` < 0;

SELECT 'duplicate_application_resume_job' AS check_name, COUNT(*) AS invalid_count
FROM (
  SELECT `resume_id`, `job_id`
  FROM `job_application`
  WHERE `resume_id` IS NOT NULL
  GROUP BY `resume_id`, `job_id`
  HAVING COUNT(*) > 1
) `duplicates`;

SELECT 'duplicate_application_candidate_job' AS check_name, COUNT(*) AS invalid_count
FROM (
  SELECT `candidate_id`, `job_id`
  FROM `job_application`
  GROUP BY `candidate_id`, `job_id`
  HAVING COUNT(*) > 1
) `duplicates`;

SELECT 'invalid_job_status' AS check_name, COUNT(*) AS invalid_count
FROM `job`
WHERE `status` NOT IN (1,2,3);

SELECT 'invalid_job_recruitment_count' AS check_name, COUNT(*) AS invalid_count
FROM `job`
WHERE `recruitment_count` <= 0;

SELECT 'invalid_job_salary_range' AS check_name, COUNT(*) AS invalid_count
FROM `job`
WHERE (`salary_min` IS NOT NULL AND `salary_min` < 0)
   OR (`salary_max` IS NOT NULL AND `salary_max` < 0)
   OR (`salary_min` IS NOT NULL AND `salary_max` IS NOT NULL AND `salary_min` > `salary_max`);

SELECT 'orphan_resume_candidate' AS check_name, COUNT(*) AS invalid_count
FROM `resume` `r`
LEFT JOIN `user` `u` ON `r`.`candidate_id` = `u`.`id`
WHERE `r`.`candidate_id` IS NOT NULL AND `u`.`id` IS NULL;

SELECT 'orphan_resume_job' AS check_name, COUNT(*) AS invalid_count
FROM `resume` `r`
LEFT JOIN `job` `j` ON `r`.`job_id` = `j`.`id`
WHERE `r`.`job_id` IS NOT NULL AND `j`.`id` IS NULL;

SELECT 'invalid_resume_parse_flags' AS check_name, COUNT(*) AS invalid_count
FROM `resume`
WHERE (`is_parsed` IS NOT NULL AND `is_parsed` NOT IN (0,1))
   OR (`parse_status` IS NOT NULL AND `parse_status` NOT IN (0,1,2,3))
   OR (`file_size` IS NOT NULL AND `file_size` < 0);

SELECT 'orphan_application_candidate' AS check_name, COUNT(*) AS invalid_count
FROM `job_application` `ja`
LEFT JOIN `user` `u` ON `ja`.`candidate_id` = `u`.`id`
WHERE `u`.`id` IS NULL;

SELECT 'orphan_application_job' AS check_name, COUNT(*) AS invalid_count
FROM `job_application` `ja`
LEFT JOIN `job` `j` ON `ja`.`job_id` = `j`.`id`
WHERE `j`.`id` IS NULL;

SELECT 'invalid_application_status' AS check_name, COUNT(*) AS invalid_count
FROM `job_application`
WHERE `status` NOT IN (
  'applied',
  'pending_resume',
  'interview_pending',
  'interviewed',
  'interviewed_access',
  'interviewed_rejected',
  'hired',
  'rejected',
  'accepted',
  'declined'
);

SELECT 'mismatched_application_resume' AS check_name, COUNT(*) AS invalid_count
FROM `job_application` `ja`
LEFT JOIN `resume` `r`
  ON `ja`.`resume_id` = `r`.`id`
 AND `ja`.`candidate_id` = `r`.`candidate_id`
 AND `ja`.`job_id` = `r`.`job_id`
WHERE `ja`.`resume_id` IS NOT NULL AND `r`.`id` IS NULL;

SELECT 'orphan_interview_resume' AS check_name, COUNT(*) AS invalid_count
FROM `interview` `i`
LEFT JOIN `resume` `r` ON `i`.`resume_id` = `r`.`id`
WHERE `r`.`id` IS NULL;

SELECT 'orphan_interview_position' AS check_name, COUNT(*) AS invalid_count
FROM `interview` `i`
LEFT JOIN `job` `j` ON `i`.`position_id` = `j`.`id`
WHERE `j`.`id` IS NULL;

SELECT 'orphan_interview_interviewer' AS check_name, COUNT(*) AS invalid_count
FROM `interview` `i`
LEFT JOIN `user` `u` ON `i`.`interviewer_id` = `u`.`id`
WHERE `u`.`id` IS NULL;

SELECT 'invalid_interview_status_or_result' AS check_name, COUNT(*) AS invalid_count
FROM `interview`
WHERE `interview_status` IS NULL
   OR `interview_status` NOT IN (0,1)
   OR (`interview_result` IS NOT NULL AND `interview_result` NOT IN (0,1))
   OR (`interview_status` = 0 AND `interview_result` IS NOT NULL)
   OR (`interview_status` = 1 AND `interview_result` IS NULL);

SELECT 'missing_application_for_interview' AS check_name, COUNT(*) AS invalid_count
FROM `interview` `i`
LEFT JOIN `job_application` `ja`
  ON `i`.`resume_id` = `ja`.`resume_id`
 AND `i`.`position_id` = `ja`.`job_id`
WHERE `ja`.`id` IS NULL;

SELECT 'orphan_offer_interview' AS check_name, COUNT(*) AS invalid_count
FROM `offer` `o`
LEFT JOIN `interview` `i` ON `o`.`offer_id` = `i`.`id`
WHERE `i`.`id` IS NULL;

SELECT 'duplicate_offer_interview' AS check_name, COUNT(*) AS invalid_count
FROM (
  SELECT `offer_id`
  FROM `offer`
  GROUP BY `offer_id`
  HAVING COUNT(*) > 1
) `duplicates`;

SELECT 'invalid_offer_status_flags_or_salary' AS check_name, COUNT(*) AS invalid_count
FROM `offer`
WHERE `offer_status` NOT IN (0,1,2)
   OR `contract_signed` NOT IN (0,1)
   OR `documents_submitted` NOT IN (0,1)
   OR `salary` <= 0
   OR (`offer_status` <> 1 AND (`contract_signed` <> 0 OR `documents_submitted` <> 0));

SELECT 'interview_resume_position_mismatch' AS check_name, COUNT(*) AS invalid_count
FROM `interview` `i`
JOIN `resume` `r` ON `i`.`resume_id` = `r`.`id`
WHERE `r`.`job_id` IS NOT NULL AND `i`.`position_id` <> `r`.`job_id`;

SET @hrrms_fk_invalid_count = (
  SELECT COALESCE(SUM(`invalid_count`), 0)
  FROM (
    SELECT COUNT(*) AS `invalid_count`
    FROM `job` `j`
    LEFT JOIN `user` `u` ON `j`.`recruiter_id` = `u`.`id`
    WHERE `u`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*) FROM `user` WHERE `user_type` NOT IN (0,1)
    UNION ALL
    SELECT COUNT(*) FROM `user` WHERE `token_version` < 0
    UNION ALL
    SELECT COUNT(*) FROM (
      SELECT `resume_id`, `job_id`
      FROM `job_application`
      WHERE `resume_id` IS NOT NULL
      GROUP BY `resume_id`, `job_id`
      HAVING COUNT(*) > 1
    ) `duplicate_application_resume_job`
    UNION ALL
    SELECT COUNT(*) FROM (
      SELECT `candidate_id`, `job_id`
      FROM `job_application`
      GROUP BY `candidate_id`, `job_id`
      HAVING COUNT(*) > 1
    ) `duplicate_application_candidate_job`
    UNION ALL
    SELECT COUNT(*) FROM `job` WHERE `status` NOT IN (1,2,3)
    UNION ALL
    SELECT COUNT(*) FROM `job` WHERE `recruitment_count` <= 0
    UNION ALL
    SELECT COUNT(*) FROM `job`
    WHERE (`salary_min` IS NOT NULL AND `salary_min` < 0)
       OR (`salary_max` IS NOT NULL AND `salary_max` < 0)
       OR (`salary_min` IS NOT NULL AND `salary_max` IS NOT NULL AND `salary_min` > `salary_max`)
    UNION ALL
    SELECT COUNT(*)
    FROM `resume` `r`
    LEFT JOIN `user` `u` ON `r`.`candidate_id` = `u`.`id`
    WHERE `r`.`candidate_id` IS NOT NULL AND `u`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*)
    FROM `resume` `r`
    LEFT JOIN `job` `j` ON `r`.`job_id` = `j`.`id`
    WHERE `r`.`job_id` IS NOT NULL AND `j`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*) FROM `resume`
    WHERE (`is_parsed` IS NOT NULL AND `is_parsed` NOT IN (0,1))
       OR (`parse_status` IS NOT NULL AND `parse_status` NOT IN (0,1,2,3))
       OR (`file_size` IS NOT NULL AND `file_size` < 0)
    UNION ALL
    SELECT COUNT(*)
    FROM `job_application` `ja`
    LEFT JOIN `user` `u` ON `ja`.`candidate_id` = `u`.`id`
    WHERE `u`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*)
    FROM `job_application` `ja`
    LEFT JOIN `job` `j` ON `ja`.`job_id` = `j`.`id`
    WHERE `j`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*) FROM `job_application`
    WHERE `status` NOT IN ('applied','pending_resume','interview_pending','interviewed','interviewed_access','interviewed_rejected','hired','rejected','accepted','declined')
    UNION ALL
    SELECT COUNT(*)
    FROM `job_application` `ja`
    LEFT JOIN `resume` `r`
      ON `ja`.`resume_id` = `r`.`id`
     AND `ja`.`candidate_id` = `r`.`candidate_id`
     AND `ja`.`job_id` = `r`.`job_id`
    WHERE `ja`.`resume_id` IS NOT NULL AND `r`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*)
    FROM `interview` `i`
    LEFT JOIN `resume` `r` ON `i`.`resume_id` = `r`.`id`
    WHERE `r`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*)
    FROM `interview` `i`
    LEFT JOIN `job` `j` ON `i`.`position_id` = `j`.`id`
    WHERE `j`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*)
    FROM `interview` `i`
    LEFT JOIN `user` `u` ON `i`.`interviewer_id` = `u`.`id`
    WHERE `u`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*) FROM `interview`
    WHERE `interview_status` IS NULL
       OR `interview_status` NOT IN (0,1)
       OR (`interview_result` IS NOT NULL AND `interview_result` NOT IN (0,1))
       OR (`interview_status` = 0 AND `interview_result` IS NOT NULL)
       OR (`interview_status` = 1 AND `interview_result` IS NULL)
    UNION ALL
    SELECT COUNT(*)
    FROM `interview` `i`
    LEFT JOIN `job_application` `ja`
      ON `i`.`resume_id` = `ja`.`resume_id`
     AND `i`.`position_id` = `ja`.`job_id`
    WHERE `ja`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*)
    FROM `offer` `o`
    LEFT JOIN `interview` `i` ON `o`.`offer_id` = `i`.`id`
    WHERE `i`.`id` IS NULL
    UNION ALL
    SELECT COUNT(*) FROM (
      SELECT `offer_id`
      FROM `offer`
      GROUP BY `offer_id`
      HAVING COUNT(*) > 1
    ) `duplicate_offer_interview`
    UNION ALL
    SELECT COUNT(*) FROM `offer`
    WHERE `offer_status` NOT IN (0,1,2)
       OR `contract_signed` NOT IN (0,1)
       OR `documents_submitted` NOT IN (0,1)
       OR `salary` <= 0
       OR (`offer_status` <> 1 AND (`contract_signed` <> 0 OR `documents_submitted` <> 0))
    UNION ALL
    SELECT COUNT(*)
    FROM `interview` `i`
    JOIN `resume` `r` ON `i`.`resume_id` = `r`.`id`
    WHERE `r`.`job_id` IS NOT NULL AND `i`.`position_id` <> `r`.`job_id`
  ) `preflight`
);

DELIMITER $$

DROP PROCEDURE IF EXISTS `hrrms_abort_if_fk_preflight_failed`$$
CREATE PROCEDURE `hrrms_abort_if_fk_preflight_failed`(IN p_invalid_count BIGINT)
BEGIN
  IF p_invalid_count > 0 THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'core foreign key preflight failed; fix invalid_count rows before adding constraints';
  END IF;
END$$

DROP PROCEDURE IF EXISTS `hrrms_add_index_if_missing`$$
CREATE PROCEDURE `hrrms_add_index_if_missing`(
  IN p_table_name VARCHAR(64),
  IN p_index_name VARCHAR(64),
  IN p_index_definition TEXT
)
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM `information_schema`.`statistics`
    WHERE `table_schema` = DATABASE()
      AND `table_name` = p_table_name
      AND `index_name` = p_index_name
  ) THEN
    SET @ddl = CONCAT('ALTER TABLE `', p_table_name, '` ADD ', p_index_definition);
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$

DROP PROCEDURE IF EXISTS `hrrms_add_fk_if_missing`$$
CREATE PROCEDURE `hrrms_add_fk_if_missing`(
  IN p_table_name VARCHAR(64),
  IN p_constraint_name VARCHAR(64),
  IN p_constraint_definition TEXT
)
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM `information_schema`.`table_constraints`
    WHERE `constraint_schema` = DATABASE()
      AND `table_name` = p_table_name
      AND `constraint_name` = p_constraint_name
      AND `constraint_type` = 'FOREIGN KEY'
  ) THEN
    SET @ddl = CONCAT(
      'ALTER TABLE `',
      p_table_name,
      '` ADD CONSTRAINT `',
      p_constraint_name,
      '` ',
      p_constraint_definition
    );
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$

DROP PROCEDURE IF EXISTS `hrrms_add_check_if_missing`$$
CREATE PROCEDURE `hrrms_add_check_if_missing`(
  IN p_table_name VARCHAR(64),
  IN p_constraint_name VARCHAR(64),
  IN p_check_definition TEXT
)
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM `information_schema`.`table_constraints`
    WHERE `constraint_schema` = DATABASE()
      AND `table_name` = p_table_name
      AND `constraint_name` = p_constraint_name
      AND `constraint_type` = 'CHECK'
  ) THEN
    SET @ddl = CONCAT(
      'ALTER TABLE `',
      p_table_name,
      '` ADD CONSTRAINT `',
      p_constraint_name,
      '` CHECK ',
      p_check_definition
    );
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$

DELIMITER ;

CALL `hrrms_abort_if_fk_preflight_failed`(@hrrms_fk_invalid_count);
DROP PROCEDURE IF EXISTS `hrrms_abort_if_fk_preflight_failed`;

CALL `hrrms_add_index_if_missing`(
  'resume',
  'uk_resume_id_candidate_job',
  'UNIQUE KEY `uk_resume_id_candidate_job` (`id`,`candidate_id`,`job_id`)'
);

CALL `hrrms_add_index_if_missing`(
  'job_application',
  'idx_job_application_resume_candidate_job',
  'KEY `idx_job_application_resume_candidate_job` (`resume_id`,`candidate_id`,`job_id`)'
);

CALL `hrrms_add_index_if_missing`(
  'job_application',
  'uk_job_application_resume_job',
  'UNIQUE KEY `uk_job_application_resume_job` (`resume_id`,`job_id`)'
);

CALL `hrrms_add_index_if_missing`(
  'interview',
  'idx_interviewer_id',
  'KEY `idx_interviewer_id` (`interviewer_id`)'
);

CALL `hrrms_add_index_if_missing`(
  'interview',
  'idx_interview_resume_position',
  'KEY `idx_interview_resume_position` (`resume_id`,`position_id`)'
);

CALL `hrrms_add_index_if_missing`(
  'offer',
  'uk_offer_interview',
  'UNIQUE KEY `uk_offer_interview` (`offer_id`)'
);

CALL `hrrms_add_check_if_missing`(
  'user',
  'chk_user_type',
  '(`user_type` IN (0,1))'
);

CALL `hrrms_add_check_if_missing`(
  'user',
  'chk_user_token_version',
  '(`token_version` >= 0)'
);

CALL `hrrms_add_check_if_missing`(
  'job',
  'chk_job_status',
  '(`status` IN (1,2,3))'
);

CALL `hrrms_add_check_if_missing`(
  'job',
  'chk_job_recruitment_count',
  '(`recruitment_count` > 0)'
);

CALL `hrrms_add_check_if_missing`(
  'job',
  'chk_job_salary_range',
  '((`salary_min` IS NULL OR `salary_min` >= 0) AND (`salary_max` IS NULL OR `salary_max` >= 0) AND (`salary_min` IS NULL OR `salary_max` IS NULL OR `salary_min` <= `salary_max`))'
);

CALL `hrrms_add_check_if_missing`(
  'resume',
  'chk_resume_is_parsed',
  '(`is_parsed` IN (0,1))'
);

CALL `hrrms_add_check_if_missing`(
  'resume',
  'chk_resume_parse_status',
  '(`parse_status` IN (0,1,2,3))'
);

CALL `hrrms_add_check_if_missing`(
  'resume',
  'chk_resume_file_size',
  '(`file_size` IS NULL OR `file_size` >= 0)'
);

CALL `hrrms_add_check_if_missing`(
  'job_application',
  'chk_job_application_status',
  '(`status` IN (''applied'',''pending_resume'',''interview_pending'',''interviewed'',''interviewed_access'',''interviewed_rejected'',''hired'',''rejected'',''accepted'',''declined''))'
);

CALL `hrrms_add_check_if_missing`(
  'interview',
  'chk_interview_status',
  '(`interview_status` IN (0,1))'
);

CALL `hrrms_add_check_if_missing`(
  'interview',
  'chk_interview_result',
  '(`interview_result` IS NULL OR `interview_result` IN (0,1))'
);

CALL `hrrms_add_check_if_missing`(
  'interview',
  'chk_interview_status_result',
  '((`interview_status` = 0 AND `interview_result` IS NULL) OR (`interview_status` = 1 AND `interview_result` IN (0,1)))'
);

CALL `hrrms_add_check_if_missing`(
  'offer',
  'chk_offer_status',
  '(`offer_status` IN (0,1,2))'
);

CALL `hrrms_add_check_if_missing`(
  'offer',
  'chk_offer_contract_signed',
  '(`contract_signed` IN (0,1))'
);

CALL `hrrms_add_check_if_missing`(
  'offer',
  'chk_offer_documents_submitted',
  '(`documents_submitted` IN (0,1))'
);

CALL `hrrms_add_check_if_missing`(
  'offer',
  'chk_offer_post_acceptance_steps',
  '(`offer_status` = 1 OR (`contract_signed` = 0 AND `documents_submitted` = 0))'
);

CALL `hrrms_add_check_if_missing`(
  'offer',
  'chk_offer_salary',
  '(`salary` > 0)'
);

CALL `hrrms_add_fk_if_missing`(
  'job',
  'fk_job_recruiter_user',
  'FOREIGN KEY (`recruiter_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'resume',
  'fk_resume_candidate_user',
  'FOREIGN KEY (`candidate_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'resume',
  'fk_resume_job',
  'FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'interview',
  'fk_interview_resume',
  'FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'interview',
  'fk_interview_position_job',
  'FOREIGN KEY (`position_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'interview',
  'fk_interview_interviewer_user',
  'FOREIGN KEY (`interviewer_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'interview',
  'fk_interview_application_resume_job',
  'FOREIGN KEY (`resume_id`,`position_id`) REFERENCES `job_application` (`resume_id`,`job_id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'offer',
  'fk_offer_interview',
  'FOREIGN KEY (`offer_id`) REFERENCES `interview` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'job_application',
  'fk_job_application_candidate_user',
  'FOREIGN KEY (`candidate_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'job_application',
  'fk_job_application_job',
  'FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

CALL `hrrms_add_fk_if_missing`(
  'job_application',
  'fk_job_application_resume_candidate_job',
  'FOREIGN KEY (`resume_id`,`candidate_id`,`job_id`) REFERENCES `resume` (`id`,`candidate_id`,`job_id`) ON DELETE RESTRICT ON UPDATE CASCADE'
);

DROP PROCEDURE IF EXISTS `hrrms_add_check_if_missing`;
DROP PROCEDURE IF EXISTS `hrrms_add_fk_if_missing`;
DROP PROCEDURE IF EXISTS `hrrms_add_index_if_missing`;
