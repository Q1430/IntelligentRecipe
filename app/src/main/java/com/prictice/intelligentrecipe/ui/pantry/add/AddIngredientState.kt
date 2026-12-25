package com.prictice.intelligentrecipe.ui.pantry.add

import com.prictice.intelligentrecipe.domain.model.Ingredient

data class AddIngredientState(
    val ingredients: List<Ingredient> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedIngredient: Ingredient? = null,
    val quantity: String = "",
    val unit: String = "",
    val storageLocation: String = "FRIDGE",
    val expireDate: String = "",
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false
)
