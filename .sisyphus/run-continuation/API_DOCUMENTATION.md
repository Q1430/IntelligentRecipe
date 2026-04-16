 Recipe Backend 接口文档
yphus
**Base URL:** `http://localhost:8080`

**认证方式:** Bearer Token（JWT）

需要认证的接口请在请求头中携带：
```
Authorization: Bearer <token>
```

---

## 目录

1. [认证模块](#1-认证模块)
2. [用户模块](#2-用户模块)
3. [菜谱模块](#3-菜谱模块)
4. [帖子模块](#4-帖子模块)
5. [评论模块](#5-评论模块)
6. [点赞模块](#6-点赞模块)
7. [收藏模块](#7-收藏模块)
8. [食材模块](#8-食材模块)
9. [食材库（冰箱）模块](#9-食材库冰箱模块)
10. [智能厨房模块](#10-智能厨房模块)
11. [AI 分析模块](#11-ai-分析模块)
12. [文件上传模块](#12-文件上传模块)
13. [通用数据结构](#13-通用数据结构)

---

## 1. 认证模块

**Base Path:** `/api/auth`

### 1.1 用户注册

- **Method:** `POST`
- **URL:** `/api/auth/register`
- **认证:** 不需要

**Request Body:**
```json
{
  "username": "string",
  "password": "string",
  "email": "string"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 是 | 用户名 |
| password | string | 是 | 密码 |
| email | string | 是 | 邮箱 |

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| token | string | JWT Token，后续请求需携带 |

---

### 1.2 用户登录

- **Method:** `POST`
- **URL:** `/api/auth/login`
- **认证:** 不需要

**Request Body:**
```json
{
  "username": "string",
  "password": "string"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 是 | 用户名 |
| password | string | 是 | 密码 |

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

---

## 2. 用户模块

**Base Path:** `/api/users`

### 2.1 获取当前登录用户信息

- **Method:** `GET`
- **URL:** `/api/users/me`
- **认证:** 需要

**Response:**
```json
{
  "id": 1,
  "username": "john_doe",
  "nickname": "John",
  "avatarUrl": "http://example.com/avatar.jpg",
  "bio": "热爱烹饪"
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 用户ID |
| username | string | 用户名 |
| nickname | string | 昵称 |
| avatarUrl | string | 头像URL |
| bio | string | 个人简介 |

---

### 2.2 根据ID获取用户信息

- **Method:** `GET`
- **URL:** `/api/users/{id}`
- **认证:** 需要

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 用户ID |

**Response:** 同 2.1

---

### 2.3 更新用户资料

- **Method:** `PUT`
- **URL:** `/api/users/profile`
- **认证:** 需要

**Request Body:**
```json
{
  "nickname": "新昵称",
  "avatarUrl": "http://example.com/new_avatar.jpg",
  "bio": "新的个人简介"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| nickname | string | 否 | 昵称 |
| avatarUrl | string | 否 | 头像URL |
| bio | string | 否 | 个人简介 |

**Response:**
```json
"更新成功"
```

---

### 2.4 修改密码

- **Method:** `PUT`
- **URL:** `/api/users/password`
- **认证:** 需要

**Request Body:**
```json
{
  "oldPassword": "旧密码",
  "newPassword": "新密码"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| oldPassword | string | 是 | 原密码 |
| newPassword | string | 是 | 新密码 |

**Response:**
```json
"密码修改成功"
```

---

## 3. 菜谱模块

**Base Path:** `/api/recipes`

### 3.1 获取菜谱列表（分页）

- **Method:** `GET`
- **URL:** `/api/recipes`
- **认证:** 不需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:**
```json
{
  "total": 100,
  "list": [
    {
      "id": 1,
      "title": "番茄炒蛋",
      "description": "经典家常菜",
      "coverImageUrl": "http://example.com/recipe.jpg",
      "difficulty": "简单",
      "cookingTime": 15,
      "category": "家常菜",
      "viewCount": 1200,
      "likeCount": 88
    }
  ],
  "pageNum": 1,
  "pageSize": 10,
  "pages": 10
}
```

**RecipeDto 字段说明：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 菜谱ID |
| title | string | 菜谱名称 |
| description | string | 菜谱描述 |
| coverImageUrl | string | 封面图片URL |
| difficulty | string | 难度（如：简单、中等、困难）|
| cookingTime | int | 烹饪时间（分钟）|
| category | string | 分类 |
| viewCount | int | 浏览量 |
| likeCount | int | 点赞数 |

---

### 3.2 获取菜谱详情

- **Method:** `GET`
- **URL:** `/api/recipes/{id}`
- **认证:** 不需要

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 菜谱ID |

**Response:**
```json
{
  "id": 1,
  "title": "番茄炒蛋",
  "description": "经典家常菜",
  "coverImageUrl": "http://example.com/recipe.jpg",
  "difficulty": "简单",
  "cookingTime": 15,
  "category": "家常菜",
  "viewCount": 1200,
  "likeCount": 88,
  "videoUrl": "http://example.com/video.mp4",
  "instructions": "整体步骤说明",
  "area": "中国",
  "steps": [
    {
      "stepOrder": "1",
      "content": "将番茄切块",
      "imageUrl": "http://example.com/step1.jpg"
    }
  ],
  "ingredients": [
    {
      "name": "番茄",
      "amount": "2个",
      "note": "中等大小"
    }
  ]
}
```

**RecipeDetailDto 在 RecipeDto 基础上新增字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| videoUrl | string | 视频URL |
| instructions | string | 整体说明 |
| area | string | 菜系地区 |
| steps | array | 步骤列表（见下） |
| ingredients | array | 食材列表（见下） |

**RecipeStepDto：**

| 字段 | 类型 | 说明 |
|------|------|------|
| stepOrder | string | 步骤序号 |
| content | string | 步骤内容 |
| imageUrl | string | 步骤图片URL |

**RecipeIngredientDto：**

| 字段 | 类型 | 说明 |
|------|------|------|
| name | string | 食材名称 |
| amount | string | 用量 |
| note | string | 备注 |

---

### 3.3 获取所有分类

- **Method:** `GET`
- **URL:** `/api/recipes/allcategories`
- **认证:** 不需要

**Response:**
```json
["家常菜", "西餐", "甜点", "汤类", "快手菜"]
```

---

### 3.4 按分类筛选菜谱

- **Method:** `GET`
- **URL:** `/api/recipes/categories`
- **认证:** 不需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| categories | string | 是 | - | 分类名称，多个用逗号分隔 |
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 3.1（分页菜谱列表）

---

### 3.5 随机获取菜谱

- **Method:** `GET`
- **URL:** `/api/recipes/random`
- **认证:** 不需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 3.1（分页菜谱列表）

---

### 3.6 关键词搜索菜谱

- **Method:** `GET`
- **URL:** `/api/recipes/search/{keyword}`
- **认证:** 不需要

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| keyword | string | 搜索关键词 |

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 3.1（分页菜谱列表）

---

### 3.7 按食材搜索菜谱

- **Method:** `GET`
- **URL:** `/api/recipes/byingredients`
- **认证:** 不需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| ingredientIds | string | 是 | - | 食材ID列表，多个用逗号分隔 |
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 3.1（分页菜谱列表）

---

### 3.8 获取热门菜谱

- **Method:** `GET`
- **URL:** `/api/recipes/popular`
- **认证:** 不需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 3.1（分页菜谱列表）

---

## 4. 帖子模块

**Base Path:** `/api/posts`

### 4.1 发布帖子

- **Method:** `POST`
- **URL:** `/api/posts/createPost`
- **认证:** 需要

**Request Body:**
```json
{
  "title": "我做的番茄炒蛋",
  "content": "今天尝试了一下这道菜，效果不错！",
  "relatedRecipeId": 1,
  "imageUrls": [
    "http://example.com/img1.jpg",
    "http://example.com/img2.jpg"
  ]
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 是 | 帖子标题 |
| content | string | 是 | 帖子内容 |
| relatedRecipeId | long | 否 | 关联的菜谱ID |
| imageUrls | array | 否 | 图片URL列表 |

**Response:**
```json
{
  "message": "发帖成功"
}
```

---

### 4.2 获取帖子广场列表

- **Method:** `GET`
- **URL:** `/api/posts`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:**
```json
{
  "total": 50,
  "list": [
    {
      "id": 1,
      "title": "我做的番茄炒蛋",
      "content": "今天尝试了一下这道菜，效果不错！",
      "likeCount": 10,
      "viewCount": 100,
      "createdAt": "2026-03-25T10:00:00.000+00:00",
      "relatedRecipeId": 1,
      "author": {
        "id": 2,
        "username": "john_doe",
        "nickname": "John",
        "avatarUrl": "http://example.com/avatar.jpg"
      },
      "imageUrls": ["http://example.com/img1.jpg"],
      "isLiked": false
    }
  ],
  "pageNum": 1,
  "pageSize": 10,
  "pages": 5
}
```

**PostDto 字段说明：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 帖子ID |
| title | string | 帖子标题 |
| content | string | 帖子内容 |
| likeCount | int | 点赞数 |
| viewCount | int | 浏览量 |
| createdAt | datetime | 创建时间 |
| relatedRecipeId | long | 关联菜谱ID（可能为null）|
| author | UserSimpleDto | 作者信息 |
| imageUrls | array | 图片URL列表 |
| isLiked | boolean | 当前用户是否点赞 |

---

### 4.3 获取帖子详情

- **Method:** `GET`
- **URL:** `/api/posts/{id}`
- **认证:** 需要

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 帖子ID |

**Response:** 同 PostDto（见 4.2）

---

### 4.4 搜索帖子

- **Method:** `GET`
- **URL:** `/api/posts/searchpost`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| keyword | string | 是 | - | 搜索关键词（匹配标题、内容、用户名）|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 4.2（分页帖子列表）

---

### 4.5 获取我的帖子

- **Method:** `GET`
- **URL:** `/api/posts/myposts`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 4.2（分页帖子列表）

---

### 4.6 更新帖子

- **Method:** `PUT`
- **URL:** `/api/posts/{id}`
- **认证:** 需要（仅本人可操作）

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 帖子ID |

**Request Body:**
```json
{
  "title": "更新后的标题",
  "content": "更新后的内容"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 否 | 新标题 |
| content | string | 否 | 新内容 |

**Response:**
```json
{
  "message": "更新成功"
}
```

---

### 4.7 删除帖子

- **Method:** `DELETE`
- **URL:** `/api/posts/post/{id}`
- **认证:** 需要（仅本人可操作）

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 帖子ID |

**Response:**
```json
{
  "message": "删除成功"
}
```

---

## 5. 评论模块

**Base Path:** `/api/comments`

### 5.1 发表评论

- **Method:** `POST`
- **URL:** `/api/comments`
- **认证:** 需要

**Request Body:**
```json
{
  "content": "这道菜太好吃了！",
  "postId": 1,
  "recipeId": null
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| content | string | 是 | 评论内容 |
| postId | long | 否 | 评论目标帖子ID（与 recipeId 二选一）|
| recipeId | long | 否 | 评论目标菜谱ID（与 postId 二选一）|

**Response:**
```json
{
  "message": "评论成功"
}
```

---

### 5.2 获取评论列表

- **Method:** `GET`
- **URL:** `/api/comments`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| type | string | 是 | - | 评论类型：`post` 或 `recipe` |
| id | long | 是 | - | 帖子或菜谱的ID |
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 20 | 每页数量 |

**Response:**
```json
{
  "total": 20,
  "list": [
    {
      "id": 1,
      "content": "这道菜太好吃了！",
      "createdAt": "2026-03-25T10:00:00.000+00:00",
      "author": {
        "id": 2,
        "username": "john_doe",
        "nickname": "John",
        "avatarUrl": "http://example.com/avatar.jpg"
      }
    }
  ],
  "pageNum": 1,
  "pageSize": 10,
  "pages": 2
}
```

**CommentDto 字段说明：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 评论ID |
| content | string | 评论内容 |
| createdAt | datetime | 创建时间 |
| author | UserSimpleDto | 评论作者信息 |

---

### 5.3 删除评论

- **Method:** `DELETE`
- **URL:** `/api/comments/{id}`
- **认证:** 需要（仅本人可操作）

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 评论ID |

**Response:**
```json
{
  "message": "删除成功"
}
```

---

## 6. 点赞模块

**Base Path:** `/api/likes`

### 6.1 切换帖子点赞状态

- **Method:** `POST`
- **URL:** `/api/likes/post/toggle`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| postId | long | 是 | 帖子ID |

示例：`POST /api/likes/post/toggle?postId=1`

**Response:**
```json
{
  "isLiked": true
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| isLiked | boolean | 操作后的点赞状态：true=已点赞，false=已取消 |

---

### 6.2 检查帖子点赞状态

- **Method:** `GET`
- **URL:** `/api/likes/post/{postId}`
- **认证:** 需要

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| postId | long | 帖子ID |

**Response:**
```json
{
  "isLiked": true
}
```

---

## 7. 收藏模块

**Base Path:** `/api/favorites`

### 7.1 切换菜谱收藏状态

- **Method:** `POST`
- **URL:** `/api/favorites/toggle`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| recipeId | long | 是 | 菜谱ID |

示例：`POST /api/favorites/toggle?recipeId=1`

**Response:**
```json
{
  "isFavorite": true
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| isFavorite | boolean | 操作后的收藏状态：true=已收藏，false=已取消 |

---

### 7.2 获取我的收藏菜谱

- **Method:** `GET`
- **URL:** `/api/favorites`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |

**Response:** 同 3.1（分页菜谱列表）

---

### 7.3 检查菜谱收藏状态

- **Method:** `GET`
- **URL:** `/api/favorites/check`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| recipeId | long | 是 | 菜谱ID |

**Response:**
```json
{
  "isFavorite": false
}
```

---

## 8. 食材模块

**Base Path:** `/api/ingredients`

### 8.1 搜索食材

- **Method:** `GET`
- **URL:** `/api/ingredients/search`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| ingredientName | string | 是 | 食材名称关键词 |

**Response:**
```json
[
  {
    "id": 1,
    "name": "番茄",
    "imageUrl": "http://example.com/tomato.jpg",
    "category": "蔬菜"
  }
]
```

**Ingredient 字段说明：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 食材ID |
| name | string | 食材名称 |
| imageUrl | string | 食材图片URL |
| category | string | 食材分类 |

---

### 8.2 获取所有食材

- **Method:** `GET`
- **URL:** `/api/ingredients/allingredients`
- **认证:** 需要

**Response:** 同 8.1（食材列表，无分页）

---

## 9. 食材库（冰箱）模块

**Base Path:** `/api/pantry`

### 9.1 获取我的食材库

- **Method:** `GET`
- **URL:** `/api/pantry`
- **认证:** 需要

**Response:**
```json
[
  {
    "id": 1,
    "quantity": "2个",
    "expireDate": "2026-04-01T00:00:00.000+00:00",
    "ingredientId": 5,
    "ingredientName": "番茄",
    "ingredientImage": "http://example.com/tomato.jpg",
    "ingredientCategory": "蔬菜"
  }
]
```

**PantryDto 字段说明：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 食材库记录ID |
| quantity | string | 数量描述 |
| expireDate | datetime | 过期时间 |
| ingredientId | long | 食材ID |
| ingredientName | string | 食材名称 |
| ingredientImage | string | 食材图片URL |
| ingredientCategory | string | 食材分类 |

---

### 9.2 添加食材到食材库

- **Method:** `POST`
- **URL:** `/api/pantry`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| ingredientId | long | 是 | 食材ID |
| quantity | string | 是 | 数量描述 |
| expiration | date | 否 | 过期日期（格式：yyyy-MM-dd）|

示例：`POST /api/pantry?ingredientId=5&quantity=2个&expiration=2026-04-01`

**Response:**
```json
{
  "success": true
}
```

---

### 9.3 从食材库删除食材

- **Method:** `DELETE`
- **URL:** `/api/pantry/{ingredientId}`
- **认证:** 需要

**Path Parameters:**

| 参数 | 类型 | 说明 |
|------|------|------|
| ingredientId | long | 食材ID |

**Response:**
```json
{
  "success": true
}
```

---

## 10. 智能厨房模块

**Base Path:** `/api/smart-kitchen`

### 10.1 根据食材库推荐菜谱

- **Method:** `GET`
- **URL:** `/api/smart-kitchen/recommend-by-pantry`
- **认证:** 需要

根据当前登录用户食材库中的食材，推荐可以制作的菜谱。

**Response:**
```json
[
  {
    "id": 1,
    "title": "番茄炒蛋",
    "description": "经典家常菜",
    "coverImageUrl": "http://example.com/recipe.jpg",
    "difficulty": "简单",
    "cookingTime": 15,
    "category": "家常菜",
    "viewCount": 1200,
    "likeCount": 88
  }
]
```

返回 RecipeDto 列表（字段说明见 3.1）

---

### 10.2 根据选定食材推荐菜谱

- **Method:** `POST`
- **URL:** `/api/smart-kitchen/recommend-by-ids`
- **认证:** 需要

**Request Body:**
```json
[1, 5, 12]
```

请求体为食材ID数组（`List<Long>`）

**Response:** 同 10.1（RecipeDto 列表）

---

## 11. AI 分析模块

**Base Path:** `/api/ai`

### 11.1 获取菜谱营养分析

- **Method:** `POST`
- **URL:** `/api/ai/analyze`
- **认证:** 需要

**Query Parameters:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| recipeId | long | 是 | 菜谱ID |

示例：`POST /api/ai/analyze?recipeId=1`

**Response:**
```json
{
  "id": 1,
  "recipeId": 1,
  "calories": 350,
  "protein": "15g",
  "fat": "10g",
  "carbs": "45g",
  "suitableFor": "减脂人群、健身人士",
  "healthTips": "番茄富含番茄红素，有抗氧化功效...",
  "createdAt": "2026-03-25T10:00:00.000+00:00"
}
```

**RecipeAiAnalysis 字段说明：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 分析记录ID |
| recipeId | long | 菜谱ID |
| calories | int | 热量（kcal）|
| protein | string | 蛋白质含量 |
| fat | string | 脂肪含量 |
| carbs | string | 碳水化合物含量 |
| suitableFor | string | 适合人群 |
| healthTips | string | 健康建议 |
| createdAt | datetime | 分析时间 |

---

## 12. 文件上传模块

**Base Path:** `/api/files`

### 12.1 上传图片

- **Method:** `POST`
- **URL:** `/api/files/upload`
- **认证:** 需要
- **Content-Type:** `multipart/form-data`

**Request Body:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | MultipartFile | 是 | 图片文件 |

**限制：**
- 支持格式：jpg、jpeg、png、webp
- 最大大小：10MB

**Response:**
```
"uploaded_filename_uuid.jpg"
```

返回服务器存储的文件名（字符串），可用于拼接图片访问URL。

---

## 13. 通用数据结构

### UserSimpleDto（用户简要信息）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 用户ID |
| username | string | 用户名 |
| nickname | string | 昵称 |
| avatarUrl | string | 头像URL |

---

### PageInfo（分页信息）

| 字段 | 类型 | 说明 |
|------|------|------|
| total | long | 总记录数 |
| list | array | 当前页数据列表 |
| pageNum | int | 当前页码 |
| pageSize | int | 每页数量 |
| pages | int | 总页数 |

---

### 错误响应

当请求失败时，服务端通常返回如下格式（具体格式视情况而定）：

```json
{
  "message": "错误信息描述"
}
```

或 HTTP 状态码：
- `400` - 请求参数错误
- `401` - 未认证（Token 无效或缺失）
- `403` - 无权限
- `404` - 资源不存在
- `500` - 服务器内部错误
