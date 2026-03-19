package com.prictice.intelligentrecipe.ui.home

import com.prictice.intelligentrecipe.domain.model.Recipe

data class HomeState(
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val categories: List<String> = listOf("全部", "早餐", "多蛋白", "面食", "烘焙"),
    val selectedCategory: String = "全部"
)