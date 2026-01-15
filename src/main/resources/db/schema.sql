-- Users table: core profile data
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` VARCHAR(64) NOT NULL,
  `username` VARCHAR(64) NOT NULL,
  `email` VARCHAR(128) DEFAULT NULL,
  `phone` VARCHAR(32) DEFAULT NULL,
  `password` VARCHAR(255) NOT NULL,
  `status` VARCHAR(16) DEFAULT 'OFFLINE',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `last_seen` DATETIME DEFAULT NULL,
  `avatar` VARCHAR(512) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `ux_users_username` (`username`),
  UNIQUE KEY `ux_users_email` (`email`),
  UNIQUE KEY `ux_users_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Simple mapping table for quick friend lookups (kept in sync with friendships via services)
CREATE TABLE IF NOT EXISTS `user_friends` (
  `user_id` VARCHAR(64) NOT NULL,
  `friend_id` VARCHAR(64) NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`, `friend_id`),
  CONSTRAINT `fk_user_friends_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_user_friends_friend` FOREIGN KEY (`friend_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Basic user-defined groups registry
CREATE TABLE IF NOT EXISTS `user_groups` (
  `group_id` VARCHAR(64) NOT NULL,
  `group_name` VARCHAR(255) NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Members belonging to user-defined groups
CREATE TABLE IF NOT EXISTS `user_group_members` (
  `group_id` VARCHAR(64) NOT NULL,
  `user_id` VARCHAR(64) NOT NULL,
  `joined_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`group_id`, `user_id`),
  INDEX `idx_ugm_user_id` (`user_id`),
  CONSTRAINT `fk_ugm_group` FOREIGN KEY (`group_id`) REFERENCES `user_groups` (`group_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ugm_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Simple schema for chats and chat_members (MySQL)
-- Run on your Aliyun MySQL instance before starting the app

CREATE TABLE IF NOT EXISTS `chats` (
  `chat_id` VARCHAR(64) NOT NULL,
  `type` VARCHAR(16) NOT NULL,
  `name` VARCHAR(255) DEFAULT NULL,
  `avatar` VARCHAR(512) DEFAULT NULL,
  `creator_id` VARCHAR(64) NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `last_message_id` VARCHAR(128) DEFAULT '',
  PRIMARY KEY (`chat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `chat_members` (
  `chat_id` VARCHAR(64) NOT NULL,
  `user_id` VARCHAR(64) NOT NULL,
  PRIMARY KEY (`chat_id`, `user_id`),
  INDEX (`user_id`),
  CONSTRAINT `fk_chat_members_chat` FOREIGN KEY (`chat_id`) REFERENCES `chats` (`chat_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- Friendships table: stores friend relationships between users
-- Columns chosen to match `Friendship` domain and repository usage
CREATE TABLE IF NOT EXISTS `friendships` (
  `id` VARCHAR(64) NOT NULL,
  `user_id` VARCHAR(64) NOT NULL,
  `friend_id` VARCHAR(64) NOT NULL,
  `status` VARCHAR(32) DEFAULT 'PENDING',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `alias` VARCHAR(255) DEFAULT NULL,
  `is_starred` TINYINT(1) DEFAULT 0,
  `is_muted` TINYINT(1) DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `ux_user_friend` (`user_id`, `friend_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_friend_id` (`friend_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Messages table: store chat messages
CREATE TABLE IF NOT EXISTS `messages` (
  `message_id` VARCHAR(128) NOT NULL,
  `sender_id` VARCHAR(64) NOT NULL,
  `chat_id` VARCHAR(64) NOT NULL,
  `type` VARCHAR(32) DEFAULT 'TEXT',
  `content` TEXT,
  `timestamp` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `status` VARCHAR(32) DEFAULT 'SENT',
  `parent_id` VARCHAR(128) DEFAULT NULL,
  PRIMARY KEY (`message_id`),
  INDEX `idx_chat_id` (`chat_id`),
  INDEX `idx_sender_id` (`sender_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- message_deliveries: records per-user delivery timestamps
CREATE TABLE IF NOT EXISTS `message_deliveries` (
  `message_id` VARCHAR(128) NOT NULL,
  `user_id` VARCHAR(64) NOT NULL,
  `delivered_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`message_id`, `user_id`),
  INDEX (`user_id`),
  CONSTRAINT `fk_msg_delivery_msg` FOREIGN KEY (`message_id`) REFERENCES `messages` (`message_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- message_reads: records per-user read timestamps
CREATE TABLE IF NOT EXISTS `message_reads` (
  `message_id` VARCHAR(128) NOT NULL,
  `user_id` VARCHAR(64) NOT NULL,
  `read_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`message_id`, `user_id`),
  INDEX (`user_id`),
  CONSTRAINT `fk_msg_read_msg` FOREIGN KEY (`message_id`) REFERENCES `messages` (`message_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
