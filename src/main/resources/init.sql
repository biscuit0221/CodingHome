-- ==========================================
-- CodingHome 数据库初始化脚本
-- 一次性创建简历中涉及的所有表
-- ==========================================

CREATE DATABASE IF NOT EXISTS codinghome
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE codinghome;

-- ==========================================
-- 用户表
-- ==========================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL COMMENT '主键ID（雪花算法）',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密后）',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `bio`         VARCHAR(500) DEFAULT NULL COMMENT '个人简介',
    `role`        VARCHAR(20)  DEFAULT 'USER' COMMENT '角色：USER-普通用户，ADMIN-管理员',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==========================================
-- 文章表（阶段 6 使用）
-- ==========================================
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
    `id`          BIGINT       NOT NULL COMMENT '主键ID',
    `title`       VARCHAR(200) NOT NULL COMMENT '文章标题',
    `summary`     VARCHAR(500) DEFAULT NULL COMMENT '文章摘要',
    `content`     LONGTEXT     NOT NULL COMMENT '文章正文',
    `cover`       VARCHAR(255) DEFAULT NULL COMMENT '封面图',
    `author_id`   BIGINT       NOT NULL COMMENT '作者ID',
    `category_id` BIGINT       DEFAULT NULL COMMENT '分类ID',
    `view_count`  INT          DEFAULT 0 COMMENT '浏览数',
    `like_count`  INT          DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT        DEFAULT 0 COMMENT '评论数',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态：0-草稿，1-发布，2-下架',
    `is_top`      TINYINT      DEFAULT 0 COMMENT '是否置顶',
    `deleted`     TINYINT      DEFAULT 0,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- ==========================================
-- 文章分类表
-- ==========================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`          BIGINT       NOT NULL,
    `name`        VARCHAR(50)  NOT NULL COMMENT '分类名',
    `description` VARCHAR(255) DEFAULT NULL,
    `sort`        INT          DEFAULT 0 COMMENT '排序',
    `deleted`     TINYINT      DEFAULT 0,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- ==========================================
-- 文章标签表
-- ==========================================
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag` (
    `id`          BIGINT       NOT NULL,
    `name`        VARCHAR(50)  NOT NULL,
    `deleted`     TINYINT      DEFAULT 0,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- ==========================================
-- 文章-标签关联表
-- ==========================================
DROP TABLE IF EXISTS `article_tag`;
CREATE TABLE `article_tag` (
    `article_id`  BIGINT       NOT NULL,
    `tag_id`      BIGINT       NOT NULL,
    PRIMARY KEY (`article_id`, `tag_id`),
    KEY `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联表';

-- ==========================================
-- 评论表（树形结构）
-- ==========================================
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id`           BIGINT       NOT NULL,
    `article_id`   BIGINT       NOT NULL COMMENT '文章ID',
    `user_id`      BIGINT       NOT NULL COMMENT '评论用户',
    `parent_id`    BIGINT       DEFAULT 0 COMMENT '父评论ID，0 表示一级评论',
    `content`      TEXT         NOT NULL COMMENT '评论内容',
    `like_count`   INT          DEFAULT 0,
    `deleted`      TINYINT      DEFAULT 0,
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ==========================================
-- 消息通知表（阶段 4 使用）
-- ==========================================
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id`           BIGINT       NOT NULL,
    `user_id`      BIGINT       NOT NULL COMMENT '接收人',
    `sender_id`    BIGINT       DEFAULT NULL COMMENT '发送人',
    `type`         VARCHAR(20)  NOT NULL COMMENT '类型：COMMENT-评论，LIKE-点赞，SYSTEM-系统',
    `title`        VARCHAR(200) NOT NULL,
    `content`      VARCHAR(500) DEFAULT NULL,
    `target_id`    BIGINT       DEFAULT NULL COMMENT '关联资源ID（文章ID等）',
    `is_read`      TINYINT      DEFAULT 0 COMMENT '是否已读',
    `deleted`      TINYINT      DEFAULT 0,
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- ==========================================
-- 用户活跃度记录表（阶段 5 使用）
-- ==========================================
DROP TABLE IF EXISTS `user_activity`;
CREATE TABLE `user_activity` (
    `id`           BIGINT       NOT NULL,
    `user_id`      BIGINT       NOT NULL,
    `action_type`  VARCHAR(30)  NOT NULL COMMENT '行为类型：LOGIN-登录，PUBLISH-发布，COMMENT-评论，LIKE-点赞',
    `score`        INT          NOT NULL DEFAULT 0 COMMENT '分值',
    `idempotent_key` VARCHAR(100) DEFAULT NULL COMMENT '幂等键，防止重复计分',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    UNIQUE KEY `uk_idempotent` (`idempotent_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户活跃度记录表';

-- ==========================================
-- 测试数据
-- ==========================================
-- 密码均使用 BCrypt 加密（strength=10），明文对应关系：
-- admin123  →  $2a$10$9tkgVSOVzR/hlkhPloW9cuGh/6SEdcBhXS0hT3m50KPcVD3Fb0nBi
-- test123   →  $2a$10$lHDNGgpheVXvUGhj74RX2el0F3jySFpmPzKqJyT5RL77AKVN4DpkG
-- dev123    →  $2a$10$Ieacj2eYc6kPnxzhgKt4sOFhecEy4ii8Cm3nPDew114w7v5NBAYd2
INSERT INTO `user` (`id`, `username`, `password`, `email`, `phone`, `role`) VALUES
    (1001, 'admin',       '$2a$10$9tkgVSOVzR/hlkhPloW9cuGh/6SEdcBhXS0hT3m50KPcVD3Fb0nBi', 'admin@codinghome.com',     '13800000001', 'ADMIN'),
    (1002, 'testuser1',   '$2a$10$lHDNGgpheVXvUGhj74RX2el0F3jySFpmPzKqJyT5RL77AKVN4DpkG', 'test1@codinghome.com',     '13800000002', 'USER'),
    (1003, 'testuser2',   '$2a$10$lHDNGgpheVXvUGhj74RX2el0F3jySFpmPzKqJyT5RL77AKVN4DpkG', 'test2@codinghome.com',     '13800000003', 'USER'),
    (1004, 'developer1',  '$2a$10$Ieacj2eYc6kPnxzhgKt4sOFhecEy4ii8Cm3nPDew114w7v5NBAYd2', 'dev1@codinghome.com',      '13800000004', 'USER'),
    (1005, 'developer2',  '$2a$10$Ieacj2eYc6kPnxzhgKt4sOFhecEy4ii8Cm3nPDew114w7v5NBAYd2', 'dev2@codinghome.com',      '13800000005', 'USER');

INSERT INTO `category` (`id`, `name`, `description`, `sort`) VALUES
    (2001, 'Java',     'Java 相关技术', 1),
    (2002, 'Spring',   'Spring 全家桶', 2),
    (2003, '数据库',   'MySQL、Redis 等', 3),
    (2004, '前端',     'Vue、React 等', 4);

INSERT INTO `tag` (`id`, `name`) VALUES
    (3001, 'SpringBoot'),
    (3002, 'MyBatis'),
    (3003, 'Redis'),
    (3004, 'ElasticSearch'),
    (3005, 'Vue3');
