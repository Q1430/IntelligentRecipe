package com.prictice.intelligentrecipe.ui.pantry.smart

import com.prictice.intelligentrecipe.domain.model.SmartRecipeRecommendation
import com.prictice.intelligentrecipe.domain.model.UserPantry

data class SmartMatchState(
    val pantryItems: List<UserPantry> = emptyList(),
    val selectedIngredientIds: Set<Long> = emptySet(),
    val recommendations: List<SmartRecipeRecommendation> = emptyList(),
    // 智能厨房 2.0 过滤条件
    val usePantry: Boolean = true,
    val excludeAllergies: Boolean = true,
    val selectedDifficulty: String? = null,
    val maxCookingTime: Int? = null,
    // 分页与交互态
    val currentPage: Int = 1,
    val hasMore: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val importingRecipeId: Long? = null,
    val error: String? = null,
    val message: String? = null
)
