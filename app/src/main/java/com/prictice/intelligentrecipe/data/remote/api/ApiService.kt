package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.dto.AddCommentRequest
import com.prictice.intelligentrecipe.data.remote.dto.AuthResponse
import com.prictice.intelligentrecipe.data.remote.dto.CommentDto
import com.prictice.intelligentrecipe.data.remote.dto.CreatePostRequest
import com.prictice.intelligentrecipe.data.remote.dto.FavoriteResponse
import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import com.prictice.intelligentrecipe.data.remote.dto.LikeResponse
import com.prictice.intelligentrecipe.data.remote.dto.LoginRequest
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PantryDto
import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeAiAnalysisDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.data.remote.dto.RegisterRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePasswordRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePostRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdateProfileRequest
import com.prictice.intelligentrecipe.data.remote.dto.UserProfileDto
import okhttp3.MultipartBody
import okhttp3.Response
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ─────────────────────────────────────────────
    // 登录 / 注册
    // ─────────────────────────────────────────────

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    // ─────────────────────────────────────────────
    // 菜谱 (RecipeController)
    // ─────────────────────────────────────────────

    // 获取菜谱分页列表
    @GET("api/recipes")
    suspend fun getRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<RecipeDto>

    // 获取菜谱详情
    @GET("api/recipes/{id}")
    suspend fun getRecipeDetail(@Path("id") id: Long): RecipeDto

    // 获取所有分类标签
    @GET("api/recipes/allcategories")
    suspend fun getAllCategories(): List<String>

    // 按分类筛选菜谱（Retrofit 会将 List 展开为 ?categoryId=a&categoryId=b）
    @GET("api/recipes/categories")
    suspend fun getRecipesByCategories(
        @Query("categories") categoryIds: List<String>,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<RecipeDto>

    // 关键词搜索菜谱
    @GET("api/recipes/search/{keyword}")
    suspend fun searchRecipes(
        @Path("keyword") keyword: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<RecipeDto>

    // 获取热门菜谱
    @GET("api/recipes/popular")
    suspend fun getPopularRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<RecipeDto>

    // 获取随机菜谱
    @GET("api/recipes/random")
    suspend fun getRandomRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<RecipeDto>

    // ─────────────────────────────────────────────
    // 冰箱食材 (PantryController)
    // ─────────────────────────────────────────────

    // 向冰箱添加食材
    @POST("api/pantry")
    suspend fun insertPantry(
        @Query("ingredientId") ingredientId: Long,
        @Query("quantity") quantity: String,
        @Query("expiration") expiration: String?
    )

    // 获取我的冰箱食材列表
    @GET("api/pantry")
    suspend fun getMyPantry(): List<PantryDto>

    // 从冰箱移除食材
    @DELETE("api/pantry/{id}")
    suspend fun removeFromPantry(@Path("id") ingredientId: Long)

    // ─────────────────────────────────────────────
    // 食材字典 (IngredientController)
    // ─────────────────────────────────────────────

    // 按关键词搜索食材
    @GET("api/ingredients/search")
    suspend fun searchIngredients(@Query("ingredientName") keyword: String?): List<IngredientDto>

    // 获取全部食材（无筛选）
    @GET("api/ingredients/allingredients")
    suspend fun getAllIngredients(): List<IngredientDto>

    // ─────────────────────────────────────────────
    // 智能厨房 (SmartKitchenController)
    // ─────────────────────────────────────────────

    // 核心算法：根据冰箱食材推荐菜谱
    @GET("api/smart-kitchen/recommend-by-pantry")
    suspend fun recommendByPantry(): List<RecipeDto>

    // 根据手动选择的食材 ID 列表推荐菜谱
    @POST("api/smart-kitchen/recommend-by-ids")
    suspend fun recommendByIngredients(@Body ingredients: List<Long>): List<RecipeDto>

    // ─────────────────────────────────────────────
    // 评论 (CommentController)
    // ─────────────────────────────────────────────

    // 获取评论列表（type: "POST" 或 "RECIPE"，id: 对应实体的主键）
    @GET("api/comments")
    suspend fun getComments(
        @Query("type") type: String,
        @Query("id") id: Long,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): PageResponse<CommentDto>

    // 发表评论
    @POST("api/comments")
    suspend fun createComment(@Body request: AddCommentRequest)

    // 删除评论
    @DELETE("api/comments/{id}")
    suspend fun deleteComment(@Path("id") id: Long)

    // ─────────────────────────────────────────────
    // 收藏 (FavoriteController)
    // ─────────────────────────────────────────────

    // 获取我的收藏列表
    @GET("api/favorites")
    suspend fun getFavorites(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<RecipeDto>

    // 切换收藏状态（已收藏则取消，未收藏则添加）
    @POST("api/favorites/toggle")
    suspend fun toggleFavorite(@Query("recipeId") recipeId: Long): FavoriteResponse

    // 查询某菜谱是否已收藏
    @GET("api/favorites/check")
    suspend fun checkIsFavorite(@Query("recipeId") recipeId: Long): FavoriteResponse

    // ─────────────────────────────────────────────
    // AI 分析 (AiController)
    // ─────────────────────────────────────────────

    // 对指定菜谱发起 AI 营养分析
    @POST("api/ai/analyze")
    suspend fun aiAnalyze(@Query("recipeId") recipeId: Long): RecipeAiAnalysisDto

    // ─────────────────────────────────────────────
    // 社区帖子 (PostController)
    // ─────────────────────────────────────────────

    // 发帖
    @POST("api/posts/createpost")
    suspend fun createPost(@Body postRequest: CreatePostRequest): Result<Unit>

    // 获取帖子分页列表（支持排序）
    @GET("api/posts")
    suspend fun getPosts(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String = "most_viewed"
    ): PageResponse<PostDto>

    // 更新帖子
    @PUT("api/posts/{id}")
    suspend fun updatePost(
        @Path("id") id: Long,
        @Body request: UpdatePostRequest
    ): Result<Unit>

    // 删除帖子
    @DELETE("api/posts/post/{id}")
    suspend fun deletePost(@Path("id") id: Long): Result<Unit>
    //点击帖子卡片后无法获取完整帖子数据
    @GET("api/posts/{id}")
    suspend fun getPostById(@Path("id") id: Long): PostDto

    // 搜索帖子
    @GET("api/posts/searchpost")
    suspend fun searchPost(
        @Query("keyword") keyword: String,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): PageResponse<PostDto>

    // 查看我发布的所有帖子
    @GET("api/posts/myposts")
    suspend fun myPosts(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<PostDto>

    // 切换帖子点赞状态
    @POST("api/likes/post/toggle")
    suspend fun toggleLike(@Query("postId") postId: Long): LikeResponse

    // 查询某帖子是否已点赞
    @GET("api/likes/post/{postId}")
    suspend fun checkIsLiked(@Path("postId") postId: Long): LikeResponse

    // ─────────────────────────────────────────────
    // 文件上传 (FileController)
    // ─────────────────────────────────────────────

    @Multipart
    @POST("api/files/upload")
    suspend fun uploadImage(@Part file: MultipartBody.Part):retrofit2.Response<ResponseBody>

    // ─────────────────────────────────────────────
    // 用户信息 (UserController)
    // ─────────────────────────────────────────────

    // 获取当前登录用户信息
    @GET("api/users/me")
    suspend fun getMyProfile(): UserProfileDto

    // 获取指定用户信息（访问他人主页时使用）
    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Long): UserProfileDto

    // 修改个人资料（昵称、头像、简介）
    @PUT("api/users/profile")
    suspend fun updateProfile(@Body updateProfileRequest: UpdateProfileRequest): Result<Unit>

    // 修改密码（需要旧密码验证）
    @PUT("api/users/password")
    suspend fun updatePassword(@Body request: UpdatePasswordRequest): Result<Unit>
}