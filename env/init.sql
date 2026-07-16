-- 邻鲜优选 - 本地 MySQL 初始化脚本
-- Docker 首次启动容器时自动执行；若使用本地已安装 MySQL，请手动执行本脚本。

CREATE DATABASE IF NOT EXISTS linxian_shop
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- 业务用户（Docker 环境变量已创建同名用户，此处用 IF NOT EXISTS 兜底，本地 MySQL 场景也适用）
CREATE USER IF NOT EXISTS 'linxian'@'%' IDENTIFIED BY 'linxian123';
GRANT ALL PRIVILEGES ON linxian_shop.* TO 'linxian'@'%';
FLUSH PRIVILEGES;
