package com.prictice.intelligentrecipe.data.remote.dto

data class RecipeIngredientDto(
    val ingredientId: Long? = null,
    val name: String? = null,
    val amount: String? = null,
    val note: String? = null
)
