package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.NotificationDto
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.ReadAllResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.UnreadCountResponseDto
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApi {
    @GET("api/notifications")
    suspend fun getNotifications(
        @Query("onlyUnread") onlyUnread: Boolean = false,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<NotificationDto>>

    @GET("api/notifications/unread-count")
    suspend fun getUnreadCount(): ApiResponse<UnreadCountResponseDto>

    @PUT("api/notifications/{id}/read")
    suspend fun markRead(@Path("id") id: Long): ApiResponse<Unit?>

    @PUT("api/notifications/read-all")
    suspend fun markAllRead(): ApiResponse<ReadAllResponseDto>
}
