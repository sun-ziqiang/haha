-- t_demo 演示数据（每次启动因 ddl-auto=create 会重建表后执行）
INSERT INTO t_demo (name, remark, created_at) VALUES ('链路测试-1', '前台/后台/后端/数据库连通 OK', NOW());
INSERT INTO t_demo (name, remark, created_at) VALUES ('链路测试-2', '邻鲜优选骨架验证', NOW());
INSERT INTO t_demo (name, remark, created_at) VALUES ('链路测试-3', 't_demo 可在正式开发前删除', NOW());
