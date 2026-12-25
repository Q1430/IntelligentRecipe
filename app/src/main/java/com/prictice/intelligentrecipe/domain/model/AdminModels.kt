package com.prictice.intelligentrecipe.domain.model

data class AdminOverviewStats(
    val totalUsers: Long = 0L,
    val totalRecipes: Long = 0L,
    val totalPosts: Long = 0L,
    val pendingReports: Long = 0L,
    val totalAiCalls: Long = 0L,
    val totalAiTokens: Long = 0L
)

data class AdminUserItem(
    val id: Long,
    val username: String,
    val email: String,
    val nickname: String,
    val avatarUrl: String,
    val role: String,
    val status: String, // ACTIVE / BANNED
    val createdAt: String
) {
    val displayName: String get() = nickname.ifBlank { username }
    val isBanned: Boolean get() = status.equals("BANNED", ignoreCase = true)
    val isAdmin: Boolean get() = role.equals("ADMIN", ignoreCase = true) || role.equals("ROLE_ADMIN", ignoreCase = true)
}

data class AdminReportItem(
    val id: Long,
    val reporterId: Long?,
    val targetType: String, // POST / COMMENT / RECIPE / USER
    val targetId: Long,
    val reason: String,
    val description: String,
    val status: String, // PENDING / RESOLVED / REJECTED
    val handleNote: String,
    val handledAt: String,
    val createdAt: String
)

data class SensitiveWordItem(
    val id: Long,
    val word: String,
    val category: String,
    val createdAt: String
)
