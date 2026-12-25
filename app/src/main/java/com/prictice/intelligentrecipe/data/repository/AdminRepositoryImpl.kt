package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.local.TokenManager
import com.prictice.intelligentrecipe.data.local.dao.IngredientDao
import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.AdminApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.AdminIngredientUpsertRequest
import com.prictice.intelligentrecipe.data.remote.dto.CreateSensitiveWordRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.HandleReportRequestDto
import com.prictice.intelligentrecipe.domain.model.AdminOverviewStats
import com.prictice.intelligentrecipe.domain.model.AdminReportItem
import com.prictice.intelligentrecipe.domain.model.AdminUserItem
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.SensitiveWordItem
import com.prictice.intelligentrecipe.domain.repository.AdminRepository
import com.prictice.intelligentrecipe.util.JwtRoleCheckResult
import com.prictice.intelligentrecipe.util.JwtRoleParser
import javax.inject.Inject

class AdminRepositoryImpl @Inject constructor(
    private val adminApi: AdminApi,
    private val tokenManager: TokenManager,
    private val ingredientDao: IngredientDao
) : AdminRepository {

    override suspend fun checkIsAdmin(profileRole: String?): Boolean {
        if (!tokenManager.hasSessionSync()) return false

        // 1. 优先检查后端用户资料直接返回的 role 字段
        if (!profileRole.isNullOrBlank()) {
            return JwtRoleParser.isAdminString(profileRole)
        }

        // 2. 其次解析 Access Token 中的 JWT 角色声明（零网络开销）
        when (JwtRoleParser.parseRole(tokenManager.getAccessTokenSync())) {
            JwtRoleCheckResult.ADMIN -> return true
            JwtRoleCheckResult.NON_ADMIN -> return false
            JwtRoleCheckResult.UNKNOWN -> {
                // 3. 若 JWT 与 /users/me 均未携带角色字段，向服务端 /api/admin/stats/overview 权威探测：
                //    200 -> 确认为管理员；403/401/异常 -> 非管理员
                return safeApiCall { adminApi.getOverviewStats() }.isSuccess
            }
        }
    }

    override suspend fun getOverviewStats(): Result<AdminOverviewStats> {
        return safeApiCall { adminApi.getOverviewStats() }.map { dto ->
            AdminOverviewStats(
                totalUsers = dto.totalUsers,
                totalRecipes = dto.totalRecipes,
                totalPosts = dto.totalPosts,
                pendingReports = dto.pendingReports,
                totalAiCalls = dto.totalAiCalls,
                totalAiTokens = dto.totalAiTokens
            )
        }
    }

    override suspend fun getUsers(
        keyword: String?,
        status: String?,
        page: Int,
        size: Int
    ): Result<PagedData<AdminUserItem>> {
        return safeApiCall {
            adminApi.getUsers(
                keyword = keyword?.trim()?.ifBlank { null },
                status = status?.ifBlank { null },
                page = page,
                size = size
            )
        }.map { resp ->
            PagedData(
                items = resp.items.map { dto ->
                    AdminUserItem(
                        id = dto.id,
                        username = dto.username ?: "user_${dto.id}",
                        email = dto.email ?: "",
                        nickname = dto.nickname ?: "",
                        avatarUrl = dto.avatarUrl ?: "",
                        role = dto.role ?: "USER",
                        status = dto.status ?: "ACTIVE",
                        createdAt = dto.createdAt?.substringBefore("T") ?: ""
                    )
                },
                total = resp.total,
                pageNum = resp.pageNum,
                pageSize = resp.pageSize,
                pages = resp.pages
            )
        }
    }

    override suspend fun updateUserStatus(userId: Long, status: String): Result<Unit> {
        return safeUnitApiCall { adminApi.updateUserStatus(userId, status) }
    }

    override suspend fun updateRecipeStatus(recipeId: Long, status: String): Result<Unit> {
        return safeUnitApiCall { adminApi.updateRecipeStatus(recipeId, status) }
    }

    override suspend fun createIngredient(
        name: String,
        category: String?,
        imageUrl: String?
    ): Result<Ingredient> {
        return safeApiCall {
            adminApi.createIngredient(
                AdminIngredientUpsertRequest(
                    name = name.trim(),
                    category = category?.trim()?.ifBlank { null },
                    imageUrl = imageUrl?.trim()?.ifBlank { null }
                )
            )
        }.map { dto ->
            runCatching { ingredientDao.clearAll() }
            dto.toDomain()
        }
    }

    override suspend fun updateIngredient(
        ingredientId: Long,
        name: String,
        category: String?,
        imageUrl: String?
    ): Result<Unit> {
        return safeUnitApiCall {
            adminApi.updateIngredient(
                ingredientId = ingredientId,
                request = AdminIngredientUpsertRequest(
                    name = name.trim(),
                    category = category?.trim()?.ifBlank { null },
                    imageUrl = imageUrl?.trim()?.ifBlank { null }
                )
            )
        }.onSuccess {
            runCatching { ingredientDao.clearAll() }
        }
    }

    override suspend fun deleteIngredient(ingredientId: Long): Result<Unit> {
        return safeUnitApiCall { adminApi.deleteIngredient(ingredientId) }
            .onSuccess {
                runCatching { ingredientDao.clearAll() }
            }
    }

    override suspend fun getReports(
        status: String?,
        page: Int,
        size: Int
    ): Result<PagedData<AdminReportItem>> {
        return safeApiCall {
            adminApi.getReports(status = status?.ifBlank { null }, page = page, size = size)
        }.map { resp ->
            PagedData(
                items = resp.items.map { dto ->
                    AdminReportItem(
                        id = dto.id,
                        reporterId = dto.reporterId,
                        targetType = dto.targetType ?: "POST",
                        targetId = dto.targetId ?: 0L,
                        reason = dto.reason ?: "",
                        description = dto.description ?: "",
                        status = dto.status ?: "PENDING",
                        handleNote = dto.handleNote ?: "",
                        handledAt = dto.handledAt?.substringBefore("T") ?: "",
                        createdAt = dto.createdAt?.substringBefore("T") ?: ""
                    )
                },
                total = resp.total,
                pageNum = resp.pageNum,
                pageSize = resp.pageSize,
                pages = resp.pages
            )
        }
    }

    override suspend fun handleReport(
        reportId: Long,
        status: String,
        handleNote: String?,
        removeTarget: Boolean
    ): Result<Unit> {
        return safeUnitApiCall {
            adminApi.handleReport(
                reportId = reportId,
                request = HandleReportRequestDto(
                    status = status,
                    handleNote = handleNote?.trim()?.ifBlank { null },
                    removeTarget = removeTarget
                )
            )
        }
    }

    override suspend fun getSensitiveWords(): Result<List<SensitiveWordItem>> {
        return safeApiCall { adminApi.getSensitiveWords() }.map { list ->
            list.map { dto ->
                SensitiveWordItem(
                    id = dto.id,
                    word = dto.word ?: "",
                    category = dto.category ?: "GENERAL",
                    createdAt = dto.createdAt?.substringBefore("T") ?: ""
                )
            }
        }
    }

    override suspend fun createSensitiveWord(
        word: String,
        category: String
    ): Result<SensitiveWordItem> {
        return safeApiCall {
            adminApi.createSensitiveWord(
                CreateSensitiveWordRequestDto(
                    word = word.trim(),
                    category = category.trim().ifBlank { "GENERAL" }
                )
            )
        }.map { dto ->
            SensitiveWordItem(
                id = dto.id,
                word = dto.word ?: word.trim(),
                category = dto.category ?: category,
                createdAt = dto.createdAt?.substringBefore("T") ?: ""
            )
        }
    }

    override suspend fun deleteSensitiveWord(wordId: Long): Result<Unit> {
        return safeUnitApiCall { adminApi.deleteSensitiveWord(wordId) }
    }
}
