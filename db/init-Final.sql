CREATE DATABASE `1O1dev` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_uca1400_ai_ci */;

CREATE TABLE `comment` (
  `id` int(11) NOT NULL,
  `comment_content` text NOT NULL,
  `created` datetime(6) NOT NULL,
  `parent_id` int(11) DEFAULT NULL,
  `resource_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `folders` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create` datetime(6) NOT NULL,
  `description` text NOT NULL,
  `number` bigint(20) NOT NULL,
  `title` text NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 12 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `history` (
  `history_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resource_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `viewed` datetime(6) NOT NULL,
  PRIMARY KEY (`history_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 30 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `likes_comments` (
  `like_comment_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `comment_id` int(11) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`like_comment_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 4 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `likes_resources` (
  `like_resource_id` bigint(20) NOT NULL,
  `resource_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`like_resource_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `resources` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `free` tinyint(3) unsigned NOT NULL,
  `approved` binary(1) NOT NULL,
  `create` datetime(6) NOT NULL,
  `description` text NOT NULL,
  `link` text NOT NULL,
  `medium_tag` tinyint(3) unsigned DEFAULT NULL CHECK (`medium_tag` between 0 and 11),
  `title` text NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `validate_link` tinyint(1) NOT NULL DEFAULT 0,
  `warning_tag` tinyint(3) unsigned DEFAULT NULL CHECK (`warning_tag` between 0 and 15),
  PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 19 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `saved_resources` (
  `saved_resource_id` bigint(20) NOT NULL,
  `created` datetime(6) NOT NULL,
  `folder_id` bigint(20) NOT NULL,
  `resource_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`saved_resource_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `taggings` (
  `tagging_id` bigint(20) NOT NULL,
  `resource_id` bigint(20) NOT NULL,
  `tag_id` bigint(20) NOT NULL,
  PRIMARY KEY (`tagging_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `tags` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `parent` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `tags_unique` (`name`)
) ENGINE = InnoDB AUTO_INCREMENT = 35 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `bio` mediumtext DEFAULT NULL,
  `created` datetime(6) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `username` text NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 8 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;

CREATE TABLE `warnings` (
  `id` bigint(20) NOT NULL,
  `resource_id` bigint(20) NOT NULL,
  `tag_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_uca1400_ai_ci;
