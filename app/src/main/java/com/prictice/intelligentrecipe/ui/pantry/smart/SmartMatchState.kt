package com.prictice.intelligentrecipe.ui.pantry.smart

import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserPantry

data class SmartMatchState(
    //冰箱里的食材列表（用于显示选择面板）
    val pantryItems: List<UserPantry> = emptyList(),
    //用户当前选中的食材ID集合，决定参与匹配的范围
    val selectedIngredientIds: Set<Long> = emptySet(),

    //匹配出的菜谱
    val recipes: List<Recipe> = emptyList(),

    val isLoading: Boolean = false,
    val error: String? = null
)