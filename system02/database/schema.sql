CREATE DATABASE IF NOT EXISTS system_db02
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE system_db02;

CREATE TABLE IF NOT EXISTS `user` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL,
  `account` VARCHAR(64) NOT NULL,
  `password` VARCHAR(128) NOT NULL,
  `age` INT NULL,
  `gender` VARCHAR(16) NULL,
  `university` VARCHAR(128) NULL,
  `email` VARCHAR(128) NULL,
  `major` VARCHAR(128) NULL,
  `avatar_url` LONGTEXT NULL,
  `robot_avatar_url` LONGTEXT NULL,
  `enter_time` DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @add_avatar_url_sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE `user` ADD COLUMN `avatar_url` LONGTEXT NULL',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'user'
    AND column_name = 'avatar_url'
);
PREPARE add_avatar_url_stmt FROM @add_avatar_url_sql;
EXECUTE add_avatar_url_stmt;
DEALLOCATE PREPARE add_avatar_url_stmt;

SET @add_robot_avatar_url_sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE `user` ADD COLUMN `robot_avatar_url` LONGTEXT NULL',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'user'
    AND column_name = 'robot_avatar_url'
);
PREPARE add_robot_avatar_url_stmt FROM @add_robot_avatar_url_sql;
EXECUTE add_robot_avatar_url_stmt;
DEALLOCATE PREPARE add_robot_avatar_url_stmt;

CREATE TABLE IF NOT EXISTS `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT NULL,
  `user_name` VARCHAR(64) NULL,
  `user_content` TEXT NOT NULL,
  `robot_content` TEXT NULL,
  `send_time` DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_message_user_id` (`user_id`),
  KEY `idx_message_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `direction_result` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT NULL,
  `user_name` VARCHAR(64) NULL,
  `conversation_json` LONGTEXT NULL,
  `result_json` LONGTEXT NOT NULL,
  `reason` TEXT NULL,
  `create_time` DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_direction_result_user_id` (`user_id`),
  KEY `idx_direction_result_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `user` (`name`, `account`, `password`, `email`)
VALUES ('测试用户', 'test', '123456', 'test@example.com')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `password` = VALUES(`password`),
  `email` = VALUES(`email`);
