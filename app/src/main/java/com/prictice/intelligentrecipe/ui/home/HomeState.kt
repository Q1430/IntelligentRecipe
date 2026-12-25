package com.prictice.intelligentrecipe.ui.home

import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeAdvancedFilter

enum class HomeFeedMode(val label: String) {
    LATEST("推荐"),
    POPULAR("热门榜"),
    RANDOM("随便吃点")
}

data class HomeState(
    val recipes: List<Recipe> = emptyList(),
    val favoriteRecipeIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val categories: Set<String> = emptySet(),
    val selectedCategory: List<String> = emptyList(),
    val feedMode: HomeFeedMode = HomeFeedMode.LATEST,
    val advancedFilter: RecipeAdvancedFilter = RecipeAdvancedFilter(),
    val showFilterSheet: Boolean = false,
    val currentPage: Int = 1,
    val isLoadingMore: Boolean = false,
    val hasMoreData: Boolean = true
)
