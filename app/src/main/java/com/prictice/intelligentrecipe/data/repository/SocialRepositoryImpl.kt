package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.InteractionApi
import com.prictice.intelligentrecipe.data.remote.api.NotificationApi
import com.prictice.intelligentrecipe.data.remote.api.ReportApi
import com.prictice.intelligentrecipe.data.remote.api.UserApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.CreateReportRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.NotificationDto
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.UserSimpleDto
import com.prictice.intelligentrecipe.domain.model.AppNotification
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserSimple
import com.prictice.intelligentrecipe.domain.repository.SocialRepository
import javax.inject.Inject

class SocialRepositoryImpl @Inject constructor(
    private val interactionApi: InteractionApi,
    private val userApi: UserApi,
    private val notificationApi: NotificationApi,
    private val reportApi: ReportApi
) : SocialRepository {

    override suspend fun toggleFollow(userId: Long): Result<Boolean> {
        return safeApiCall { interactionApi.toggleFollow(userId) }.map { it.isFollowing }
    }

    override suspend fun getFollowers(
        userId: Long,
        page: Int,
        size: Int
    ): Result<PagedData<UserSimple>> {
        return safeApiCall { interactionApi.getFollowers(userId, page, size) }.map { it.toPagedUsers() }
    }

    override suspend fun getFollowing(
        userId: Long,
        page: Int,
        size: Int
    ): Result<PagedData<UserSimple>> {
        return safeApiCall { interactionApi.getFollowing(userId, page, size) }.map { it.toPagedUsers() }
    }

    override suspend fun getUserPosts(
        userId: Long,
        page: Int,
        size: Int
    ): Result<PagedData<Post>> {
        return safeApiCall { userApi.getUserPosts(userId, page, size) }.map { resp ->
            PagedData(
                items = resp.items.map { it.toDomain() },
                total = resp.total,
                pageNum = resp.pageNum,
                pageSize = resp.pageSize,
                pages = resp.pages
            )
        }
    }

    override suspend fun getUserRecipes(
        userId: Long,
        page: Int,
        size: Int
    ): Result<PagedData<Recipe>> {
        return safeApiCall { userApi.getUserRecipes(userId, page, size) }.map { resp ->
            PagedData(
                items = resp.items.map { it.toDomain() },
                total = resp.total,
                pageNum = resp.pageNum,
                pageSize = resp.pageSize,
                pages = resp.pages
            )
        }
    }

    override suspend fun getNotifications(
        onlyUnread: Boolean,
        page: Int,
        size: Int
    ): Result<PagedData<AppNotification>> {
        return safeApiCall { notificationApi.getNotifications(onlyUnread, page, size) }.map { resp ->
            PagedData(
                items = resp.items.map { it.toDomainNotification() },
                total = resp.total,
                pageNum = resp.pageNum,
                pageSize = resp.pageSize,
                pages = resp.pages
            )
        }
    }

    override suspend fun getUnreadNotificationCount(): Result<Int> {
        return safeApiCall { notificationApi.getUnreadCount() }.map { it.unreadCount }
    }

    override suspend fun markNotificationRead(id: Long): Result<Unit> {
        return safeUnitApiCall { notificationApi.markRead(id) }
    }

    override suspend fun markAllNotificationsRead(): Result<Int> {
        return safeApiCall { notificationApi.markAllRead() }.map { it.updatedCount }
    }

    override suspend fun submitReport(
        targetType: String,
        targetId: Long,
        reason: String,
        description: String?
    ): Result<Unit> {
        return safeApiCall {
            reportApi.submitReport(
                CreateReportRequestDto(
                    targetType = targetType,
                    targetId = targetId,
                    reason = reason.trim(),
                    description = description?.trim()?.ifBlank { null }
                )
            )
        }.map { }
    }

    private fun PageResponse<UserSimpleDto>.toPagedUsers(): PagedData<UserSimple> {
        return PagedData(
            items = items.map { it.toSimpleUser() },
            total = total,
            pageNum = pageNum,
            pageSize = pageSize,
            pages = pages
        )
    }

    private fun UserSimpleDto.toSimpleUser(): UserSimple {
        return UserSimple(
            id = id,
            username = username ?: "",
            nickname = nickname ?: username ?: "用户 #$id",
            avatarUrl = avatarUrl ?: ""
        )
    }

    private fun NotificationDto.toDomainNotification(): AppNotification {
        return AppNotification(
            id = id,
            type = type ?: "SYSTEM",
            targetType = targetType,
            targetId = targetId,
            content = content ?: "",
            isRead = isRead,
            createdAt = createdAt?.substringBefore("T") ?: "",
            actor = actor?.toSimpleUser()
        )
    }
}
