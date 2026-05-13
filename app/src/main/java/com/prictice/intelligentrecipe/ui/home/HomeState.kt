package com.prictice.intelligentrecipe.ui.home

import com.prictice.intelligentrecipe.domain.model.Recipe

data class HomeState(
    val recipes: List<Recipe> = emptyList(),
    val favoriteRecipeIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val categories: Set<String> = emptySet(),
    val selectedCategory: List<String> = emptyList(),
    // 分页相关状态
    val currentPage: Int = 1,
    val isLoadingMore: Boolean = false,
    val hasMoreData: Boolean = true
)