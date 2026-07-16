# 邻鲜优选 - Monorepo 项目骨架

> 基于技术方案 V2.0 初始化的可长期迭代 monorepo 骨架。当前仅包含连通性 Demo（`t_demo`），用于跑通"前台 ↔ 后台 ↔ 后端 ↔ 数据库"全链路，不含正式业务功能。

## 目录结构

```
STORE_PROJECT_2/
├── docs/                 # 技术文档（PRD + 技术方案）
├── env/                  # 本地环境配置
│   └── init.sql            # 建库建用户脚本（使用本地 MySQL）
├── backend/              # 后端 Spring Boot 2.7.18 工程（:8080）
│   └── src/main/java/com/linxian/
│       ├── LinxianApplication.java   # 启动类
│       ├── config/        # 全局配置（CORS）
│       ├── common/        # 公共能力（统一响应体）
│       └── demo/          # 连通性 Demo（实体/Repo/Service/Controller）
├── frontend/
│   ├── web/              # C 端 H5 前台（Vue3 + Vant，:5173）
│   └── admin/            # B 端管理后台（Vue3 + Element Plus，:5174）
├── .gitignore
├── .editorconfig
└── README.md
```

## 技术栈

| 层 | 选型 | 版本 |
|----|------|------|
| 后端 | Spring Boot + JPA + Actuator | 2.7.18 / JDK 8 |
| 数据库 | MySQL | 8.0 |
| C 端前台 | Vue 3 + Vite + Vant | 3.4 / 5 / 4 |
| B 端后台 | Vue 3 + Vite + Element Plus | 3.4 / 5 / 2 |
| 前端运行时 | Node.js | 22 LTS |

> 骨架阶段暂不引入 Redis / Knife4j，后续业务功能开发时再加入。

## 前置条件

| 工具 | 版本要求 | 验证命令 |
|------|---------|---------|
| JDK | 8 | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Node.js | 22 LTS | `node -v` |
| MySQL | 8.0 | 本地已装，root 密码见 `docs/MySQL密码.txt` |

## 本地启动

> 按顺序执行：数据库 → 后端 → 前端。

### 1. 初始化数据库（仅首次执行）

使用本地已安装的 MySQL，root 密码记录在 `docs/MySQL密码.txt`：

```bash
mysql -uroot -p < env/init.sql
```

执行后会创建库 `linxian_shop` 和用户 `linxian/linxian123`。

验证数据库就绪：

```bash
mysql -ulinxian -plinxian123 -e "SELECT 1 FROM linxian_shop;"
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

启动成功标志：日志出现 `Started LinxianApplication in x seconds`。

健康检查验证：

```bash
curl http://localhost:8080/actuator/health
# 期望返回：{"status":"UP",...}
```

### 3. 启动前端

两个工程需分别在新终端启动：

```bash
# C 端前台（:5173）
cd frontend/web
npm install
npm run dev

# B 端后台（:5174）
cd frontend/admin
npm install
npm run dev
```

## 连通性 Demo 验证

| 验证项 | 地址 | 期望结果 |
|--------|------|---------|
| 后端健康检查 | http://localhost:8080/actuator/health | `{"status":"UP"}` |
| C 端 Demo 接口 | http://localhost:8080/api/c/demo | 返回 3 条 t_demo 数据 |
| B 端 Demo 接口 | http://localhost:8080/api/b/demo | 返回 3 条 t_demo 数据 |
| C 端前台页面 | http://localhost:5173/demo | Vant 列表展示 3 条数据 |
| B 端后台页面 | http://localhost:5174/demo | Element 表格展示 3 条数据 |

> 前端通过 Vite proxy 代理 `/api` → `localhost:8080`，开发期同源免 CORS。

## 测试命令

```bash
# 后端单元/上下文测试
cd backend
mvn test

# 前端构建（含 TS 类型检查）
cd frontend/web && npm run build
cd frontend/admin && npm run build
```

## 端口规划

| 服务 | 端口 |
|------|------|
| 后端 Spring Boot | 8080 |
| C 端前台 frontend/web | 5173 |
| B 端后台 frontend/admin | 5174 |
| MySQL | 3306 |

## 关于 t_demo

`t_demo` 表及其对应后端代码（`com.linxian.demo` 包）、前端 Demo 页面仅用于跑通链路验证。**正式业务功能开发前可整体删除或替换**，不影响骨架其余结构。

## 后续迭代约定

- 后端业务模块按 `account / product / order / payment` 等包名扩展，遵循 Controller → Service → Repository 三层分层
- JPA `ddl-auto` 业务开发时改为 `update` 并引入 Flyway 管理迁移
- 引入 Redis（Token/库存预扣/延时队列）与 Knife4j（接口文档）
- 参见 `docs/03-技术方案.md`
