-- V2 初始化 Demo 数据（骨架链路验证用，INSERT IGNORE 防重复）
INSERT IGNORE INTO `t_demo` (id, name, remark, created_at) VALUES
    (1, '苹果', '新鲜红富士', NOW()),
    (2, '香蕉', '进口香蕉', NOW()),
    (3, '橙子', '赣南脐橙', NOW());
