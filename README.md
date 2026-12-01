# IntelligentRecipe（智能食谱 App）

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-33-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/Target%20SDK-35-3DDC84?logo=android&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20Architecture%20%2B%20MVI-orange)

**IntelligentRecipe** 是一款基于 **100% Kotlin** 与 **Jetpack Compose** 开发的现代化 Android 智能食谱与美食社区应用。项目严格遵循 **Clean Architecture** 分层规范与 **MVI 单向数据流（State + Event）** 设计，集菜谱浏览与 AI 营养分析、智能冰箱食材管理、智能配菜推荐、美食社区互动及个人中心于一体。

---

## ✨ 核心功能

- **🍽️ 菜谱发现与 AI 营养分析**
  - 支持菜谱分页浏览、多分类标签筛选与关键词防抖搜索。
  - 菜谱详情页展示食材清单与详细步骤，并并发拉取 **AI 营养健康分析**（热量、蛋白质、脂肪、碳水、适宜人群及健康建议）。
  - 支持菜谱收藏，采用乐观更新与失败回滚机制保障交互流畅度。
- **🧊 智能冰箱与配菜推荐**
  - 管理个人冰箱食材库存，记录数量与保质期，支持防抖搜索并快速添加食材。
  - 支持基于冰箱全部库存或手动勾选部分食材，一键智能匹配可制作菜谱。
- **💬 美食社区广场**
  - 支持帖子分页浏览、多维度排序（默认 / 最新 / 热度 / 最后评论）及防抖搜索。
  - 支持发布图文动态（最多选择 9 张图片并发上传，并可搜索关联菜谱）。
  - 支持帖子点赞、详情浏览与评论互动。
- **👤 账号认证与个人中心**
  - 完整的注册、登录与退出登录流程，本地持久化认证 Token 并自动注入请求头。
  - 支持查看个人收藏与发布记录、编辑个人资料（头像上传、昵称、简介）及修改密码。

---

## 🛠️ 技术栈

| 类别 | 技术选型 |
| :--- | :--- |
| **开发语言** | Kotlin 2.0.21 |
| **UI 框架** | Jetpack Compose (BOM 2024.09.00), Material 3 |
| **架构模式** | Clean Architecture + MVI（`State` / `Event` / `StateFlow`） |
| **异步与响应式** | Kotlin Coroutines, Flow (`StateFlow`, `debounce`, `flatMapLatest`) |
| **依赖注入** | Hilt 2.51.1 (KSP) |
| **网络与序列化** | Retrofit 2.9.0, OkHttp 4.12.0, Gson 2.10.1 |
| **数据持久化** | Jetpack DataStore (Preferences) |
| **图片加载** | Coil Compose 2.6.0 |
| **页面导航** | Navigation-Compose 2.9.7 |

---

## 🏗️ 项目架构

项目采用 **Clean Architecture** 三层解耦设计，数据流向清晰、职责单一：

```text
app/src/main/java/com/prictice/intelligentrecipe/
├── data/                        # 数据层
│   ├── local/                   # 本地存储（TokenManager - DataStore）
│   ├── mapper/                  # DTO → Domain Model 映射与数据清洗（防腐层）
│   ├── remote/                  # 远程数据源
│   │   ├── api/                 # Retrofit API 接口定义
│   │   ├── dto/                 # 网络请求与响应模型
│   │   └── interceptor/         # AuthInterceptor（自动注入 Bearer Token）
│   └── repository/              # Repository 接口实现
├── domain/                      # 领域层（纯业务逻辑，不依赖 Android 框架）
│   ├── model/                   # 领域模型（Recipe, Post, UserPantry, Comment 等）
│   ├── repository/              # Repository 抽象接口
│   └── use_case/                # 独立业务用例（UseCase）
├── di/                          # Hilt 依赖注入模块（NetworkModel, RepositoryModule）
├── ui/                          # 表现层（Compose UI + ViewModel + State + Event）
│   ├── auth/                    # 登录 / 注册
│   ├── home/                    # 首页菜谱列表 / 搜索 / 分类筛选
│   ├── detail/                  # 菜谱详情与 AI 营养分析
│   ├── pantry/                  # 冰箱管理 / 添加食材 / 智能配菜匹配
│   ├── post/                    # 社区广场 / 发帖 / 帖子详情 / 评论
│   ├── profile/                 # 个人中心 / 编辑资料 / 修改密码
│   ├── navigation/              # Navigation-Compose 路由与底部导航栏
│   └── theme/                   # Material 3 主题配置
└── util/                        # 通用工具类（文件处理、时间格式化等）
```

---

## 💡 技术亮点

- **响应式防抖与竞态取消**：在首页、社区、食材搜索与发帖选菜谱等场景中，基于 `StateFlow` 结合 `distinctUntilChanged` + 动态 `debounce`（输入防抖 300ms，分类/排序切换 0ms 即时响应）+ `flatMapLatest` 自动取消过期请求，避免无效请求与旧响应覆盖新结果。
- **协程并发处理**：发帖上传多图时通过 `MultipartBody` 与协程 `async` + `awaitAll` 并发上传（最多 9 张）并精准定位失败图片；菜谱详情页并发请求菜谱详情与 AI 营养分析数据。
- **分层防腐与状态管理**：通过 `DTO → Mapper → Domain Model` 隔离后端接口变更并统一处理空安全与时间格式；UI 层基于 `State` + `Event` 单向数据流驱动重组，并对点赞/收藏实现乐观更新与失败回滚。
- **无感鉴权机制**：基于 Jetpack DataStore 持久化存储 Token，通过自定义 OkHttp `AuthInterceptor` 自动为网络请求注入 `Authorization: Bearer <token>` 请求头。

---

## 🚀 快速开始

### 环境要求

- **Android Studio**：Meerkat 或更高版本（支持 AGP 8.9.0）
- **JDK**：11
- **Android SDK**：Compile SDK 35 / Min SDK 33（Android 13+）

### 配置与运行

1. **克隆项目**

   ```bash
   git clone https://github.com/Q1430/IntelligentRecipe.git
   cd IntelligentRecipe
   ```

2. **配置后端服务地址**

   打开 `app/src/main/java/com/prictice/intelligentrecipe/di/NetworkModel.kt`，将 `BASE_URL` 修改为你部署的后端服务地址：

   ```kotlin
   private const val BASE_URL = "http://10.0.2.2:8080" // Android 模拟器访问宿主机本地服务示例
   ```

3. **构建并运行**

   使用 Android Studio 打开项目等待 Gradle 同步完成，点击 **Run**，或在终端执行：

   ```bash
   ./gradlew assembleDebug
   ```

---

## 📸 界面预览

> 可将运行截图放入仓库的 `screenshots/` 目录后替换下方链接展示：
>
> | 首页菜谱 | 菜谱详情 & AI 分析 | 智能冰箱 & 匹配 | 美食社区 |
> | :---: | :---: | :---: | :---: |
> | <!-- ![Home](screenshots/home.png) --> | <!-- ![Detail](screenshots/detail.png) --> | <!-- ![Pantry](screenshots/pantry.png) --> | <!-- ![Community](screenshots/community.png) --> |

---

## 📄 License

本项目仅供学习与交流使用。
