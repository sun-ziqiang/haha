# 邻鲜优选 · 功能点 Ready 文档（供开发 Agent 编码）

> 依据：`docs/02-产品PRD.md`（V1.0）、`docs/03-技术方案.md`（V2.0）、`docs/yuanxing/*`（原型）、当前仓库代码基线。
> 用途：开发 Agent 直接据此落地代码，无需再回查 PRD。每个功能点按【标题/说明 → 归属 → 流程 → 页面交互状态异常 → 概念/数据/接口/协作边界 → 验收 → 测试 → 任务边界】8 段组织。
> 版本：V1.0（与 PRD 对齐）｜编写：2026-07-16

---

## 0. 阅读与使用说明

- 本文档是 **MVP 编码基准**。PRD 里的 10 个功能模块即 10 个一级功能点（见 §2 清单）。
- 接口草案采用统一约定（见 §1.4）。后端现有 `ApiResponse<T>`（code/message/data）已就绪，新接口必须复用。
- 原型 HTML 是视觉与字段的权威参考：`docs/yuanxing/c-side/*.html`（C 端）、`docs/yuanxing/b-side/*.html`（B 端），文中直接引用文件名。
- 凡带 **[待确认/假设]** 的条目，是技术方案 §5 尚未拍板、本文档为不阻塞编码而锁定的 MVP 假设；真实结论以产品/架构最终确认为准。

---

## 1. 项目现状与基线

### 1.1 当前代码基线（务必先读，避免重复造轮子）

**后端** `backend/src/main/java/com/linxian/`
- `common/ApiResponse.java`：统一响应体 `ApiResponse<T>{int code; String message; T data}`，`success(T)` → code=0。
- `config/CorsConfig.java`：跨域已放开（开发期）。
- `config/OpenApiConfig.java` + `springdoc-openapi-ui:1.7.0`：Swagger UI 已接入，`/swagger-ui.html`、`/v3/api-docs` 可用（仅 demo 接口）。
- `demo/`：`Demo/DemoController/DemoRepository/DemoService` —— **骨架示例**，仅验证 JPA↔MySQL↔JSON 链路，正式模块请**新建独立 package**，不要改 demo。
- 当前**未实现**：用户/管理员/商品/分类/订单/支付任何实体与接口；无 JWT、无 Redis、无对象存储。

**前端**
- `frontend/admin`（B 端）：Vue 3.4 + **Element Plus 2.7** + axios + vue-router，脚手架 `src/{api,router,views,App.vue,main.ts}` 已建，业务代码为空。
- `frontend/web`（C 端）：Vue 3.4 + **Vant 4.9** + axios + vue-router，脚手架同上，业务代码为空。
- 两工程均用 Node 22 + Vite，`npm install` 后可 `npm run dev`。

**环境**：MySQL 8（`linxian_shop` 库、`linxian/linxian123`）；Java 8；Maven 3.9（已装 `C:\apache-maven-3.9.9`，启动需 `MAVEN_OPTS=-Xmx512m`）。

### 1.2 技术栈与已确认项

| 项 | 取值 | 来源 |
|---|---|---|
| 后端 | Spring Boot 2.7.18（JDK 8）+ Spring Data JPA(Hibernate) | 用户给定 + 技术方案 |
| 前端运行时 | Node.js 22 | 用户给定 |
| 数据库 | MySQL 8 | 用户给定 |
| 后端架构 | **单 Spring Boot 应用**，C 端 `/api/c/**`、B 端 `/api/b/**` 前缀区分，JWT 角色隔离 | 技术方案 §1.3 |
| C 端 UI 库 | Vant 4.9（package.json 已实装） | 技术方案 §5-Q1 选 A 落地 |
| B 端 UI 库 | Element Plus 2.7（package.json 已实装） | 技术方案 §1.2 |
| 接口文档 | springdoc（已接入）；后续可换 Knife4j | 技术方案 §1.2 |

### 1.3 本文档锁定的 MVP 假设（对应技术方案 §5 待确认项）

| # | 原问题 | 本文档锁定假设 | 风险/备注 |
|---|---|---|---|
| 1 | C 端 UI 库 | **Vant**（已实装） | 无 |
| 2 | JPA 复杂查询 | **A) 纯 JPA + 原生 SQL**，不引 MyBatis | MVP 商品/订单查询用 `@Query`/原生 SQL |
| 3 | Redis 是否安装 | **MVP 先不用 Redis**，降级为数据库方案：库存预扣用 MySQL 乐观锁(`@Version`)；15 分钟超时用 `@Scheduled` 定时扫描 `PENDING_PAY` 订单 | 待 Redis 就绪后替换；接口不变 |
| 4 | 云服务商 | 暂定腾讯云，MVP 不依赖 | 仅影响二期 |
| 5 | 图片存储 | **MVP 用本地存储**（后端磁盘目录 + 静态资源映射），预留 COS/OSS 适配器接口 | 上传接口返回可访问 URL |
| 6 | CI/CD | MVP 手动部署 | 无 |
| 7 | 测试/生产环境 | 共用单机 localhost | 无 |
| 8 | 微信支付商户号 | **未申请 → BLOCKER**：MVP 以「余额支付」为唯一可用支付通道；微信支付接口预留，**用 Mock 回调**，标记 TODO | 实际交易闭环需商户号就绪后联调 |
| 9 | 域名/备案 | MVP 用 localhost，不处理 HTTPS/备案 | 无 |
| 10 | 后端是否单应用 | **单应用**（`/api/c`、`/api/b`） | 已确认 |

> 余额充值：MVP **不开放**充值入口，余额仅作退款退回（技术方案 §4.5-5）。

### 1.4 统一接口约定（所有模块必须遵守）

- **Base**：`http://localhost:8080`，API 前缀 `/api/c`（C 端）、`/api/b`（B 端）。
- **认证**：`Authorization: Bearer <jwt>`；登录接口除外。
- **响应体**：复用 `ApiResponse<T>`：`{code:0, message:"success", data:...}`。列表页 `data` 为分页对象（见下）。
- **分页约定**（B 端列表）：`data = { content:[...], total, page(0基), size, totalPages }`；请求 `?page=0&size=10`。
- **错误码方案**（新增，建议放 `common/ResultCode.java`）：

  | code | 含义 | 触发场景 |
  |---|---|---|
  | 0 | 成功 | — |
  | 40000 | 参数校验失败 | 必填缺失/格式非法 |
  | 40100 | 未登录/Token 缺失 | 未带 Token 访问需鉴权接口 |
  | 40101 | Token 过期/非法 | JWT 校验失败 |
  | 40102 | 账号或密码错误 | 登录失败 |
  | 40103 | 账号锁定 | B 端连续错 5 次 |
  | 40300 | 越权 | 操作非本人数据 |
  | 40400 | 资源不存在 | 商品/订单不存在 |
  | 40900 | 业务冲突 | 库存不足/账号已存在/重复核销 |
  | 50000 | 服务器内部错误 | 未捕获异常（全局异常兜底） |

- **全局异常**：新增 `common/GlobalExceptionHandler.java` + 自定义异常 `BizException(code,message)`，统一转 `ApiResponse`。
- **统一时间格式**：JSON 返回 `yyyy-MM-dd HH:mm:ss`。
- **JWT**：新增 `common/JwtUtil.java`；载荷含 `userId`/`role`(C/B)；C 端过期 7 天，B 端 2 小时（技术方案 §4.1-3）。

### 1.5 核心数据模型（建表依据，实体放 `entity/`，仓库放 `repository/`）

| 实体 | 关键字段 | 备注 |
|---|---|---|
| `User`（C 端用户） | id, username(手机号,唯一), password(BCrypt), nickname, avatar, gender, real_name, phone, balance(decimal,默认0), create_time | 密码 BCrypt 不可逆 |
| `Admin`（B 端管理员） | id, username(唯一), password(BCrypt), nickname, status(1正常/0锁定), fail_count, lock_until, create_time | 连续错 5 次锁定 15 分钟 |
| `Category` | id, name, logo, sort, display(是否显示), description, create_time | display=false 时 C 端不展示 |
| `Product` | id, name, category_id, intro, price(decimal), main_image, album(json), weight, weight_unit, stock(int), warn_stock, remark, detail, detail_sub, sort, virtual_sales(int), on_sale(bool), version(@Version 乐观锁), create_time, update_time | 删除需校验无未完成订单 |
| `Favorite` | id, user_id, product_id, create_time | 联合唯一(user_id,product_id) |
| `Order` | id, order_no(唯一), user_id, total_amount, pay_amount, pay_type(1余额/2微信), fulfill_type(1自提/2配送), status, receiver_name, receiver_phone, address, pickup_store, verify_code, create_time, pay_time, cancel_time, finish_time, refund_reason | 状态机见 §4 |
| `OrderItem` | id, order_id, product_id, product_name, price, qty, subtotal, spec, weight, stock(下单快照) | 下单时落快照 |
| `OperationLog` | id, operator(管理员), order_id, action, remark, create_time | 核销/发货/退款留痕 |
| `PaymentFlow` | id, order_no, trade_no, channel, amount, status, create_time | 支付/退款流水，幂等去重 |

> 建表用 JPA `ddl-auto: update`（当前为 create，正式开发改 update，避免清数据）。图片本地存储目录：`backend/uploads/`（需 `WebMvcConfig` 映射为静态资源 `/uploads/**`）。

---

## 2. 功能点清单（总览）

| # | 功能标题 | 归属 | 对应 PRD | 原型页面 |
|---|---|---|---|---|
| F1 | C 端注册/登录与个人资料 | 前台 | 5.1 | c-side/login.html, register.html, profile.html |
| F2 | C 端首页/分类/热榜浏览 | 前台 | 5.2 | c-side/home.html, category.html, hot-list.html |
| F3 | C 端商品详情与收藏 | 前台 | 5.3 | c-side/product-detail.html |
| F4 | C 端下单与支付（购物流程） | 前后台都涉及 | 5.4 | c-side/checkout.html |
| F5 | C 端我的订单 | 前台 | 5.5 | c-side/my-orders.html |
| F6 | C 端个人中心与我的收藏 | 前台 | 5.6 | c-side/my.html, favorites.html |
| F7 | B 端商品管理 | 后台 | 5.7 | b-side/product-manage.html |
| F8 | B 端分类管理 | 后台 | 5.8 | b-side/category-manage.html |
| F9 | B 端订单管理（核销/发货/退款） | 后台 | 5.9 | b-side/order-list.html, order-detail.html |
| F10 | B 端账号登录与改密 | 后台 | 5.10 | b-side/login.html, change-password.html |

> 支付模块（微信/余额）横跨 F4/F9，统一在 §3-F4 与 §4 状态机描述，不单列功能点。

---

## 3. 功能点详细（8 段结构）

### F1 · C 端注册/登录与个人资料  【前台】

**① 功能标题 / 说明**
C 端消费者通过「手机号+密码」注册并自动登录；登录后可维护头像、昵称、性别、姓名、手机号等个人资料。是下单与余额账户的前置条件。

**② 功能归属**：前台（C 端 /api/c/user、/api/c/auth）。

**③ 功能流程**
- 进入：小程序启动 → 未登录可浏览，但点击「去购买/下单」强制跳转 `login.html`。
- 注册：`register.html` 填账号(手机号)/密码/确认密码 → 点「注册」→ 后端校验（密码一致+账号未注册）→ 创建 `User` 并签发 JWT → 自动登录跳 `home.html`。
- 登录：`login.html` 填账号+密码 → 点「登录」→ 校验通过签 JWT 跳 `home.html`；失败提示「账号或密码错误」。
- 个人资料：已登录进 `profile.html` → 改昵称/性别点「更新信息」→ 成功刷新；点姓名/手机号行 → 跳绑定子页补全。

**④ 页面 / 交互 / 状态 / 异常提示**
- 登录页：品牌插画背景 + 账号/密码框（密码框带显示/隐藏眼睛图标）+ 绿色「登录」+ 底部「没有创建账号？创建账户」链接。
- 注册页：账号/密码/确认密码三项 + 绿色「注册」+ 底部「已经创建账号？登录账号」。
- 个人资料页：列表展示头像/昵称/性别/姓名(未绑定带>)/手机号(未绑定带>)；底部绿色「更新信息」。
- 异常：账号格式非法即时红字提示；网络异常 toast「网络异常，请稍后重试」且不清空已填内容；密码不一致时「确认密码」下红字「两次密码输入不一致」并禁提交；账号已存在提示「该账号已注册，请直接登录」+ 登录链接。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 概念：`User.balance` 初始 0（MVP 不开放充值）；密码 BCrypt 不可逆存储。
- 数据变化：注册→新增 `User` 行；改资料→更新 `User` 对应列。
- 接口草案：
  - `POST /api/c/auth/register`  body{username,password,confirmPassword} → data{Jwt token, userInfo}
  - `POST /api/c/auth/login`     body{username,password} → data{token, userInfo}
  - `GET  /api/c/user/profile`   (鉴权) → data{UserVO}
  - `PUT  /api/c/user/profile`   body{nickname,gender,avatar,realName,phone} (鉴权) → data{UserVO}
- 协作边界：前端做格式校验+loading；后端做唯一性/密码校验+BCrypt+JWT 签发；**手机号格式正则后端也必须校验**（防越权/脏数据）。

**⑥ 验收条件**
- 成功：未注册账号注册成功自动登录跳首页；已注册账号提示去登录；密码不一致禁提交；登录成功跳首页且 7 天内免登（Token 有效）；改资料成功刷新。
- 失败：错误账号/密码提示且不泄露具体哪项错；原密码类错误提示清晰。
- 边界：账号含非法字符即时红字；网络失败 toast 不清内容；连续操作不串号。

**⑦ 测试方式**
- 接口：Swagger `/swagger-ui.html` 或 curl 测 register/login/profile（先启后端 8080）。
- 页面冒烟：`npm run dev`（web）走 register→login→profile 改昵称。
- 日志：`backend/boot.log` 观察 JWT 签发、BCrypt、参数校验异常。

**⑧ 开发 Agent 任务边界（本次做什么 / 不做什么）**
- 做：`User` 实体+仓库；`AuthController`/`UserController`；BCrypt 加密；JWT 签发与校验拦截器；注册/登录/资料接口；参数校验与异常。
- 不做：第三方登录、短信验证码、找回密码、余额充值、管理员账户（属 F10）。

---

### F2 · C 端首页/分类/热榜浏览  【前台】

**① 功能标题 / 说明**
首页（Banner+分类入口+商品瀑布流）、分类页（按品类筛选）、热榜（销量排序）。纯浏览，无需登录。

**② 功能归属**：前台（C 端 /api/c/home、/api/c/category、/api/c/product）。

**③ 功能流程**
- 首页 `home.html` 加载 → 拉 Banner、分类入口、商品列表 → 顶部轮播可滑；点商品卡(非按钮)→`product-detail.html`；点分类入口→`category.html`。
- 分类 `category.html` → 顶部 Tab（全部/水果生鲜/粮食粮油/特卖促销/进口水果）→ 点 Tab 刷新列表（当前下划线高亮）；`display=false` 的分类不出现。
- 热榜 `hot-list.html`（底部导航）→ 按销量倒序，前 3 名奖杯图标。

**④ 页面 / 交互 / 状态 / 异常提示**
- 首页：绿色导航栏「商城首页」+ Banner 轮播(箭头+圆点) + 4 宫格分类入口 + 商品列表(大图/两行标题省略/红价/「去购买」或「已抢光」灰置) + 底部 slogan + 三导航(首页/热榜/我的,当前绿)。
- 分类页：导航「分类」+ 横向 Tab(选中绿下划线) + 同款列表。
- 热榜页：导航「热榜」+ 行左排名(奖杯/数字)+ 商品图标题价 + 右「去购买」。
- 异常：商品库存 0 → 卡片「已抢光」置灰 + 主图「已售完」角标；图片加载失败默认占位图。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 数据变化：只读，无写。库存 0 由 `Product.stock=0` 驱动。
- 接口草案：
  - `GET /api/c/home/banner` → data[{id,image,url}]
  - `GET /api/c/category/list?display=true` → 仅展示分类（C 端用）
  - `GET /api/c/product/list?categoryId=&page=&size=` → data{分页商品VO}
  - `GET /api/c/product/hot?page=&size=` → 按 (realSales+virtualSales) 倒序
- 商品 VO 含：`id,name,mainImage,price,stock,sales(真实+虚拟),onSale`。`onSale=false` 或 `stock=0` 前端渲染「已抢光」。
- 协作边界：分页/排序后端做；Banner 数据可先硬编码或新建 `Banner` 表（MVP 允许返回固定列表）；分类「是否显示」由 B 端 F8 控制。

**⑥ 验收条件**
- 成功：首页 Banner 可轮播+手动切；4 分类入口；点卡进详情；库存 0 显示「已抢光」+角标；分类 Tab 切换刷新且下划线；`display=false` 分类不出现；热榜前 3 奖杯。
- 失败/边界：图片 404 占位图；空分类正常无崩溃；销量排序含虚拟销量。

**⑦ 测试方式**
- 接口：curl 各 list 接口，改 `Product.stock=0`/`on_sale=false`/调 `virtual_sales` 验证前端渲染（参考此前 DB 改动验证法）。
- 页面：`npm run dev` 走三页切换、Tab、售罄态。

**⑧ 任务边界**
- 做：`Product`/`Category` 查询接口（含 C 端过滤 on_sale/display/stock）、Banner 接口（可先固定数据）、商品 VO 组装、分页。
- 不做：商品增删改（F7/F8）、下单（F4）、任何写操作。

---

### F3 · C 端商品详情与收藏  【前台】

**① 功能标题 / 说明**
展示商品图文详情、服务说明；支持收藏/取消收藏；库存>0 可「单独购买」进结算页，库存=0「已抢光」。

**② 功能归属**：前台（/api/c/product、/api/c/favorite）。

**③ 功能流程**
- 进 `product-detail.html`（F2 点卡带入 productId）→ 拉详情 → 多图轮播(1/4 角标)+价格+简介+服务说明行(可弹层)+图文卖点区块。
- 收藏：点收藏图标 → 未收藏则实心高亮+入收藏列表；已收藏再点取消+移除。
- 购买：库存>0 点「单独购买」→ 带 productId&qty=1 跳 `checkout.html`；库存=0 按钮灰「已抢光」不可点。

**④ 页面 / 交互 / 状态 / 异常提示**
- 详情页：多图轮播(页码角标)→价格(大红)/标题/简介→服务保障横条(正品/坏果包赔/24h退换,可点弹层)→图文卖点区块(大图+悬浮短标签+说明)→底部固定栏(首页/收藏图标 + 红「单独购买」,售罄变灰「已抢光」)。
- 异常：图片失败占位图；商品已下架→整页「该商品已下架」并隐藏购买按钮。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 数据变化：收藏→`Favorite` 增/删；购买→仅跳转不写库（下单在 F4）。
- 接口草案：
  - `GET /api/c/product/{id}` → data{详情VO, 含 album[],intro,detail,detailSub,services[],stock,onSale, collected(当前用户是否收藏)}
  - `POST /api/c/favorite`   body{productId} (鉴权) → 收藏
  - `DELETE /api/c/favorite/{productId}` (鉴权) → 取消
  - `GET /api/c/favorite/list` (鉴权) → 收藏列表（F6 复用）
- 协作边界：`collected` 由后端按当前 userId 判断；下架(`onSale=false`)后端在 VO 标记，前端隐藏按钮；收藏需登录（未登录引导登录）。

**⑥ 验收条件**
- 成功：详情多图轮播带页码；服务说明弹层正常；收藏切换图标状态+列表同步；库存>0 进结算；库存=0「已抢光」不可点。
- 失败/边界：未登录点收藏→引导登录；已下架→整页提示且不可买；图片失败占位。

**⑦ 测试方式**
- 接口：curl 详情/收藏；DB 改 `stock=0`/`on_sale=false` 验前端。
- 页面：web dev 走详情→收藏→购买→结算。

**⑧ 任务边界**
- 做：商品详情接口(含 album/服务/收藏态)、收藏增删查接口、`Favorite` 实体仓库、联合唯一约束。
- 不做：下单支付（F4）、商品管理（F7）。

---

### F4 · C 端下单与支付（购物流程）  【前后台都涉及】

**① 功能标题 / 说明**
从详情进结算页，确认商品/数量/金额，选支付方式（余额/微信）完成下单支付；含库存二次校验、15 分钟超时取消、支付状态联动。

**② 功能归属**：前台为主（/api/c/order、/api/c/pay）；后台支付/库存逻辑在后端（属订单模块+支付模块）。

**③ 功能流程**
- 进 `checkout.html`（带 productId&qty）→ 拉商品/数量/应付款 → 选支付方式（余额充足默认勾选并显余额；不足则微信默认且余额置灰；二者互斥单选）→ 点「立即支付」。
- 后端：再次校验库存充足 → 扣库存(乐观锁) + 生成 `Order`(状态 `PENDING_PAY`) → 调支付：
  - 余额支付：事务内扣 `User.balance` + 记 `PaymentFlow` + 订单转 `PENDING_SHIP`(配送)/`PENDING_VERIFY`(自提) + 写 `OrderItem` 快照。
  - 微信支付：[假设 Mock] 调起→(Mock 回调成功)→同上流转；失败保留 `PENDING_PAY`。
- 成功→跳 `my-orders.html` 对应状态；失败(库存不足)→提示「商品库存不足，下单失败」回详情。
- 超时：订单生成 15 分钟内未支付 → 定时任务扫 `PENDING_PAY` 且超 15min → 转 `CANCELLED` + 释放库存。

**④ 页面 / 交互 / 状态 / 异常提示**
- 结算页：导航「购物流程」+ 商品卡(图/标题/红价/x1) + 支付方式列表(图标+名称+余额值+单选圆点,选中绿勾) + 底部结算条(左「应付款：¥xx」右红「立即支付」)。
- 异常：微信支付取消→订单留 `PENDING_PAY` 回结算提示「支付未完成，请重新支付」；库存不足→「商品库存不足，下单失败」引导回详情；网络异常 toast。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 概念：`fulfill_type`(1自提/2配送) 决定支付后状态；库存预扣用 MySQL 乐观锁 `@Version`（Redis 未装，按 §1.3 降级）；`order_no` 唯一且生成核销码 `verify_code`。
- 数据变化：新增 `Order`+`OrderItem`；`Product.stock`-qty(乐观锁)；`User.balance`-payAmount(余额)；`PaymentFlow`+1；超时则 stock 回滚、order 取消。
- 接口草案：
  - `POST /api/c/order/create` body{productId,qty,payType,fulfillType,address?,receiverName?,receiverPhone?,pickupStore?} (鉴权) → data{orderNo,amount,status}
  - `POST /api/c/pay/balance` body{orderNo} (鉴权) → 余额支付
  - `POST /api/c/pay/wxpay`   body{orderNo} (鉴权) → [Mock] 返回唤起参数（MVP 直接成功）
  - `POST /api/c/order/cancel` body{orderNo} (鉴权) → 取消并释放库存
- 协作边界：前端只传参+展示；**库存校验/扣减/订单状态机/支付全在后端事务内**；支付回调(Mock)后端处理；越权校验(订单必须属当前 user)。

**⑥ 验收条件**
- 成功：余额充足默认余额支付且下单成功→状态对应；微信( Mock)下单成功；库存实时扣减；订单 15min 内未付自动取消并释放库存。
- 失败：库存被抢光→拦截提示回详情；微信取消→留 `PENDING_PAY`；余额不足→微信默认且余额置灰。
- 边界：并发下单不超卖（乐观锁）；重复支付幂等（trade_no 去重）；订单归属校验防越权。

**⑦ 测试方式**
- 接口：curl create→pay→查 order 状态；DB 并行改 `stock` 验证乐观锁不超卖；造 `PENDING_PAY` 并改 `create_time` 验定时任务释放。
- 页面：web dev 走详情→结算→支付→订单。
- 日志：观察库存扣减 SQL、定时任务扫描、事务回滚。

**⑧ 任务边界**
- 做：`Order`/`OrderItem`/`PaymentFlow` 实体仓库；下单(库存二次校验+乐观锁+快照+状态机)；余额支付；微信支付 Mock 接口+TODO 标记；15min 超时 `@Scheduled` 扫描；取消释放库存。
- 不做：真实微信商户号联调(待申请)、退款审核(属 F9)、余额充值、对象存储(用本地)。

---

### F5 · C 端我的订单  【前台】

**① 功能标题 / 说明**
按状态(全部/待付款/已付款)查看历史订单；支持取消、去支付、查看物流、确认收货；自提订单显「待自提」不显「确认收货」。

**② 功能归属**：前台（/api/c/order）。

**③ 功能流程**
- 进 `my-orders.html` → 默认「全部」Tab 倒序列表 → 切「待付款」仅显 `PENDING_PAY`。
- `PENDING_PAY` 卡：底部「取消订单」(二次确认浮层) +「去支付」(跳原订单支付,沿用 orderNo)。
- 配送+`PENDING_RECEIVE` 卡：「查看物流」+「确认收货」(→`COMPLETED`)。
- 自提+`PENDING_VERIFY` 卡：不显「确认收货」，显「待自提，请携带订单号到店核销」。

**④ 页面 / 交互 / 状态 / 异常提示**
- 订单页：导航「我的订单」+ 三 Tab(全部/待付款/已付款,选中绿下划线) + 订单卡(左上订单号/右上彩色状态标/中图标题数量/右下实付/底 1~2 按钮)。
- 异常：网络失败 toast；取消二次确认浮层；操作失败提示并保留状态。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 数据变化：取消→`CANCELLED`+释放库存；确认收货→`COMPLETED`；去支付→复用 F4 支付。
- 接口草案：
  - `GET /api/c/order/list?status=&page=&size=` (鉴权) → 分页(强制带 userId)
  - `GET /api/c/order/{orderNo}` (鉴权) → 详情
  - `POST /api/c/order/cancel` (鉴权) → 取消释放库存
  - `POST /api/c/order/confirm-receive` (鉴权) → 确认收货
- 协作边界：所有查询强制 `userId` 条件(防越权,技术方案 §4.1-1)；状态流转后端校验当前态合法。

**⑥ 验收条件**
- 成功：Tab 筛选正确；取消二次确认后释放库存；去支付沿用原单；配送确认收货→完成；自提不显确认收货而显提示。
- 失败/边界：操作非本人订单→403；非法状态流转→拦截；空列表正常。

**⑦ 测试方式**
- 接口：curl list(不同 status)/cancel/confirm；DB 造不同状态订单验前端。
- 页面：web dev 走订单各态操作。

**⑧ 任务边界**
- 做：订单列表/详情(带 userId)、取消、确认收货接口；状态校验。
- 不做：B 端核销/发货(F9)、退款(F9)、支付下单本身(复用 F4)。

---

### F6 · C 端个人中心与我的收藏  【前台】

**① 功能标题 / 说明**
「我的」页展示头像/昵称/余额+「待付款」「我的收藏」入口；收藏页管理已收藏商品（取消/空态）。

**② 功能归属**：前台（/api/c/user、/api/c/favorite 复用 F3）。

**③ 功能流程**
- 进 `my.html` → 顶部头像/昵称/余额 + 两入口(钱包「待付款」/星标「我的收藏」)。
- 进 `favorites.html` → 列表(图/标题/价/「去购买」/星标) → 点星标取消→实时移除；空→「暂无收藏商品，去逛逛吧」。

**④ 页面 / 交互 / 状态 / 异常提示**
- 我的页：导航「我的」+ 信息卡(头像/昵称+余额/联系人图标) + 2 宫格(待付款/我的收藏)。
- 收藏页：导航「我的收藏」+ 纵向列表(左图右文/价/绿「去购买」/黄实心星标)。
- 异常：空态提示；取消失败 toast。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 复用 F3 的 `GET /api/c/favorite/list`、`DELETE /api/c/favorite/{productId}`；`my.html` 余额来自 `User.balance`（`GET /api/c/user/profile` 复用 F1）。
- 协作边界：收藏列表与 F3 同源；「待付款」入口跳 `my-orders.html` 且预选「待付款」Tab。

**⑥ 验收条件**
- 成功：我的页显余额；收藏列表正确；取消实时移除；空态提示；去购买跳详情。
- 边界：未登录引导登录；余额 0 正常显。

**⑦ 测试方式**
- 接口：curl favorite/list；页面 web dev 走 my→favorites→取消。

**⑧ 任务边界**
- 做：个人中心页数据聚合（调 F1/F3 接口即可，无需新后端接口）；前端组装。
- 不做：新后端接口（全部复用 F1/F3）；充值。

---

### F7 · B 端商品管理  【后台】

**① 功能标题 / 说明**
管理员对商品 CRUD、上下架、排序、虚拟销量、删除（防误删有未完成订单的商品）。是 C 端商品数据源。

**② 功能归属**：后台（/api/b/product，需 B 端 JWT）。

**③ 功能流程**
- 进 `product-manage.html` → 列表(ID/缩略图/名称/价/上架开关/排序/虚拟销量/操作) + 按名称+分类筛选 + 分页。
- 上架开关切换→C 端 `onSale` 实时同步。
- 「添加商品」弹窗(名称/分类/简介/价/主图/相册/重量+单位/库存/预警/备注/详情/详情副)→必填校验→保存刷新。
- 列表改「排序」「虚拟销量」失焦保存→C 端排序/销量更新。
- 「删除」→无未完成订单则二次确认删除；有关联 `PENDING_*` 订单则拦截「该商品存在未完成订单，无法删除」。

**④ 页面 / 交互 / 状态 / 异常提示**
- 列表：面包屑「商品|商品管理」+ 筛选行(名称输入/分类下拉/搜索/右「添加商品」) + 表格(复选/ID/名称+缩略图/价/上架开关/排序可编/虚拟销量可编/修改·删除) + 分页(首页/上/下/尾)。
- 添加弹窗：纵向表单(字段见上) + 确定/取消；主图单传、相册多传(可删/「+」)。
- 异常：必填缺失→字段下「该项为必填」禁提交；价格≤0 或非数→「价格需为大于0的数字」；图片上传失败提示重试。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 概念：`on_sale` 控制 C 端可见；`virtual_sales` 仅展示不影响真实库存/成交；删除校验关联 `Order` 存在 `PENDING_PAY/SHIP/VERIFY`。
- 数据变化：增/改 `Product`；开关改 `on_sale`；排序/虚拟销量改对应列（失焦 `PUT`）。
- 接口草案：
  - `GET  /api/b/product/list?name=&categoryId=&page=&size=` → 分页
  - `POST /api/b/product`    body{全字段} → 新增(默认 on_sale 按表单)
  - `PUT  /api/b/product/{id}` body{全字段} → 编辑
  - `PUT  /api/b/product/{id}/onsale` body{bool} → 上下架
  - `PUT  /api/b/product/{id}/sort` body{int} → 排序
  - `PUT  /api/b/product/{id}/virtual-sales` body{int} → 虚拟销量
  - `DELETE /api/b/product/{id}` → 删除(校验未完成订单)
  - `POST /api/b/upload/image` (multipart) → 本地存储返回 URL `/uploads/xxx.jpg`
- 协作边界：图片上传后端落 `backend/uploads/` 并暴露静态资源；商品分类下拉来自 F8；删除校验在 Service 层。

**⑥ 验收条件**
- 成功：列表筛选/分页正确；开关实时同步 C 端；新增校验通过保存刷新；排序/虚拟销量失焦生效且 C 端同步；无关联订单删除成功。
- 失败：必填缺失/价格非法禁提交；有关联未完成订单删除被拦截并提示。
- 边界：相册多图增删；库存/预警为数字；图片上传失败可重试。

**⑦ 测试方式**
- 接口：Swagger 测各 CRUD；改 `on_sale` 后切到 F2 前端验 C 端隐藏/显示；DB 造 `PENDING_*` 订单验删除拦截。
- 页面：admin dev 走增改/开关/排序/删除。
- 日志：观察上传落盘、SQL 更新。

**⑧ 任务边界**
- 做：`Product` 全字段 CRUD 接口、上下架/排序/虚拟销量单字段更新、删除校验、图片上传(本地)、分页筛选。
- 不做：C 端展示逻辑(前端 F2)、订单( F9)、真实 COS/OSS(本地)。

---

### F8 · B 端分类管理  【后台】

**① 功能标题 / 说明**
分类 CRUD、排序、显示开关；删除时防误删仍有商品的分类。

**② 功能归属**：后台（/api/b/category）。

**③ 功能流程**
- 进 `category-manage.html` → 列表(排序/名称/是否显示开关/操作) + 「添加分类」弹窗(名称/logo/排序/是否显示默认关/描述,名称必填)。
- 关「是否显示」→ C 端首页入口+分类 Tab 同步不展示(历史订单不受影响)。
- 删除：分类下有商品→拦截「该分类下存在商品，请先移除或转移商品分类」；无商品→二次确认删除。

**④ 页面 / 交互 / 状态 / 异常提示**
- 列表：面包屑「商品|分类管理」+ 右上「添加分类」+ 表格(排序可编/名称/是否显示开关/修改·删除)。
- 添加弹窗：名称(必填)/logo 上传/排序/是否显示开关/描述 + 确定/取消。
- 异常：名称必填缺失提示；删除拦截提示。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 数据变化：增/改 `Category`；`display` 控制 C 端；删除校验 `Product.category_id` 无关联。
- 接口草案：
  - `GET  /api/b/category/list` → 全部(含 display)
  - `POST /api/b/category`    body{name,logo,sort,display,description}
  - `PUT  /api/b/category/{id}` body{...}
  - `PUT  /api/b/category/{id}/display` body{bool}
  - `DELETE /api/b/category/{id}` → 校验无关联商品
  - `GET  /api/c/category/list?display=true`（C 端，F2 复用）
- 协作边界：C 端只取 `display=true`；删除校验 Service 层；logo 上传复用 F7 上传接口。

**⑥ 验收条件**
- 成功：列表/增改/显示开关同步 C 端；无商品分类删除成功。
- 失败：名称必填缺失提示；有商品分类删除被拦截。
- 边界：排序编辑生效；历史订单不受分类删除影响(订单存快照名称)。

**⑦ 测试方式**
- 接口：Swagger 测 CRUD；改 `display` 后 F2 验 C 端 Tab 增减。
- 页面：admin dev 走分类增改/开关/删除。

**⑧ 任务边界**
- 做：`Category` CRUD、显示开关、删除校验接口。
- 不做：C 端渲染(前端 F2)、商品关联转移工具(仅校验拦截)。

---

### F9 · B 端订单管理（核销/发货/退款）  【后台】

**① 功能标题 / 说明**
按状态/订单号筛选订单；查看详情；核销(自提)、标记发货(配送)、审核退款(同意原路退/驳回)。与 C 端状态实时联动，关键操作写操作日志。

**② 功能归属**：后台（/api/b/order，需 B 端 JWT）。

**③）功能流程**
- 进 `order-list.html` → 筛选(订单号/收货人/状态) + Tab(全部/待付款/待发货/待核销/已删除) → 卡片(图/名/原价/数量/实付/彩色状态标/查看)。
- `order-detail.html`：大标题订单号 + 信息条(下单/付款时间/用户/状态/支付) + 商品明细表 + 费用卡片(总额/配送费/已付/优惠) + 应付款汇总 + 操作按钮。
- 核销：`PENDING_VERIFY` 点「核销」确认→`COMPLETED` + 记 `OperationLog`(人/时间)。
- 发货：`PENDING_SHIP` 点「标记发货」确认→`PENDING_RECEIVE`(C 端显查看物流/确认收货)。
- 退款：`REFUNDING` 点「同意退款」→ 原路退(余额退余额/微信退微信)→`REFUNDED`；「驳回退款」填原因→回原状态并显原因。

**④ 页面 / 交互 / 状态 / 异常提示**
- 列表：面包屑「订单|订单列表」+ 筛选行 + 状态 Tab(选中高亮) + 卡片(上商品行/下灰字订单号·时间·收货人·手机·门店+查看)。
- 详情：见 §③；状态色标(待核销橙/已发货绿/已退款·已取消红)。
- 异常：重复核销→「当前订单状态不支持核销」拒操作；非待核销/待发货态操作被拦截；驳回需填原因。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 概念：状态机 `PENDING_PAY→PENDING_SHIP/PENDING_VERIFY→PENDING_RECEIVE→COMPLETED→REFUNDING→REFUNDED/REJECTED`(回退)。核销码 `verify_code` 供二期门店用。
- 数据变化：状态流转更新 `Order.status`；退款回充 `User.balance`(余额) / Mock 微信退；`OperationLog`+1；驳回写 `refund_reason`。
- 接口草案：
  - `GET  /api/b/order/list?orderNo=&receiver=&status=&page=&size=` → 分页
  - `GET  /api/b/order/{orderNo}` → 详情(含 items/费用)
  - `POST /api/b/order/{orderNo}/verify`   → 核销(校验 PENDING_VERIFY)
  - `POST /api/b/order/{orderNo}/ship`     → 发货(校验 PENDING_SHIP)
  - `POST /api/b/order/{orderNo}/refund/approve` → 同意退款(原路)
  - `POST /api/b/order/{orderNo}/refund/reject` body{reason} → 驳回
- 协作边界：状态流转后端严格校验前置态(防重复核销/错态操作)；退款金额回充与支付渠道一致；操作日志必写；与 F5 C 端状态实时一致(同源 DB)。

**⑥ 验收条件**
- 成功：筛选/分页正确；核销→完成+日志；发货→待收货(C 端同步)；同意退款→原路退+已退款；驳回→回退+显原因。
- 失败：非待核销核销被拒；非待发货发货被拒；重复操作拦截；驳回无原因禁提交。
- 边界：状态色标正确；已删除订单仅在「已删除」Tab 可见；大额退款金额核对。

**⑦ 测试方式**
- 接口：Swagger 测各状态操作；用 F4 造不同状态订单；重复核销验拦截；DB 查 `OperationLog`、余额回充。
- 页面：admin dev 走列表筛选/详情/核销/发货/退款。
- 日志：观察状态机校验、退款回充、操作日志。

**⑧ 任务边界**
- 做：B 端订单列表/详情、核销、发货、退款审核(余额真退+微信 Mock 退)、操作日志、状态校验。
- 不做：C 端下单(F4)、微信真实退款(商户号待申请)、二期门店独立账号。

---

### F10 · B 端账号登录与改密  【后台】

**① 功能标题 / 说明**
管理员账号密码登录后台；自助修改密码（原密码校验+强度+两次一致）；连续错 5 次锁 15 分钟。

**② 功能归属**：后台（/api/b/auth、/api/b/admin）。

**③ 功能流程**
- 进 `login.html` → 填账号+密码 → 点「登录」→ 正确进后台首页(默认商品管理)；错误提示「账号或密码错误」，错 5 次锁 15 分钟。
- 进 `change-password.html` → 填原/新/确认新 → 校验(原密码对+新密码强度+两次一致) → 「确认修改」成功提示重新登录。

**④ 页面 / 交互 / 状态 / 异常提示**
- 登录页：居中卡片(左插画/右白卡：标题+账号(人形)+密码(锁)+蓝「登录」)。
- 后台布局：左侧导航(商品/订单/账号)+ 右内容区 + 顶栏(系统名+版本+设置+退出+昵称)。
- 改密页：居中卡(原/新/确认新 + 确认修改)。
- 异常：错误提示不泄露具体项；锁定时提示「账号已锁定，请 15 分钟后再试」；原密码错→「原密码不正确」；两次新密码不一致→「两次输入的新密码不一致」。

**⑤ 概念 / 数据变化 / 接口草案 / 协作边界**
- 概念：`Admin.fail_count`/`lock_until` 实现锁定；密码 BCrypt；B 端 JWT 过期 2h。
- 数据变化：登录成功签发 Admin JWT；改密更新 `Admin.password`(BCrypt) 并废原 Token(重新登录)；失败 `fail_count++`，达 5 置 `lock_until=now+15min`。
- 接口草案：
  - `POST /api/b/auth/login` body{username,password} → {token,adminInfo}
  - `PUT  /api/b/admin/password` body{oldPwd,newPwd,confirmPwd} (B 鉴权) → 改密
  - `POST /api/b/auth/logout` (B 鉴权) → 退出(清 Token)
- 协作边界：登录失败计数与锁定在后端；前端做强度提示(8+位含字母数字)；越权用 B 角色 JWT 拦截。

**⑥ 验收条件**
- 成功：正确登录进后台；改密成功提示重登；强度/一致性校验生效。
- 失败：错误提示不泄露；错 5 次锁 15 分钟；原密码错/两次新密不一致拦截。
- 边界：锁定期间任何登录拒；解锁后计数清零；退出后 Token 失效。

**⑦ 测试方式**
- 接口：curl login(错 5 次验锁定)、password 改密；DB 查 `fail_count`/`lock_until`/`password`(BCrypt)。
- 页面：admin dev 走登录(错 5 次)/改密/退出。
- 日志：观察锁定逻辑、BCrypt。

**⑧ 任务边界**
- 做：`Admin` 实体仓库、B 端登录(锁定逻辑)、JWT(B 角色)、改密(BCrypt+强度)、退出。
- 不做：C 端用户(F1)、多角色/权限矩阵(二期)、短信/邮改密。

---

## 4. 跨功能统一约定（Agent 必读）

1. **认证拦截**：新增 `common/AuthInterceptor` + `WebMvcConfig` 注册；`/api/c/**` 与 `/api/b/**` 分别校验 C/B 角色 JWT，缺失/过期返回 40100/40101。登录类接口放行。
2. **越权防护（高优先级）**：所有订单/收藏/资料查询**强制带 userId**（从 JWT 取，不从前端传）；Service 层二次校验数据归属，越权返回 40300（技术方案 §4.1-1）。
3. **订单状态机**：集中在 `OrderService` 的状态流转方法，每次流转校验前置态合法，非法流转抛 `BizException(40900/40300)`。状态枚举：`PENDING_PAY/PENDING_SHIP/PENDING_VERIFY/PENDING_RECEIVE/COMPLETED/CANCELLED/REFUNDING/REFUNDED`。
4. **库存防超卖**：MVP 用 MySQL 乐观锁 `@Version`（Redis 未装，§1.3）。下单/支付前二次校验 `stock>=qty`，扣减失败(乐观锁冲突)重试或报「库存不足」。
5. **支付 Mock**：微信支付 MVP 用 Mock 成功回调（标记 `// TODO 微信商户号就绪后替换`），余额支付为真实可用通道。退款同理（微信 Mock 退）。
6. **图片存储**：本地 `backend/uploads/`，`WebMvcConfig` 加 `registry.addResourceHandler("/uploads/**").addResourceLocations("file:uploads/")`；上传接口返回 `/uploads/xxx`。预留 `StorageService` 接口便于二期换 COS/OSS。
7. **统一错误**：所有业务异常用 `BizException(code,msg)`，由 `GlobalExceptionHandler` 转 `ApiResponse`；参数校验用 `@Valid` + `MethodArgumentNotValidException` 处理器返回 40000。
8. **分页**：B 端列表统一 `Pageable` + 返回 `{content,total,page,size,totalPages}`；C 端列表可返回全量或分页（MVP 量小可全量）。
9. **时间/金额**：时间 `yyyy-MM-dd HH:mm:ss`；金额 `BigDecimal`，单位元，前端展示 `¥xx.xx`。
10. **Swagger**：新 Controller 加 `@Tag`/`@Operation`，便于开发期在 `/swagger-ui.html` 联调。

---

## 5. 开发切片建议（里程碑）

> 依技术方案「6 周开发 / 2026-09-07 提测」。建议切片（每片可独立提测）：

| 切片 | 内容 | 功能点 | 阻塞项 |
|---|---|---|---|
| S1 地基 | 实体/仓库/JWT/全局异常/统一响应/图片上传/拦截器 | 公共 | 无 |
| S2 账户 | C 端注册登录资料(F1) + B 端登录改密(F10) | F1,F10 | 无 |
| S3 商品 | 商品+分类 CRUD/上下架/排序/虚拟销量(F7,F8) + C 端浏览(F2) | F7,F8,F2 | 无 |
| S4 交易 | 详情/收藏(F3) + 下单支付/超时(F4) + 我的订单(F5) + 个人中心/收藏(F6) | F3,F4,F5,F6 | 微信支付(Mock) |
| S5 履约 | B 端订单管理:核销/发货/退款(F9) | F9 | 微信退款(Mock) |
| S6 联调 | 前后端联调 + Swagger 用例 + 越权/并发压测 | 全部 | 无 |

**全局 BLOCKER（需产品/架构尽快拍板）**：微信支付商户号（影响 F4/F9 真实交易闭环）、图片云存储服务商（影响 F7/F8 上传，MVP 已用本地降级）。

---

> 文档结束。开发 Agent 实施时：先读 §1 现状与 §4 统一约定，再按功能点 §3 落地；切片按 §5。任何与 PRD 冲突处以 PRD 为准，冲突无法判断时停止并询问。
