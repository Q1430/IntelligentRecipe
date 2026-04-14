package com.prictice.intelligentrecipe.ui.home

import com.prictice.intelligentrecipe.domain.model.Recipe

data class HomeState(
    val recipes: List<Recipe> = emptyList(),
    val favoriteRecipeIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val categories: Set<String> = emptySet(),
    val selectedCategory: List<String> = emptyList()
)