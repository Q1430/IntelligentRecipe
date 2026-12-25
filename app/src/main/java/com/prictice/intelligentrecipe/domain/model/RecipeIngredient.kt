package com.prictice.intelligentrecipe.domain.model

data class RecipeIngredient(
    val name: String,
    val amount: String,
    val note: String,
    val ingredientId: Long? = null
)
