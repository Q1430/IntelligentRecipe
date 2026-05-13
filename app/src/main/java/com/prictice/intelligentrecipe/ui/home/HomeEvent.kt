package com.prictice.intelligentrecipe.ui.home

sealed class HomeEvent {
    data class SearchQueryChanged(val query: String) : HomeEvent()
    data class CategorySelected(val category: String) : HomeEvent()
    data class ToggleFavorite(val recipeId: Long) : HomeEvent() // 预留点赞/收藏红心点击事件
    object RefreshRecipes : HomeEvent()
    object LoadMoreRecipes : HomeEvent() // 加载更多事件
}