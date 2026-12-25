package com.prictice.intelligentrecipe.ui.admin

import com.prictice.intelligentrecipe.domain.model.AdminOverviewStats
import com.prictice.intelligentrecipe.domain.model.AdminReportItem
import com.prictice.intelligentrecipe.domain.model.AdminUserItem
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.SensitiveWordItem

enum class AdminTab(val label: String) {
    OVERVIEW("总览"),
    REPORTS("举报"),
    USERS("用户"),
    RECIPES("菜谱"),
    DICTIONARY("词库")
}

enum class DictionarySubTab(val label: String) {
    SENSITIVE_WORDS("敏感词库"),
    INGREDIENTS("食材字典")
}

data class AdminWorkbenchState(
    val isCheckingAuth: Boolean = true,
    val isAuthorized: Boolean = false,
    val accessDenied: Boolean = false,
    val currentAdminUserId: Long? = null,
    val selectedTab: AdminTab = AdminTab.OVERVIEW,

    // 1. 总览看板
    val stats: AdminOverviewStats? = null,
    val isLoadingStats: Boolean = false,

    // 2. 举报工单
    val reportStatusFilter: String = "PENDING", // "" / PENDING / RESOLVED / REJECTED
    val reports: List<AdminReportItem> = emptyList(),
    val reportsPage: Int = 1,
    val hasMoreReports: Boolean = true,
    val isLoadingReports: Boolean = false,
    val handlingReport: AdminReportItem? = null,

    // 3. 用户管理
    val userSearchQuery: String = "",
    val userStatusFilter: String = "", // "" / ACTIVE / BANNED
    val users: List<AdminUserItem> = emptyList(),
    val usersPage: Int = 1,
    val hasMoreUsers: Boolean = true,
    val isLoadingUsers: Boolean = false,
    val togglingUser: AdminUserItem? = null,

    // 4. 菜谱审核
    val recipeSearchQuery: String = "",
    val manualRecipeIdInput: String = "",
    val recipes: List<Recipe> = emptyList(),
    val isLoadingRecipes: Boolean = false,

    // 5. 词库与食材字典
    val dictionarySubTab: DictionarySubTab = DictionarySubTab.SENSITIVE_WORDS,
    val sensitiveWords: List<SensitiveWordItem> = emptyList(),
    val isLoadingSensitiveWords: Boolean = false,
    val showAddSensitiveWordDialog: Boolean = false,

    val ingredientSearchQuery: String = "",
    val ingredients: List<Ingredient> = emptyList(),
    val isLoadingIngredients: Boolean = false,
    val showIngredientDialog: Boolean = false,
    val editingIngredient: Ingredient? = null,

    val isSubmitting: Boolean = false,
    val message: String? = null,
    val error: String? = null
)
