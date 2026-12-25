package com.prictice.intelligentrecipe.ui.admin

import com.prictice.intelligentrecipe.domain.model.AdminReportItem
import com.prictice.intelligentrecipe.domain.model.AdminUserItem
import com.prictice.intelligentrecipe.domain.model.Ingredient

sealed class AdminWorkbenchEvent {
    data class SelectTab(val tab: AdminTab) : AdminWorkbenchEvent()
    object RefreshCurrentTab : AdminWorkbenchEvent()

    // 举报工单
    data class SetReportStatusFilter(val status: String) : AdminWorkbenchEvent()
    object LoadMoreReports : AdminWorkbenchEvent()
    data class OpenHandleReportDialog(val report: AdminReportItem) : AdminWorkbenchEvent()
    object DismissHandleReportDialog : AdminWorkbenchEvent()
    data class SubmitHandleReport(
        val reportId: Long,
        val status: String,
        val handleNote: String,
        val removeTarget: Boolean
    ) : AdminWorkbenchEvent()

    // 用户管理
    data class UserSearchChanged(val query: String) : AdminWorkbenchEvent()
    data class SetUserStatusFilter(val status: String) : AdminWorkbenchEvent()
    object SearchUsers : AdminWorkbenchEvent()
    object LoadMoreUsers : AdminWorkbenchEvent()
    data class RequestToggleUserStatus(val user: AdminUserItem) : AdminWorkbenchEvent()
    object DismissToggleUserDialog : AdminWorkbenchEvent()
    object ConfirmToggleUserStatus : AdminWorkbenchEvent()

    // 菜谱审核
    data class RecipeSearchChanged(val query: String) : AdminWorkbenchEvent()
    object SearchRecipes : AdminWorkbenchEvent()
    data class ManualRecipeIdChanged(val idText: String) : AdminWorkbenchEvent()
    data class UpdateRecipeStatus(val recipeId: Long, val status: String) : AdminWorkbenchEvent()

    // 敏感词与食材字典
    data class SelectDictionarySubTab(val subTab: DictionarySubTab) : AdminWorkbenchEvent()
    object OpenAddSensitiveWordDialog : AdminWorkbenchEvent()
    object DismissAddSensitiveWordDialog : AdminWorkbenchEvent()
    data class AddSensitiveWord(val word: String, val category: String) : AdminWorkbenchEvent()
    data class DeleteSensitiveWord(val wordId: Long) : AdminWorkbenchEvent()

    data class IngredientSearchChanged(val query: String) : AdminWorkbenchEvent()
    object OpenCreateIngredientDialog : AdminWorkbenchEvent()
    data class OpenEditIngredientDialog(val ingredient: Ingredient) : AdminWorkbenchEvent()
    object DismissIngredientDialog : AdminWorkbenchEvent()
    data class SaveIngredient(val name: String, val category: String, val imageUrl: String) : AdminWorkbenchEvent()
    data class DeleteIngredient(val ingredientId: Long) : AdminWorkbenchEvent()

    object DismissMessage : AdminWorkbenchEvent()
}
