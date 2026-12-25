package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.FavoriteResponse
import com.prictice.intelligentrecipe.data.remote.dto.FollowToggleResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.LikeResponse
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.data.remote.dto.UserSimpleDto
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface InteractionApi {
    // 收藏模块 (/api/favorites)
    @GET("api/favorites")
    suspend fun getFavorites(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @POST("api/favorites/{recipeId}/toggle")
    suspend fun toggleFavorite(@Path("recipeId") recipeId: Long): ApiResponse<FavoriteResponse>

    @GET("api/favorites/{recipeId}/check")
    suspend fun checkIsFavorite(@Path("recipeId") recipeId: Long): ApiResponse<FavoriteResponse>

    // 点赞模块 (/api/likes)
    @POST("api/likes/posts/{postId}/toggle")
    suspend fun togglePostLike(@Path("postId") postId: Long): ApiResponse<LikeResponse>

    @GET("api/likes/posts/{postId}")
    suspend fun checkPostIsLiked(@Path("postId") postId: Long): ApiResponse<LikeResponse>

    @POST("api/likes/recipes/{recipeId}/toggle")
    suspend fun toggleRecipeLike(@Path("recipeId") recipeId: Long): ApiResponse<LikeResponse>

    @GET("api/likes/recipes/{recipeId}")
    suspend fun checkRecipeIsLiked(@Path("recipeId") recipeId: Long): ApiResponse<LikeResponse>

    @POST("api/likes/comments/{commentId}/toggle")
    suspend fun toggleCommentLike(@Path("commentId") commentId: Long): ApiResponse<LikeResponse>

    @GET("api/likes/comments/{commentId}")
    suspend fun checkCommentIsLiked(@Path("commentId") commentId: Long): ApiResponse<LikeResponse>

    // 关注关系模块 (/api/follows)
    @POST("api/follows/{userId}/toggle")
    suspend fun toggleFollow(@Path("userId") userId: Long): ApiResponse<FollowToggleResponseDto>

    @GET("api/follows/{userId}/followers")
    suspend fun getFollowers(
        @Path("userId") userId: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<UserSimpleDto>>

    @GET("api/follows/{userId}/following")
    suspend fun getFollowing(
        @Path("userId") userId: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<UserSimpleDto>>
}
