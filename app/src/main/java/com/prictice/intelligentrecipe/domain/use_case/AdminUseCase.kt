package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.AdminOverviewStats
import com.prictice.intelligentrecipe.domain.model.AdminReportItem
import com.prictice.intelligentrecipe.domain.model.AdminUserItem
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.SensitiveWordItem
import com.prictice.intelligentrecipe.domain.repository.AdminRepository
import javax.inject.Inject

class CheckIsAdminUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(profileRole: String? = null): Boolean =
        repository.checkIsAdmin(profileRole)
}

class GetAdminOverviewStatsUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(): Result<AdminOverviewStats> = repository.getOverviewStats()
}

class GetAdminUsersUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(
        keyword: String? = null,
        status: String? = null,
        page: Int = 1,
        size: Int = 20
    ): Result<PagedData<AdminUserItem>> = repository.getUsers(keyword, status, page, size)
}

class UpdateAdminUserStatusUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(userId: Long, status: String): Result<Unit> =
        repository.updateUserStatus(userId, status)
}

class UpdateAdminRecipeStatusUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(recipeId: Long, status: String): Result<Unit> =
        repository.updateRecipeStatus(recipeId, status)
}

class AdminCreateIngredientUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(name: String, category: String?, imageUrl: String?): Result<Ingredient> =
        repository.createIngredient(name, category, imageUrl)
}

class AdminUpdateIngredientUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(
        ingredientId: Long,
        name: String,
        category: String?,
        imageUrl: String?
    ): Result<Unit> = repository.updateIngredient(ingredientId, name, category, imageUrl)
}

class AdminDeleteIngredientUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(ingredientId: Long): Result<Unit> =
        repository.deleteIngredient(ingredientId)
}

class GetAdminReportsUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(
        status: String? = null,
        page: Int = 1,
        size: Int = 20
    ): Result<PagedData<AdminReportItem>> = repository.getReports(status, page, size)
}

class HandleAdminReportUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(
        reportId: Long,
        status: String,
        handleNote: String?,
        removeTarget: Boolean
    ): Result<Unit> = repository.handleReport(reportId, status, handleNote, removeTarget)
}

class GetSensitiveWordsUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(): Result<List<SensitiveWordItem>> = repository.getSensitiveWords()
}

class CreateSensitiveWordUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(word: String, category: String): Result<SensitiveWordItem> =
        repository.createSensitiveWord(word, category)
}

class DeleteSensitiveWordUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(wordId: Long): Result<Unit> = repository.deleteSensitiveWord(wordId)
}
