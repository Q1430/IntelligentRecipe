package com.prictice.intelligentrecipe.data.remote.dto

data class AdminOverviewStatsDto(
    val totalUsers: Long = 0L,
    val totalRecipes: Long = 0L,
    val totalPosts: Long = 0L,
    val pendingReports: Long = 0L,
    val totalAiCalls: Long = 0L,
    val totalAiTokens: Long = 0L
)

data class AdminUserDto(
    val id: Long,
    val username: String? = null,
    val email: String? = null,
    val nickname: String? = null,
    val avatarUrl: String? = null,
    val role: String? = null,
    val status: String? = null,
    val createdAt: String? = null
)

data class AdminIngredientUpsertRequest(
    val name: String,
    val category: String? = null,
    val imageUrl: String? = null
)

data class AdminReportDto(
    val id: Long,
    val reporterId: Long? = null,
    val targetType: String? = null,
    val targetId: Long? = null,
    val reason: String? = null,
    val description: String? = null,
    val status: String? = null,
    val handleNote: String? = null,
    val handledBy: Long? = null,
    val handledAt: String? = null,
    val createdAt: String? = null
)

data class HandleReportRequestDto(
    val status: String, // RESOLVED / REJECTED
    val handleNote: String? = null,
    val removeTarget: Boolean = false
)

data class SensitiveWordDto(
    val id: Long,
    val word: String? = null,
    val category: String? = null,
    val createdAt: String? = null
)

data class CreateSensitiveWordRequestDto(
    val word: String,
    val category: String = "GENERAL"
)
