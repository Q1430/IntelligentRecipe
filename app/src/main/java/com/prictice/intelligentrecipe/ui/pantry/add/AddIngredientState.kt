package com.prictice.intelligentrecipe.ui.pantry.add

import com.prictice.intelligentrecipe.domain.model.Ingredient

data class AddIngredientState(
    //食材字典搜索结果
    val ingredients: List<Ingredient> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,

    //用户输入
    val searchQuery: String = "",
    val selectedIngredient: Ingredient? = null,
    val quantity: String = "",
    val expireDate: String = "", //yyyy-MM-dd，留空则后端置 null

    //提交流程
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false
)