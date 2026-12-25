package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePasswordRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdateProfileRequest
import com.prictice.intelligentrecipe.data.remote.dto.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApi {
    @GET("api/users/me")
    suspend fun getMyProfile(): ApiResponse<UserProfileDto>

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Long): ApiResponse<UserProfileDto>

    @GET("api/users/{id}/posts")
    suspend fun getUserPosts(
        @Path("id") id: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<PostDto>>

    @GET("api/users/{id}/recipes")
    suspend fun getUserRecipes(
        @Path("id") id: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @PUT("api/users/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): ApiResponse<Unit?>

    @PUT("api/users/password")
    suspend fun updatePassword(@Body request: UpdatePasswordRequest): ApiResponse<Unit?>
}
