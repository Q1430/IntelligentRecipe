package com.prictice.intelligentrecipe.domain.model

data class PantryBatchItem(
    val ingredientId: Long,
    val quantity: String,
    val unit: String? = null,
    val storageLocation: String = "FRIDGE",
    val expiration: String? = null
)

data class PantryConsumeResult(
    val consumedCount: Int,
    val consumedIngredients: List<String>
)
