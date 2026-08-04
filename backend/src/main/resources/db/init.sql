-- =============================================
-- 校园失物招领系统 数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_lost_found
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_lost_found;

-- =============================================
-- 1. 用户表
-- =============================================
DROP TABLE IF EXISTS `comment`;
DROP TABLE IF EXISTS `lost_item`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `id`          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL COMMENT '加密后的密码',
    `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role`        TINYINT      DEFAULT 0 COMMENT '角色：0普通用户，1管理员',
    `status`      TINYINT      DEFAULT 0 COMMENT '状态：0正常，1禁用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除'
) COMMENT='用户表';

-- =============================================
-- 2. 失物 / 招领信息表
-- =============================================
CREATE TABLE `lost_item` (
    `id`           BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '信息ID',
    `user_id`      BIGINT       NOT NULL COMMENT '发布用户ID',
    `type`         TINYINT      NOT NULL COMMENT '类型：0失物，1招领',
    `title`        VARCHAR(100) NOT NULL COMMENT '标题',
    `description`  TEXT         NOT NULL COMMENT '详细描述',
    `category`     VARCHAR(50)  DEFAULT NULL COMMENT '物品分类（校园卡、电子产品、书籍等）',
    `location`     VARCHAR(100) DEFAULT NULL COMMENT '丢失或拾取地点',
    `event_time`   DATETIME     DEFAULT NULL COMMENT '丢失或拾取时间',
    `contact_name` VARCHAR(50)  DEFAULT NULL COMMENT '联系人姓名',
    `contact_info` VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
    `image_url`    VARCHAR(255) DEFAULT NULL COMMENT '图片URL',
    `status`       TINYINT      DEFAULT 0 COMMENT '状态：0待处理，1已完成',
    `view_count`   INT          DEFAULT 0 COMMENT '浏览次数',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      TINYINT      DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    INDEX `idx_user_id`    (`user_id`),
    INDEX `idx_type`       (`type`),
    INDEX `idx_status`     (`status`),
    INDEX `idx_category`   (`category`),
    INDEX `idx_create_time`(`create_time`)
) COMMENT='失物招领信息表';

-- =============================================
-- 3. 留言表
-- =============================================
CREATE TABLE `comment` (
    `id`          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '留言ID',
    `item_id`     BIGINT       NOT NULL COMMENT '失物招领信息ID',
    `user_id`     BIGINT       NOT NULL COMMENT '留言用户ID',
    `content`     VARCHAR(500) NOT NULL COMMENT '留言内容',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    INDEX `idx_item_id` (`item_id`),
    INDEX `idx_user_id` (`user_id`)
) COMMENT='留言表';

-- =============================================
-- 4. 认领申请表
-- =============================================
DROP TABLE IF EXISTS `claim`;

CREATE TABLE `claim` (
    `id`           BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '认领申请ID',
    `item_id`      BIGINT       NOT NULL COMMENT '失物招领信息ID',
    `user_id`      BIGINT       NOT NULL COMMENT '认领用户ID',
    `message`      VARCHAR(500) NOT NULL COMMENT '认领说明',
    `contact_info` VARCHAR(100) DEFAULT NULL COMMENT '认领人联系方式',
    `status`       TINYINT      DEFAULT 0 COMMENT '状态：0待处理，1已通过，2已拒绝',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      TINYINT      DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    INDEX `idx_item_id` (`item_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status`  (`status`)
) COMMENT='认领申请表';
