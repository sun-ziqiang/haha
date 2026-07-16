-- V1 初始化表结构（幂等，便于在已有库上向前迁移）
CREATE TABLE IF NOT EXISTS `t_demo` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    remark VARCHAR(255),
    created_at DATETIME
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    nickname VARCHAR(64),
    avatar VARCHAR(255),
    gender TINYINT DEFAULT 0,
    real_name VARCHAR(64),
    phone VARCHAR(32),
    balance DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    create_time DATETIME NOT NULL,
    update_time DATETIME
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
