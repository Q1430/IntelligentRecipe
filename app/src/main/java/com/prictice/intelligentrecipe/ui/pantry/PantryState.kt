package com.prictice.intelligentrecipe.ui.pantry

import com.prictice.intelligentrecipe.domain.model.UserPantry

data class PantryState(
    val items: List<UserPantry> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val categories: List<String> = listOf("全部", "蔬菜", "肉类", "水果", "奶制品"),//TODO("暂时写死")
    val selectedCategory: String = "全部",
    val searchQuery: String = "",
    val isSearchBarVisible: Boolean = false
)