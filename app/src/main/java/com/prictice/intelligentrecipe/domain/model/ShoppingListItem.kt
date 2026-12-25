package com.prictice.intelligentrecipe.domain.model

data class ShoppingListItem(
    val id: Long,
    val ingredientId: Long?,
    val ingredientName: String?,
    val ingredientCategory: String?,
    val customName: String?,
    val displayName: String,
    val quantity: String,
    val unit: String,
    val sourceRecipeId: Long?,
    val sourceRecipeTitle: String?,
    val isChecked: Boolean,
    val createdAt: String
)

data class ImportFromRecipeResult(
    val addedCount: Int,
    val items: List<ShoppingListItem>
)

data class CheckoutToPantryResult(
    val checkedOutCount: Int,
    val addedToPantryCount: Int,
    val skippedCustomCount: Int
)
