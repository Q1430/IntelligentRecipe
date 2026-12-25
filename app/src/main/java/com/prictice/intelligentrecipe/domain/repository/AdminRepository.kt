package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.AdminOverviewStats
import com.prictice.intelligentrecipe.domain.model.AdminReportItem
import com.prictice.intelligentrecipe.domain.model.AdminUserItem
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.SensitiveWordItem

interface AdminRepository {

    /**
     * 权威判定当前登录用户是否为管理员（仅当确认为 ADMIN 时返回 true，游客或普通用户返回 false）
     */
    suspend fun checkIsAdmin(profileRole: String? = null): Boolean

    suspend fun getOverviewStats(): Result<AdminOverviewStats>

    suspend fun getUsers(
        keyword: String? = null,
        status: String? = null,
        page: Int = 1,
        size: Int = 20
    ): Result<PagedData<AdminUserItem>>

    suspend fun updateUserStatus(userId: Long, status: String): Result<Unit>

    suspend fun updateRecipeStatus(recipeId: Long, status: String): Result<Unit>

    suspend fun createIngredient(
        name: String,
        category: String?,
        imageUrl: String?
    ): Result<Ingredient>

    suspend fun updateIngredient(
        ingredientId: Long,
        name: String,
        category: String?,
        imageUrl: String?
    ): Result<Unit>

    suspend fun deleteIngredient(ingredientId: Long): Result<Unit>

    suspend fun getReports(
        status: String? = null,
        page: Int = 1,
        size: Int = 20
    ): Result<PagedData<AdminReportItem>>

    suspend fun handleReport(
        reportId: Long,
        status: String,
        handleNote: String?,
        removeTarget: Boolean
    ): Result<Unit>

    suspend fun getSensitiveWords(): Result<List<SensitiveWordItem>>

    suspend fun createSensitiveWord(word: String, category: String): Result<SensitiveWordItem>

    suspend fun deleteSensitiveWord(wordId: Long): Result<Unit>
}
