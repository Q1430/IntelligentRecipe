package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.dto.AddCommentRequest
import com.prictice.intelligentrecipe.data.remote.dto.AuthResponse
import com.prictice.intelligentrecipe.data.remote.dto.CommentDto
import com.prictice.intelligentrecipe.data.remote.dto.CreatePostRequest
import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import com.prictice.intelligentrecipe.data.remote.dto.LoginRequest
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PantryDto
import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeAiAnalysisDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.data.remote.dto.RegisterRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdateProfileRequest
import com.prictice.intelligentrecipe.data.remote.dto.UserProfileDto
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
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

    companion object{
        private const val API_VERSION = "api.json/vi/1/"
    }
    @GET("api/recipes")
    suspend fun getRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): PageResponse<RecipeDto>

    @GET("api/recipes/{id}")
    suspend fun getRecipeDetail(
        @Path("id") id: Long
    ): RecipeDto


    /**
     * 登陆注册
     */
        @POST("api/auth/register")
        suspend fun register(@Body request:RegisterRequest):AuthResponse

        @POST("api/auth/login")
        suspend fun login(@Body request: LoginRequest): AuthResponse

    /**
     * 冰箱
     */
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

        // 核心算法接口：根据我的冰箱食材，推荐菜谱
        @GET("api/recipes/smart-match")
        suspend fun getSmartRecommendations(): List<RecipeDto>

    /**
     * 评论
     */
    //获取所有评论
        @GET("api/posts/{postId}/comments")
        suspend fun getComments(
        @Path("type") type: String,
        @Path("id") id: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
        ):PageResponse<CommentDto>
    //发表评论
        @POST("api/posts/{postId}/comments")
        suspend fun createComment(
            @Path("type") type: String,
            @Path("id") id:Long,
            @Body request:AddCommentRequest
        )
     //删除评论TODO("暂时先不实现")


    /**
     * 收藏
     */
        @GET("api/favorites")
        suspend fun getFavorites(): List<RecipeDto>

        @DELETE("api/favorites/{recipeId}")
        suspend fun toggleFavorite(@Path("recipeId") recipeId: Long)

        @GET("api/favorites/{recipeId}/check")
        suspend fun checkIsFavorite(@Path("recipeId") recipeId: Long): Boolean

    /**
     * AI
     */
        //ai分析
        @POST("api/ai/analyze")
        suspend fun aiAnalyze(@Query("recipeId") recipeId: Long):RecipeAiAnalysisDto

    /**
     * 发帖
     */
        //发帖
            @POST("api/posts")
            suspend fun createPost(@Body postRequest: CreatePostRequest):Result<Unit>

        //获取帖子
            @GET("api/posts")
            suspend fun getPosts(
                @Query("page") page: Int,
                @Query("size") size: Int
            ):PageResponse<PostDto>
        //删帖
            @DELETE("api/post/{id}")
            suspend fun deletePost(@Path("id") id: Long):Result<Unit>

        //帖子点赞
            @POST("api/likes/post/toggle")
            suspend fun toggleLike(@Path("postId") postId:Long):Result<Unit>
        //查看是否已点赞
            @GET("api/likes/post")
            suspend fun checkIsLiked(@Path("postId") postId: Long):Boolean

        //搜索帖子
            @GET("api/posts/searchpost")
            suspend fun searchPost(@Path("keyword") keyword: String):PageResponse<PostDto>
        //查看我的所有帖子
            @GET("api/posts/myposts")
            suspend fun myPosts():PageResponse<PostDto>

    /**
     * 图片上传
     * POST /api/files/upload
     */

        // --- 文件上传 (FileController) ---
            @Multipart
            @POST("api/files/upload")
            suspend fun uploadImage(@Part file: MultipartBody.Part): ResponseBody // 假设返回了带url的对象

    /**
     * 食材字典
      */
          // --- 食材字典 (IngredientController) ---
            @GET("api/ingredients")
            suspend fun searchIngredients(@Query("keyword") keyword: String?): List<IngredientDto>

    /**
     * 根据我的冰箱推荐
     * @return ResponseEntity<List<RecipeDto>>
     */
    // --- 智能厨房 (SmartKitchenController) ---
        @GET("api/smart-kitchen/recommend-by-pantry")
        suspend fun recommendByPantry():List<RecipeDto>

    //根据选中的食材推荐
        @POST("api/smart-kitchen/recommend-by-ids")
        suspend fun recommendByIngredients(
            @Body ingredients:List<Long>
        ):List<RecipeDto>

    /**
     * 用户信息
     * 目前只实现简单的用户信息
      */
    //获取当前登录的用户信息
    @GET("api/users/me")
    suspend fun getMyProfile():UserProfileDto

    //修改个人资料
    @PUT("api/users/profile")
    suspend fun updateProfile(
        @Body updateProfileRequest: UpdateProfileRequest
    ):Result<Unit>
}