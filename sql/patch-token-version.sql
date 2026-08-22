ALTER TABLE `user`
  ADD COLUMN `token_version` int NOT NULL DEFAULT '0' COMMENT '登录令牌版本'
  AFTER `user_type`;
