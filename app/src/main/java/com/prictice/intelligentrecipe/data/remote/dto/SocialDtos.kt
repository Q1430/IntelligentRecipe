package com.prictice.intelligentrecipe.data.remote.dto

data class FollowToggleResponseDto(
    val isFollowing: Boolean = false
)

data class UserSimpleDto(
    val id: Long,
    val username: String? = null,
    val nickname: String? = null,
    val avatarUrl: String? = null
)

data class NotificationDto(
    val id: Long,
    val type: String? = null,
    val targetType: String? = null,
    val targetId: Long? = null,
    val content: String? = null,
    val isRead: Boolean = false,
    val createdAt: String? = null,
    val actor: UserSimpleDto? = null
)

data class UnreadCountResponseDto(
    val unreadCount: Int = 0
)

data class ReadAllResponseDto(
    val updatedCount: Int = 0
)

data class CreateReportRequestDto(
    val targetType: String,
    val targetId: Long,
    val reason: String,
    val description: String? = null
)

data class ReportDto(
    val id: Long = 0L,
    val targetType: String? = null,
    val targetId: Long? = null,
    val reason: String? = null,
    val status: String? = null
)
