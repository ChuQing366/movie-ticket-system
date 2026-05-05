CREATE DATABASE IF NOT EXISTS movie_ticket DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;

USE movie_ticket;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `nickname` VARCHAR(50) DEFAULT NULL,
    `avatar` VARCHAR(255) DEFAULT NULL,
    `balance` DECIMAL(10,2) DEFAULT 0.00,
    `status` TINYINT DEFAULT 1,
    `login_fail_count` INT DEFAULT 0,
    `lock_until` DATETIME DEFAULT NULL,
    `created_at` DATETIME DEFAULT NULL,
    `updated_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `description` VARCHAR(255) DEFAULT NULL,
    `created_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `user_role` (
    `user_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    `created_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `movie` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(100) NOT NULL,
    `poster` VARCHAR(255) DEFAULT NULL,
    `description` TEXT,
    `director` VARCHAR(100) DEFAULT NULL,
    `actors` VARCHAR(500) DEFAULT NULL,
    `duration` INT DEFAULT NULL,
    `type` VARCHAR(50) DEFAULT NULL,
    `language` VARCHAR(50) DEFAULT NULL,
    `release_date` DATE DEFAULT NULL,
    `status` TINYINT DEFAULT 0,
    `score` DECIMAL(3,1) DEFAULT 0.0,
    `score_count` INT DEFAULT 0,
    `sort_order` INT DEFAULT 0,
    `created_at` DATETIME DEFAULT NULL,
    `updated_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_release_date` (`release_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `cinema` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `city` VARCHAR(50) NOT NULL,
    `address` VARCHAR(255) DEFAULT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `facilities` VARCHAR(500) DEFAULT NULL,
    `latitude` DECIMAL(10,7) DEFAULT NULL,
    `longitude` DECIMAL(10,7) DEFAULT NULL,
    `status` TINYINT DEFAULT 1,
    `created_at` DATETIME DEFAULT NULL,
    `updated_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_city` (`city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `hall` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `cinema_id` BIGINT NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `row_count` INT NOT NULL,
    `col_count` INT NOT NULL,
    `seat_count` INT NOT NULL,
    `status` TINYINT DEFAULT 1,
    `created_at` DATETIME DEFAULT NULL,
    `updated_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_cinema_id` (`cinema_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `seat` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `hall_id` BIGINT NOT NULL,
    `row_num` INT NOT NULL,
    `col_num` INT NOT NULL,
    `seat_type` TINYINT DEFAULT 1,
    `status` TINYINT DEFAULT 1,
    `created_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_hall_seat` (`hall_id`, `row_num`, `col_num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `movie_id` BIGINT NOT NULL,
    `hall_id` BIGINT NOT NULL,
    `start_time` DATETIME NOT NULL,
    `end_time` DATETIME NOT NULL,
    `price` DECIMAL(8,2) NOT NULL,
    `language` VARCHAR(50) DEFAULT NULL,
    `status` TINYINT DEFAULT 1,
    `created_at` DATETIME DEFAULT NULL,
    `updated_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_movie_id` (`movie_id`),
    KEY `idx_hall_id` (`hall_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(32) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `schedule_id` BIGINT NOT NULL,
    `total_amount` DECIMAL(10,2) NOT NULL,
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00,
    `pay_amount` DECIMAL(10,2) NOT NULL,
    `status` TINYINT DEFAULT 0,
    `pay_type` TINYINT DEFAULT NULL,
    `pay_time` DATETIME DEFAULT NULL,
    `coupon_id` BIGINT DEFAULT NULL,
    `ticket_code` VARCHAR(32) DEFAULT NULL,
    `expire_time` DATETIME DEFAULT NULL,
    `created_at` DATETIME DEFAULT NULL,
    `updated_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_schedule_id` (`schedule_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `order_seat` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL,
    `schedule_id` BIGINT NOT NULL,
    `seat_id` BIGINT NOT NULL,
    `seat_info` VARCHAR(50) DEFAULT NULL,
    `status` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_seat` (`order_id`, `seat_id`),
    KEY `idx_schedule_seat` (`schedule_id`, `seat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `coupon_template` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `type` TINYINT NOT NULL,
    `value` DECIMAL(10,2) NOT NULL,
    `min_amount` DECIMAL(10,2) DEFAULT 0.00,
    `max_discount` DECIMAL(10,2) DEFAULT NULL,
    `total_count` INT DEFAULT NULL,
    `per_limit` INT DEFAULT 1,
    `valid_start` DATETIME NOT NULL,
    `valid_end` DATETIME NOT NULL,
    `status` TINYINT DEFAULT 1,
    `created_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `user_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `template_id` BIGINT NOT NULL,
    `status` TINYINT DEFAULT 0,
    `use_time` DATETIME DEFAULT NULL,
    `order_id` BIGINT DEFAULT NULL,
    `receive_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT IGNORE INTO `role` (`id`, `name`, `code`, `description`, `created_at`) VALUES
(1, '普通用户', 'USER', '注册用户', NOW()),
(2, '影院管理员', 'CINEMA_ADMIN', '影院工作人员', NOW()),
(3, '系统管理员', 'SYS_ADMIN', '平台运营人员', NOW());

INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `status`, `login_fail_count`, `balance`, `created_at`, `updated_at`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 1, 0, 0.00, NOW(), NOW());

INSERT IGNORE INTO `user_role` (`user_id`, `role_id`, `created_at`) VALUES (1, 3, NOW());
