# 毕业论文素材库 —— 后端部分（Spring Boot）

> **用途**：此文档作为毕业论文写作的原始素材库，记录后端的真实实现细节、设计决策与开发过程。
> 待前端素材文档生成后，与本文档合并为完整素材库，再交由AI辅助生成论文各章节草稿。

---

## 一、项目概览

### 1.1 项目定位

本项目后端是"智能食谱推荐系统"的服务端，基于 Spring Boot 构建 RESTful API，为 Android 客户端提供数据支撑。核心创新点是**"据材找菜"逆向推荐机制**：用户录入冰箱中现有食材，系统自动匹配最优菜谱，改变传统食谱App"人找菜"的被动模式。

### 1.2 技术栈总览

| 层次 | 技术选型 | 版本/说明 |
|------|---------|---------|
| Web框架 | Spring Boot | RESTful API |
| 持久层 | MyBatis + MyBatis Generator | XML Mapper方式 |
| 分页 | PageHelper | 自动拦截SQL注入LIMIT |
| 安全认证 | Spring Security + JJWT | HS256算法，无状态 |
| AI集成 | Google Gemini 2.5 Flash API | OkHttp调用，JSON结构化输出 |
| 文件存储 | MinIO | 对象存储，头像/帖子图片 |
| 数据库 | MySQL | 关系型，7张核心业务表 |
| 构建工具 | Maven | |
| 辅助工具 | Lombok | 减少样板代码 |

### 1.3 数据来源

菜谱基础数据通过 ETL 脚本从公开 API **TheMealDB** 获取导入，数据表中以 `source_origin` 和 `source_id` 字段记录来源，便于溯源与去重。

---

## 二、系统架构设计

### 2.1 分层架构

```
Android 客户端
      ↓  HTTP / JSON
  Controller 层（接口入口，参数校验）
      ↓
  Service 层（业务逻辑，核心算法）
      ↓
  Mapper 层（数据访问，MyBatis XML）
      ↓
  MySQL 数据库

  跨层组件：
  - Spring Security + JwtAuthFilter（请求鉴权）
  - GlobalExceptionHandler（统一异常处理）
  - MinIO（文件对象存储，独立于主链路）
  - GeminiService（外部AI服务调用）
```

### 2.2 项目包结构

```
com.recipe.recipe_backend
├── config/          # 配置类（Security、JWT过滤器、MinIO、ApplicationConfig）
├── controller/      # 控制器（11个Controller）
├── service/         # 业务层（12个Service）
├── mapper/          # MyBatis接口（11个Mapper）
├── entity/          # 数据库实体（含MyBatis Generator生成的Example类）
├── dto/             # 数据传输对象（请求/响应体）
└── utils/           # 工具类（SecurityUtils、Result、BusinessException、GlobalExceptionHandler）
```

### 2.3 接口清单（RESTful API）

| 模块 | 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|------|
| 认证 | POST | /api/auth/register | 公开 | 用户注册，返回JWT |
| 认证 | POST | /api/auth/login | 公开 | 用户登录，返回JWT |
| 菜谱 | GET | /api/recipes | 公开 | 菜谱列表（分页） |
| 菜谱 | GET | /api/recipes/{id} | 公开 | 菜谱详情 |
| 菜谱 | GET | /api/recipes/random | 公开 | 随机推荐10道菜 |
| 菜谱 | GET | /api/recipes/allcategories | 公开 | 所有分类列表 |
| 菜谱 | GET | /api/recipes/categories | 公开 | 按分类查询（多选） |
| 智能厨房 | GET | /api/smart-kitchen/recommend | **需登录** | 据冰箱食材推荐菜谱 |
| 智能厨房 | POST | /api/smart-kitchen/recommend/selected | **需登录** | 据选定食材推荐 |
| AI分析 | GET | /api/ai/analyze/{recipeId} | **需登录** | Gemini营养分析 |
| 冰箱 | GET | /api/pantry | **需登录** | 获取我的冰箱 |
| 冰箱 | POST | /api/pantry | **需登录** | 添加食材到冰箱 |
| 冰箱 | DELETE | /api/pantry/{ingredientId} | **需登录** | 从冰箱移除食材 |
| 收藏 | POST/DELETE/GET | /api/favorites | **需登录** | 收藏管理 |
| 帖子 | GET | /api/posts | 公开 | 社区帖子列表 |
| 帖子 | POST | /api/posts/createPost | **需登录** | 发布帖子 |
| 帖子 | DELETE | /api/posts/post/{id} | **需登录** | 删除帖子（抛BusinessException） |
| 帖子 | GET | /api/posts/myposts | **需登录** | 我的帖子 |
| 帖子 | GET | /api/posts/searchpost | 公开 | 搜索帖子 |
| 评论 | GET/POST | /api/comments | 混合 | 评论管理 |
| 点赞 | POST/DELETE | /api/likes | **需登录** | 点赞/取消点赞 |
| 用户 | GET/PUT | /api/users | **需登录** | 个人资料管理 |
| 食材 | GET | /api/ingredients | 公开 | 食材列表 |
| 文件 | POST | /api/files/upload | **需登录** | 上传图片到MinIO |

---

## 三、数据库设计

### 3.1 核心实体

**users**（用户表）
```java
// User 实体实现了 Spring Security 的 UserDetails 接口
// 字段：id, username, email, passwordHash, avatarUrl, nickname, bio, role, createdAt, updatedAt
// 设计决策：直接让 User 实体实现 UserDetails，省去额外的 UserDetailsAdapter 包装类
// password 字段映射到 passwordHash，通过重写 getPassword() 返回 passwordHash
```

**recipes**（菜谱主表）
```sql
-- 主要字段：id, title, cover_image_url, video_url, difficulty, cooking_time,
--          category, source_origin, source_id, author_id,
--          view_count, like_count, favorite_count, description(LONGTEXT)
-- description 设计为 BLOB 类型，MyBatis 区分 BaseResultMap 和 ResultMapWithBLOBs
-- 列表查询用 BaseResultMap（不查description），详情查询用 ResultMapWithBLOBs
```

**recipe_ingredients**（菜谱-食材关联表，核心）
```sql
-- 字段：id, recipe_id, ingredient_id, amount(用量，如"2个")
-- 这是多对多关系的中间表，搜索算法的核心依赖
```

**recipe_steps**（烹饪步骤表）
```sql
-- 字段：id, recipe_id, step_number, instruction, image_url
```

**ingredients**（食材字典表）
```sql
-- 字段：id, name, category
```

**user_pantry**（数字冰箱表）
```sql
-- 字段：id, user_id, ingredient_id, quantity, expire_date
-- 用户与食材多对多，额外记录数量和过期日期
```

**recipe_ai_analysis**（AI分析缓存表）
```sql
-- 字段：id, recipe_id, calories, protein, fat, carbs, health_tips, suitable_for
-- 作为 Gemini API 结果的持久化缓存，避免重复调用付费API
```

**posts / post_images / comments / likes / user_favorites**（社区模块表）

### 3.2 关键设计决策：为什么不用JPA而用MyBatis

> **我的考虑**：项目中有一条复杂的多对多聚合查询（据食材匹配菜谱并按匹配数量排序），JPA/Hibernate 的 HQL 难以优雅表达这种聚合逻辑，而 MyBatis 的 XML 可以直接写原生 SQL，控制力更强。此外，对于 `recipe_steps` 和 `recipe_ingredients` 的组装，我选择在 Service 层分别查询后在内存中手动组装（避免 JOIN 产生笛卡尔积问题），而非写一个大 JOIN 语句，MyBatis 的方式在这里更清晰。

---

## 四、核心功能实现

### 4.1 【核心创新】据材找菜逆向推荐算法

**实现位置**：`SmartKitchenService.java` + `RecipeMapper.xml`

**核心SQL**：
```xml
<select id="searchByIngredientIds" resultMap="BaseResultMap">
    SELECT r.*, COUNT(ri.ingredient_id) as match_count
    FROM recipes r
    JOIN recipe_ingredients ri ON r.id = ri.recipe_id
    WHERE ri.ingredient_id IN
    <foreach item="item" collection="ingredientIds" open="(" separator="," close=")">
        #{item}
    </foreach>
    GROUP BY r.id
    ORDER BY match_count DESC
    LIMIT 20
</select>
```

**算法逻辑说明**：
- 将用户冰箱中所有食材ID组成列表，作为 `IN` 查询条件
- JOIN 菜谱-食材关联表，统计每道菜与用户食材的**重合数量** `match_count`
- `GROUP BY r.id` 对每道菜去重聚合
- `ORDER BY match_count DESC` 使"能用掉用户最多现有食材的菜"排在最前面
- `LIMIT 20` 控制返回数量避免过多

**业务层实现**（两种调用模式）：
```java
// 模式1：自动读取用户冰箱（需要登录）
public List<RecipeDto> recommendRecipes() {
    Long userId = SecurityUtils.getCurrentUserId();
    List<Long> myIngredients = pantryService.selectByUserId().stream()
            .map(PantryDto::getIngredientId).toList();
    if (myIngredients.isEmpty()) return List.of(); // 冰箱为空返回空列表
    List<Recipe> recipes = recipeMapper.searchByIngredientIds(myIngredients);
    return recipes.stream().map(this::convertToDto).collect(Collectors.toList());
}

// 模式2：用户手动勾选食材推荐（不强依赖冰箱数据）
public List<RecipeDto> recommendBySelectedIngredients(List<Long> selectedIngredientIds) {
    if (selectedIngredientIds.isEmpty()) return List.of();
    List<Recipe> recipes = recipeMapper.searchByIngredientIds(selectedIngredientIds);
    return recipes.stream().map(this::convertToDto).collect(Collectors.toList());
}
```

**设计亮点**：提供两种入口，既支持"一键推荐（自动读冰箱）"，也支持"自选推荐（灵活指定食材）"，提升了系统的使用灵活性。

---

### 4.2 JWT无状态安全认证

**实现位置**：`JwtService.java` + `JwtAuthFilter.java` + `SecurityConfig.java` + `AuthService.java`

**认证流程**：
```
注册/登录 → AuthService → JwtService.generateToken() → 返回Token给客户端
                                    ↓
每次请求 → JwtAuthFilter.doFilterInternal()
         → 从 Authorization Header 提取 Bearer Token
         → JwtService.extractUsername() 解析用户名
         → UserDetailsService.loadUserByUsername() 查数据库
         → JwtService.isTokenValid() 校验签名+有效期
         → 写入 SecurityContextHolder → 请求放行
```

**关键实现细节**：
```java
// JwtAuthFilter 继承 OncePerRequestFilter，保证每次请求只执行一次过滤
// Token 格式：Authorization: Bearer <token>
// 算法：HS256，密钥从 application.yml 读取（${jwt.scret-key}）
// 有效期：86400000ms = 24小时（可在配置文件调整）
// 无状态：SessionCreationPolicy.STATELESS，服务端不保存任何Session
```

**权限配置（SecurityConfig）**：
```java
// 公开接口（无需登录）：
// - /api/auth/** （注册、登录）
// - GET /api/recipes/** （查看菜谱）
// - GET /api/ingredients/**
// - GET /api/posts/**
// - GET /api/comments/**
// - /error

// 其余全部需要JWT认证
```

**User实体的特殊设计**：
```java
// User 实体直接实现 UserDetails 接口
// getPassword() 返回 passwordHash 字段
// getAuthorities() 暂时返回空集合（当前版本不做细粒度权限控制）
// 密码存储：BCrypt加密（passwordEncoder.encode()）
```

**遇到的问题**：
- 前端调用时忘记加 `Bearer ` 前缀（有空格），导致 `authHeader.startsWith("Bearer ")` 判断失败，一直返回401，排查花了一段时间。
- 密钥需要是有效的Base64编码字符串，否则 `Decoders.BASE64.decode()` 会抛异常。

---

### 4.3 AI营养分析（Gemini集成）

**实现位置**：`GeminiService.java` + `RecipeAnalysisService.java`

**整体流程**：
```
前端请求 /api/ai/analyze/{recipeId}
    → RecipeAnalysisService.recipeAiAnalysis()
    → 先查 recipe_ai_analysis 表（数据库缓存）
    → 命中：直接返回（"极速模式"）
    → 未命中：
        → 查 recipes 表获取标题
        → 查 recipe_ingredients + ingredients 组装食材字符串（如 "2个 鸡蛋, 100g 面粉"）
        → 调用 GeminiService.analyzeRecipe()
        → Gemini 返回 JSON → 清洗 markdown 代码块标记
        → Gson 反序列化为 RecipeAiAnalysis 实体
        → 存入数据库（下次命中缓存）
        → 返回结果
```

**Prompt设计**：
```java
String promptText = String.format(
    "分析菜谱: \"%s\"。食材: %s。请返回 JSON: " +
    "{calories(int), protein(str), fat(str), carbs(str), healthTips(str), suitableFor(str)}",
    recipeTitle, ingredients
);
```

**关键技术细节**：
- 使用 OkHttp 而非 RestTemplate，原因：OkHttp 连接池管理更成熟，且可以精细设置三个超时参数
- connectTimeout: 30s，writeTimeout: 30s，readTimeout: **60s**（AI响应较慢，读取超时需更长）
- API端点：`https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent`
- 鉴权方式：请求头 `x-goog-api-key`
- 请求体结构：`contents → [{ parts → [{ text: promptText }] }]`

**响应解析**：
```java
// 从 candidates[0].content.parts[0].text 提取文本内容
// Gemini 有时会在JSON外包裹 ```json ... ``` markdown标记，需要清洗：
jsonResult = jsonResult.replace("```json","").replace("```","").trim();
```

**缓存策略**：AI分析结果永久缓存在 `recipe_ai_analysis` 表，避免对同一菜谱重复调用API（节省配额，响应更快）。

---

### 4.4 数字冰箱（UserPantry）

**实现位置**：`PantryService.java` + `PantryController.java`

**核心逻辑**：
- 添加食材时先检查是否已存在（`selectByUserIdAndIngredientId`），已存在则更新数量/过期日期，不存在则新增——**Upsert语义**
- 获取当前用户ID通过 `SecurityUtils.getCurrentUserId()` 从 Spring Security 上下文提取，无需在Controller传递userId参数
- 支持记录食材数量（`quantity`，文字描述如"2个"、"半袋"）和过期日期（`expire_date`）

```java
// SecurityUtils 工具类：从安全上下文获取当前登录用户ID
// 避免了在每个接口参数中手动传递 userId 的冗余
Long userId = SecurityUtils.getCurrentUserId();
```

---

### 4.5 菜谱详情：分步查询 + 内存组装

**实现位置**：`RecipeService.getRecipeDetail()`

**设计说明**：
```java
// 不使用 LEFT JOIN 一次性查所有数据的原因：
// 如果 JOIN recipe_steps 和 recipe_ingredients，会产生笛卡尔积
// 例如菜谱有5个步骤、8种食材，JOIN后会出现40行重复的主表数据
// 选择方案：3次独立查询 + Java内存组装
public RecipeDetailDto getRecipeDetail(Long recipeId) {
    Recipe recipe = recipeMapper.selectByPrimaryKey(recipeId);         // 查主表
    List<RecipeStep> steps = recipeStepMapper.selectByRecipeId(recipeId);  // 查步骤
    List<RecipeIngredient> ingredients = recipeIngredientMapper.selectByRecipeId(recipeId); // 查食材
    // 在Java层组装成 RecipeDetailDto
}
```

---

### 4.6 分类列表：JVM内存缓存

**实现位置**：`RecipeService.getAllCategories()`

**设计说明**：
```java
// 分类数据几乎不变，但每次打开分类筛选页都会请求
// 未引入 Redis（增加依赖复杂度），直接用 JVM 内存变量 + 时间戳实现简单缓存
// 缓存有效期：12小时（CACHE_EXPIRATION = 12 * 60 * 60 * 1000）
// 缺点：服务重启后缓存失效，多实例部署时各实例缓存不同步（当前为单实例部署，可接受）
```

---

### 4.7 统一异常处理

**实现位置**：`GlobalExceptionHandler.java` + `BusinessException.java` + `Result.java`

```java
// @RestControllerAdvice 全局捕获两类异常：
// 1. BusinessException（业务异常）：返回自定义错误码+错误信息，如删帖权限不足
// 2. Exception（系统异常）：打印堆栈，返回 500+"系统繁忙，请稍后重试"（不暴露内部错误）
// 统一响应格式：Result<T>，包含 code, message, data 三个字段
```

---

### 4.8 分页实现（PageHelper）

```java
// PageHelper 原理：通过 MyBatis 拦截器，在 startPage() 之后的第一条 SQL
// 自动拼接 LIMIT offset, size，无需在每个 Mapper 方法中手写分页参数
PageHelper.startPage(page, size);
List<Recipe> recipes = recipeMapper.selectAll(); // 这条SQL会被自动加上LIMIT
PageInfo<Recipe> pageInfo = new PageInfo<>(recipes); // 包含 total, pages 等分页元数据

// PageInfo<Entity> → PageInfo<DTO> 的转换：
// 用 BeanUtils.copyProperties 复制分页元数据，再单独 setList(dtoList)
```

---

## 五、社区模块

### 5.1 功能清单

- 发帖：支持文字内容 + 多张图片（图片URL通过MinIO上传后传入）
- 帖子列表：分页展示，PostDto 包含作者简要信息（UserSimpleDto：id, username, avatarUrl）
- 删帖：校验是否为帖子作者，非本人抛出 BusinessException
- 我的帖子：按当前登录用户过滤
- 搜索帖子：按关键词搜索（标题/用户名）
- 评论：对帖子或菜谱评论（CommentType 枚举区分类型）
- 点赞：帖子点赞/取消

---

## 六、文件存储（MinIO）

**实现位置**：`FileStorageService.java` + `MinioConfig.java` + `FileController.java`

- 使用 MinIO 对象存储保存用户上传的头像、帖子图片
- 上传接口：`POST /api/files/upload`，返回文件访问URL
- 配置通过 `application.yml` 注入（endpoint、accessKey、secretKey、bucketName）

---

## 七、设计决策汇总（论文关键素材）

| 决策点 | 选择 | 放弃 | 原因 |
|--------|------|------|------|
| ORM框架 | MyBatis (XML) | JPA/Hibernate | 推荐算法SQL复杂，需要精确控制；避免N+1问题更直观 |
| 认证方案 | JWT无状态 | Session | 移动端无法维持服务端Session；水平扩展友好 |
| 多表组装 | 分步查询+Java内存组装 | 多表JOIN | 避免笛卡尔积，代码可读性更高 |
| 分类缓存 | JVM内存变量 | Redis | 分类数据量小，避免引入额外中间件依赖 |
| AI缓存 | 数据库持久化 | 每次实时调用 | 节省API配额，提升响应速度 |
| AI接入 | Gemini 2.5 Flash | 国内大模型 | 免费额度充足；JSON结构化输出稳定；无需备案 |
| HTTP客户端 | OkHttp | RestTemplate | 超时参数可细粒度控制；连接池管理成熟 |
| 文件存储 | MinIO | 本地磁盘/云OSS | 本地部署成本低；兼容S3协议；开源可自部署 |

---

## 八、已知问题与后续优化点（论文展望素材）

1. **推荐算法局限**：当前仅按食材匹配数量排序，未考虑"缺料最少"维度（用户仅缺1种食材的菜应比缺5种的菜排前）
2. **分类缓存一致性**：多实例部署时内存缓存不同步，后续可引入Redis
3. **冰箱删除bug**：`deleteFromPantry` 中 `deleteByPrimaryKey(ingredientId)` 参数应为 `userPantry.getId()`，当前实现有逻辑问题
4. **评论功能**：删评论功能已暂时移除（代码注释有说明），后续需重新设计权限逻辑
5. **搜索帖子接口**：`searchPosts` 当前调用的是 `getPostList`，未传入keyword参数，是未完成的功能
6. **安全性**：JWT密钥在配置文件中有默认值，生产环境需通过环境变量注入

---

## 九、待前端对接的章节映射

> 与前端素材文档合并时，按以下对应关系补充前端实现细节：

| 后端模块 | 对应前端页面/功能 |
|---------|----------------|
| SmartKitchenController | 冰箱页面、食材推荐结果页 |
| RecipeController (random) | 首页随机推荐卡片 |
| RecipeController (categories) | 分类筛选页 |
| GeminiService / RecipeAnalysisService | 菜谱详情页 AI 营养分析卡片 |
| AuthController / JwtService | 登录注册页、Token本地存储 |
| PantryController | 食材管理UI（增删改查） |
| PostController / CommentController | 社区广场页、帖子详情页 |
| FileController (MinIO) | 头像上传、发帖图片上传 |
| FavoriteController | 收藏夹页面 |
| UserController | 个人资料页 |

---

## 十、论文各章节使用指引

### 第2章 相关技术综述
**素材来源**：第一节"技术栈总览"表格 + 第七节"设计决策汇总"
**重点**：解释每个技术的核心原理，并说明选择它而非替代品的理由（用决策表的"原因"列）

### 第3章 需求分析
**素材来源**：第二节"接口清单" + 第五节"社区模块"
**重点**：将接口转化为"用例描述"，区分功能性需求（各模块功能）与非功能性需求（JWT安全、分页性能、AI响应时间）

### 第4章 系统设计
**素材来源**：第二节"分层架构" + 第三节"数据库设计" + 第四节各模块说明
**重点**：画出数据库ER图（实体及关系）；画出逆向推荐算法流程图；画出JWT认证流程图

### 第5章 系统实现
**素材来源**：第四节全部内容（含代码片段）
**重点**：每个核心功能写"实现思路 + 关键代码 + 遇到的问题"三段式结构

### 第6章 系统测试
**素材来源**：第二节"接口清单"（用于设计测试用例）
**重点**：针对"据材找菜"接口和"AI分析"接口重点测试，加入响应时间数据

### 第7章 总结与展望
**素材来源**：第八节"已知问题与后续优化点"
**重点**：将已知问题转化为"未来工作方向"的正面表述
