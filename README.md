# 🍳 IntelligentRecipe — 智能食谱、AI 厨房与美食社区 Android 客户端

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.0.21" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose Material 3" />
  <img src="https://img.shields.io/badge/Min%20SDK-33-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Min SDK 33" />
  <img src="https://img.shields.io/badge/Target%20SDK-35-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Target SDK 35" />
  <img src="https://img.shields.io/badge/Architecture-Clean%20Architecture%20%2B%20MVI-F28E2B?style=flat-square" alt="Clean Architecture + MVI" />
  <img src="https://img.shields.io/badge/Backend%20API-v2.1%20(19%20Modules%20%2F%20101%20APIs)-0EA5E9?style=flat-square" alt="Backend API v2.1" />
  <img src="https://img.shields.io/badge/Security-JWT%20Dual%20Token%20%2B%20HMAC--SHA256-000000?style=flat-square&logo=jsonwebtokens&logoColor=white" alt="JWT + HMAC-SHA256" />
</p>

**IntelligentRecipe** 是一款基于 **100% Kotlin** 与 **Jetpack Compose (Material 3)** 开发的现代化 Android 原生智能食谱、AI 厨房与美食社区应用。项目严格遵循 **Clean Architecture** 三层解耦与 **MVI 单向数据流（State + Event）** 设计，完整对接后端 **v2.1（19 个业务模块、101 个 RESTful API）**，打通 **「菜谱探索与 UGC 创作 → 虚拟冰箱管理 → 智能厨房 2.0 推荐 → 智能购物清单闭环 → Gemini AI 多模态识图 / 清冰箱生成 / 食材替换 → 健康档案与周膳食计划 → 美食社区互动与管理后台治理」** 全链路体验。

---

## ✨ 核心功能模块

### 📖 1. 菜谱探索、多维高级检索与 UGC 原创创作
- **多维发现与检索**：支持分页浏览、热门榜、随机发现（「随便吃点」）、多分类标签筛选，以及融合关键词（标题/简介/食材名）、地区、难度、最大烹饪耗时、热量区间与排序策略（`popular` / `newest` / `fastest` / `low_calorie`）的高级组合筛选。
- **菜谱详情与互动**：展示食材明细（支持点击任意食材直接唤起 **AI 食材替换**）、图文步骤、按需触发的 **AI 营养分析**、点赞/收藏乐观更新、菜谱跟做「交作业」动态聚合、一键导入缺失食材至购物清单与烹饪打卡扣减冰箱库存。
- **UGC 菜谱编辑器**：支持上传封面图与步骤配图、关联食材字典、保存草稿（`DRAFT`）或发布（`PUBLISHED`）；完整适配后端安全约束，被管理员驳回（`REJECTED`）的菜谱对普通作者展示警示横幅并限制仅可修改保存为草稿。

### 🧊 2. 虚拟冰箱、智能厨房 2.0 与智能购物清单闭环
- **虚拟冰箱精细管理**：按存放区域（`FRIDGE` 冷藏 / `FREEZER` 冷冻 / `PANTRY` 常温）管理数量、单位与保质期；红/黄/绿状态标签自动区分已过期（`EXPIRED`）、临期（`EXPIRING_SOON`）与新鲜（`FRESH`），顶部临期预警横幅，支持批量入库、烹饪打卡扣减与一键清理过期食材。
- **智能厨房 2.0 推荐**：基于未过期冰箱库存或手选食材（客户端对齐 ≤100 项限制），支持难度/耗时/过敏原过滤，按 **匹配率 + 临期加权 - 缺料惩罚** 综合评分排序，清晰展示已有/缺料清单并支持缺料一键加购。
- **智能购物清单闭环**：支持从菜谱或周膳食计划一键导入缺料、手动添加字典或自定义项、乐观勾选采购状态、清空已购项；结算入库虚拟冰箱支持配置默认存放区域、保质期天数以及 `clearSkippedCustom` 选项（默认保留未关联字典的自定义条目以防误删）。

### 🤖 3. AI 智能厨房（Google Gemini 2.5 Flash）
- **AI 拍冰箱 / 买菜小票识图**：客户端采样压缩上传图片，自动识别食材与数量并匹配本地食材字典 ID，一键勾选批量入库虚拟冰箱。
- **AI 拍餐盘估卡**：拍照估算菜品名称、总热量、蛋白质/脂肪/碳水配比、推测配料与健康点评。
- **AI 清冰箱创意菜谱**：自动优先消耗 3 天内临期食材并规避健康档案过敏原，支持指定耗时/菜系/口味偏好，开启自动保存时以草稿态（`DRAFT`）写入「我的菜谱」供确认后发布。
- **AI 食材替换助手 & 用量统计**：输入缺失或忌口食材获取精准换算比例与风味对比，同时可在用量页查看个人历史 AI 调用记录与总 Token 消耗。

### 🥗 4. 个人健康档案与周膳食计划
- **个人健康档案**：管理身高、体重、性别、年龄、健康目标（减脂 / 增肌 / 维持 / 控糖）、饮食偏好与过敏原；自动展示后端计算的 **BMI / 体型分类** 及基于 **Mifflin-St Jeor 公式**估算的每日热量与三大营养素目标。
- **周膳食计划**：7 日周历视图按早餐/午餐/晚餐/加餐排期菜谱；一键查看日期区间营养摄入汇总报表与目标达标率（含未分析菜谱提示）；一键生成扣除冰箱库存后的周采购清单，并通过后端 `saveToShoppingList=true` 单次原子同步去重写入智能购物清单。

### 💬 5. 美食社区、社交主页与站内通知中心
- **广场与关注流**：支持「广场 / 关注」双 Tab、多维排序、关键词搜索、最多 9 图动态发布（协程并发压缩上传）、关联参考菜谱（跟做交作业）、动态编辑与删除、全屏图片预览。
- **二级楼中楼评论与互动**：帖子与菜谱均支持一级评论、二级楼中楼回复（`@replyToUser`）、评论点赞与本人评论删除。
- **公开主页、关注与举报**：支持查看他人公开主页（资料、粉丝/关注数、Ta 的动态与公开菜谱）、关注/取关、粉丝/关注分页列表，以及覆盖动态/评论/菜谱/用户的通用举报弹窗（自动隐藏对本人内容的举报入口）。
- **站内通知中心**：点赞、评论、回复、关注与每日冰箱临期预警统一汇聚，支持未读角标、仅看未读筛选、单条点击标记已读并跳转目标页、一键全部已读。

### 🛡️ 6. 管理后台工作台（仅 `ADMIN` 角色可见）
- 基于角色探测与 JWT 声明严格控制入口可见性，完整接入 `/api/admin/**` 全部 12 个治理接口：
  - 数据与 AI Token 消耗总览看板
  - 用户分页检索、封禁/解封（联动立即吊销令牌）
  - 菜谱审核与上下架（`PUBLISHED` / `REJECTED` / `DRAFT`）
  - 食材字典 CRUD（增删改自动清空本地 Room 缓存保持同步）
  - 举报工单分页审核与联动处置（`removeTarget` 自动删帖/删评/下架菜谱/封禁用户）
  - DFA 敏感词库查询与热更新维护

---

## 🏗️ 业务闭环架构

```mermaid
flowchart LR
    A["AI 拍冰箱识图 / 采购结算"] --> B["虚拟冰箱 Pantry<br/>(分区 / 保质期 / 临期提醒)"]
    B --> C["智能厨房 2.0 推荐<br/>(匹配率 + 临期加权 - 缺料惩罚)"]
    B --> D["AI 清冰箱创意菜谱<br/>(默认保存草稿 DRAFT)"]
    H["个人健康档案<br/>(BMI / 热量目标 / 过敏原)"] -. "规避过敏原 & 营养对比" .-> C
    H -. "规避过敏原" .-> D
    C --> E["智能购物清单<br/>(缺料导入 / 采购勾选)"]
    E --> |"checkout-to-pantry<br/>(支持 clearSkippedCustom)"| B
    C --> F["烹饪打卡扣减库存"]
    F --> B
    C --> G["周膳食计划 & 营养报表"]
    G --> |"saveToShoppingList=true<br/>服务端原子同步去重"| E
    F --> I["美食社区交作业<br/>(9图动态 / 楼中楼评论 / 关注 / 通知)"]
```

---

## 🛠️ 技术栈

| 类别 | 技术选型与版本 | 说明 |
| :--- | :--- | :--- |
| **开发语言** | Kotlin `2.0.21` | 100% Kotlin + 协程并发 |
| **UI 框架** | Jetpack Compose (`BOM 2024.09.00`) + Material 3 | 声明式 UI、动态主题与扩展图标库 |
| **架构模式** | Clean Architecture + MVI | `UI (Compose)` ← `ViewModel (StateFlow / Event)` → `UseCase` → `Repository` → `Data` |
| **异步与响应式** | Kotlin Coroutines `1.9.0` + Flow | `StateFlow`、`debounce`、`flatMapLatest`、`async/awaitAll` |
| **依赖注入** | Hilt `2.51.1` (KSP `2.0.21-1.0.25`) | 模块化 DI（`NetworkModel`、`DatabaseModule`、`RepositoryModule`） |
| **网络与安全** | Retrofit `2.9.0` + OkHttp `4.12.0` + Gson `2.10.1` | 统一 `ApiResponse<T>` 解包、双令牌并发安全刷新、HMAC-SHA256 签名防重放、90s AI 专用超时通道 |
| **本地存储与缓存** | Room `2.6.1` + DataStore Preferences `1.2.0` | Room 食材字典与菜谱缓存 + DataStore 双令牌持久化与内存热缓存 |
| **图片加载与压缩** | Coil Compose `2.6.0` + `ImageDecoder` | 100MB 磁盘缓存 + 上传前 1920px 采样压缩与 ≤10MB 校验 |
| **页面导航** | Navigation-Compose `2.9.7` | 类型安全路由、游客态与会话失效全局跳转监听 |
| **单元测试** | JUnit `4.13.2` + MockK `1.13.8` + Coroutines Test `1.9.0` | 覆盖网络解包、双令牌刷新、HMAC 签名校时与 M1~M4 核心仓库（33 用例） |

---

## 📁 项目结构

```text
app/src/main/java/com/prictice/intelligentrecipe/
├── data/
│   ├── local/
│   │   ├── dao/                 # Room DAO（IngredientDao, RecipeDao）
│   │   ├── entity/              # Room 实体
│   │   ├── AppDatabase.kt       # Room 数据库定义
│   │   ├── SessionManager.kt    # 全局会话过期/登出事件总线
│   │   └── TokenManager.kt      # DataStore 双令牌持久化 + 内存热缓存
│   ├── mapper/                  # DTO → Domain Model 防腐层映射
│   ├── remote/
│   │   ├── api/                 # 18 个模块化 Retrofit 接口（覆盖全部 19 模块 101 接口）
│   │   ├── common/              # ApiResponse<T>、ApiException、safeApiCall 与全局错误码映射（含 503 熔断）
│   │   ├── dto/                 # 请求与响应 DTO
│   │   └── interceptor/
│   │       ├── TraceIdInterceptor.kt        # 自动生成 16 位 X-Request-Id 全链路追踪
│   │       ├── AuthInterceptor.kt           # 自动注入 Bearer AccessToken（豁免登录/校时/公开代理）
│   │       ├── TokenAuthenticator.kt        # 加锁串行双令牌轮换刷新 + 403 封禁处理
│   │       ├── ServerClockManager.kt        # /api/auth/server-time 半 RTT 时钟校准
│   │       └── AppSignatureInterceptor.kt   # HMAC-SHA256 签名防重放 + 时钟漂移 403 自动校时重试
│   └── repository/              # 17 个 Repository 实现
├── di/                          # NetworkModel、DatabaseModule、RepositoryModule
├── domain/
│   ├── model/                   # 纯 Kotlin 领域模型
│   ├── repository/              # Repository 抽象接口
│   └── use_case/                # 按业务模块组织的 UseCase 集合
├── ui/
│   ├── admin/                   # 管理后台工作台（看板/用户/菜谱/食材/举报/敏感词）
│   ├── ai/                      # AI 智能厨房（识图/估卡/生成菜谱/食材替换/用量）
│   ├── auth/                    # 登录 / 注册（支持游客先行浏览）
│   ├── common/                  # 通用组件（楼中楼评论、举报弹窗、全屏看图）
│   ├── detail/                  # 菜谱详情、AI 营养分析、食材替换、交作业与评论
│   ├── health/                  # 个人健康档案（BMI & 每日营养目标）
│   ├── home/                    # 首页发现、热门榜、随机推荐、多维高级筛选
│   ├── mealplan/                # 周膳食计划、营养汇总报表与周采购清单
│   ├── navigation/              # Navigation-Compose 路由图与会话导航守卫
│   ├── pantry/                  # 虚拟冰箱分区管理、临期预警、添加食材与智能厨房 2.0
│   ├── post/                    # 社区广场/关注流、发帖/编辑、帖子详情与评论
│   ├── profile/                 # 个人中心、我的菜谱/动态/收藏、编辑资料与改密
│   ├── recipe/editor/           # UGC 菜谱创建与编辑
│   ├── shopping/                # 智能购物清单与结算入库虚拟冰箱
│   ├── social/                  # 公开主页、关注/粉丝列表、站内通知中心
│   └── theme/                   # Material 3 配色与排版系统
└── util/                        # ImageCompressor、JwtRoleParser、TimeUtils（java.time）等
```

---

## 💡 工程与安全亮点

- **生产级双令牌 + HMAC-SHA256 防重放体系**：
  - `TokenAuthenticator` 通过互斥锁串行刷新一次性 `Refresh Token`，并发 401 请求自动复用已刷新的最新 `Access Token` 杜绝“刷新风暴”；刷新接口返回 `403`（账号封禁）或令牌吊销时立即清理本地凭据并通知 UI 跳转登录。
  - `AppSignatureInterceptor` 挂载在 OkHttp `NetworkInterceptor` 层，确保每一次实际网络传输（包含 401 刷新后的自动重试）都生成全新 `X-Nonce` 与时间戳签名，彻底避免重放校验冲突；普通请求采用 `SHA256(body)`，`multipart/*` 上传采用 `MULTIPART:<ContentLength>` 免缓冲验签；配合 `ClockSkewRetryInterceptor` 在遇到时钟漂移 403 时自动调用 `/api/auth/server-time` 校时并重放。
- **三通道 OkHttp 客户端隔离**：
  - `@BaseOkHttpClient`（无鉴权，专供 `/api/auth/refresh` 与 `/api/auth/server-time`，避免递归 401）
  - `@MainOkHttpClient`（常规业务，30s 读写超时 + 自动鉴权刷新）
  - `@AiOkHttpClient`（AI 专用，90s 读超时 / 60s 写超时，适配 Gemini 多模态识图与菜谱生成）
- **图片压缩与客户端合规校验**：
  - `ImageCompressor` 在上传前基于 `ImageDecoder` 按最大边 1920px 采样缩放并重编码 JPEG（≤ 10MB，天然满足后端 `≤ 4096×4096 / 16MP` 防解压炸弹与大小校验），消除 `readBytes()` OOM 风险。
- **响应式搜索与乐观交互**：
  - 基于 `StateFlow` + `distinctUntilChanged` + 动态 `debounce` + `flatMapLatest` 自动取消陈旧搜索请求；点赞、收藏、购物清单勾选与通知已读均支持乐观更新与失败回滚。

---

## 🚀 快速开始

### 环境要求

- **Android Studio**：Meerkat 或更高版本（支持 AGP `8.9.0`）
- **JDK**：11
- **Android SDK**：Compile SDK `35` / Target SDK `35` / Min SDK `33`（Android 13+）

### 1. 克隆项目

```bash
git clone https://github.com/Q1430/IntelligentRecipe.git
cd IntelligentRecipe
```

### 2. 配置后端地址与客户端签名（`local.properties`）

项目通过根目录 `local.properties` 注入 `BuildConfig`（**切勿将包含真实密钥的 `local.properties` 提交到 Git**）：

- **本地开发联调（默认关闭签名）**：
  ```properties
  # Android 模拟器访问宿主机本地 Spring Boot 服务
  API_BASE_URL=http://10.0.2.2:8080/
  # 或真机访问局域网服务：API_BASE_URL=http://192.168.1.189:8080/
  ```

- **连接生产 Docker Nginx 网关（开启 HMAC-SHA256 签名防重放）**：
  ```properties
  API_BASE_URL=http://<服务器公网IP>:18080/
  APP_SIGNATURE_ENABLED=true
  APP_ID=android-v1
  APP_ANDROID_SECRET=<与后端 .env.prod 中 APP_ANDROID_SECRET 一致的密钥>
  ```

### 3. 构建与运行测试

使用 Android Studio 打开项目等待 Gradle 同步完成直接点击 **Run**，或在终端执行：

```bash
# 构建 Debug APK
./gradlew :app:assembleDebug

# 运行全部单元测试（33 个用例）
./gradlew :app:testDebugUnitTest
```

> Windows PowerShell 请将 `./gradlew` 替换为 `.\gradlew.bat`。

---

## 📚 相关文档

- 📖 [后端 v2.1 完整 RESTful API 接口文档](./doc/v2/API_Documentation.md)（19 模块 · 101 接口 · HMAC 签名防重放规范）
- 🧩 [后端服务说明文档](./doc/v2/README.md)
- 📋 [Android 端 API 迁移与验收清单](./doc/API_Migration_Checklist.md)

---

## 📸 界面预览

> 可将运行截图放入仓库的 `screenshots/` 目录后替换下方链接展示：
>
> | 首页菜谱 & 高级检索 | 菜谱详情 & AI 营养分析 | 虚拟冰箱 & 智能厨房 2.0 | AI 识图 & 周膳食计划 | 美食社区 & 通知中心 |
> | :---: | :---: | :---: | :---: | :---: |
> | <!-- ![Home](screenshots/home.png) --> | <!-- ![Detail](screenshots/detail.png) --> | <!-- ![Pantry](screenshots/pantry.png) --> | <!-- ![AI](screenshots/ai_mealplan.png) --> | <!-- ![Community](screenshots/community.png) --> |

---

## 📄 License

本项目仅供学习与交流使用。
