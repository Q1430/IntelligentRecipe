package com.prictice.intelligentrecipe.ui.home

import com.prictice.intelligentrecipe.domain.model.RecipeAdvancedFilter

sealed class HomeEvent {
    data class SearchQueryChanged(val query: String) : HomeEvent()
    data class CategorySelected(val category: String) : HomeEvent()
    data class FeedModeSelected(val mode: HomeFeedMode) : HomeEvent()
    object OpenFilterSheet : HomeEvent()
    object DismissFilterSheet : HomeEvent()
    data class ApplyAdvancedFilter(val filter: RecipeAdvancedFilter) : HomeEvent()
    object ResetAdvancedFilter : HomeEvent()
    data class ToggleFavorite(val recipeId: Long) : HomeEvent()
    object RefreshRecipes : HomeEvent()
    object LoadMoreRecipes : HomeEvent()
}
