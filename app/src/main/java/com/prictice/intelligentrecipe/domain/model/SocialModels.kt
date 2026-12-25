package com.prictice.intelligentrecipe.domain.model

data class UserSimple(
    val id: Long,
    val username: String,
    val nickname: String,
    val avatarUrl: String
) {
    val displayName: String
        get() = nickname.ifBlank { username }
}

data class AppNotification(
    val id: Long,
    val type: String,
    val targetType: String?,
    val targetId: Long?,
    val content: String,
    val isRead: Boolean,
    val createdAt: String,
    val actor: UserSimple?
)
