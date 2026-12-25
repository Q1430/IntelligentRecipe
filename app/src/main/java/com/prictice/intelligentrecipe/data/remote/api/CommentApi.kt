package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AddCommentRequest
import com.prictice.intelligentrecipe.data.remote.dto.CommentDto
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CommentApi {
    @GET("api/comments")
    suspend fun getComments(
        @Query("type") type: String,
        @Query("id") id: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<CommentDto>>

    @POST("api/comments")
    suspend fun createComment(@Body request: AddCommentRequest): ApiResponse<Unit?>

    @DELETE("api/comments/{id}")
    suspend fun deleteComment(@Path("id") id: Long): ApiResponse<Unit?>
}
