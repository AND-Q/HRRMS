ALTER TABLE `resume`
  ADD KEY `idx_job_id` (`job_id`),
  ADD UNIQUE KEY `uk_resume_candidate_job` (`candidate_id`, `job_id`);
