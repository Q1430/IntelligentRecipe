package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.CreatePostRequest
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePostRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PostApi {
    @POST("api/posts")
    suspend fun createPost(@Body request: CreatePostRequest): ApiResponse<Unit?>

    @GET("api/posts")
    suspend fun getPosts(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10,
        @Query("sortBy") sortBy: String = "most_viewed"
    ): ApiResponse<PageResponse<PostDto>>

    @GET("api/posts/following")
    suspend fun getFollowingPosts(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<PostDto>>

    @PUT("api/posts/{id}")
    suspend fun updatePost(
        @Path("id") id: Long,
        @Body request: UpdatePostRequest
    ): ApiResponse<Unit?>

    @DELETE("api/posts/{id}")
    suspend fun deletePost(@Path("id") id: Long): ApiResponse<Unit?>

    @GET("api/posts/{id}")
    suspend fun getPostById(@Path("id") id: Long): ApiResponse<PostDto>

    @GET("api/posts/search")
    suspend fun searchPost(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<PostDto>>

    @GET("api/posts/me")
    suspend fun myPosts(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<PostDto>>
}
