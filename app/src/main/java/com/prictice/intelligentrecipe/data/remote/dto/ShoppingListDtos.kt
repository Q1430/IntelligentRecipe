package com.prictice.intelligentrecipe.data.remote.dto

data class ShoppingListItemDto(
    val id: Long,
    val ingredientId: Long? = null,
    val ingredientName: String? = null,
    val ingredientCategory: String? = null,
    val customName: String? = null,
    val displayName: String? = null,
    val quantity: String? = null,
    val unit: String? = null,
    val sourceRecipeId: Long? = null,
    val sourceRecipeTitle: String? = null,
    val isChecked: Boolean = false,
    val createdAt: String? = null
)

data class AddShoppingItemRequest(
    val ingredientId: Long? = null,
    val customName: String? = null,
    val quantity: String? = null,
    val unit: String? = null,
    val sourceRecipeId: Long? = null
)

data class UpdateShoppingItemRequest(
    val customName: String? = null,
    val quantity: String? = null,
    val unit: String? = null,
    val isChecked: Boolean? = null
)

data class ImportFromRecipeResponse(
    val addedCount: Int = 0,
    val items: List<ShoppingListItemDto> = emptyList()
)

data class CheckoutToPantryRequest(
    val defaultStorageLocation: String? = "FRIDGE",
    val defaultShelfLifeDays: Int? = null,
    val clearSkippedCustom: Boolean = false
)

data class CheckoutToPantryResponse(
    val checkedOutCount: Int = 0,
    val addedToPantryCount: Int = 0,
    val skippedCustomCount: Int = 0
)
