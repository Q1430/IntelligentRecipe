package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.CheckoutToPantryResult
import com.prictice.intelligentrecipe.domain.model.ImportFromRecipeResult
import com.prictice.intelligentrecipe.domain.model.ShoppingListItem
import kotlinx.coroutines.flow.Flow

interface ShoppingListRepository {
    fun getShoppingList(): Flow<Result<List<ShoppingListItem>>>

    suspend fun addItem(
        ingredientId: Long? = null,
        customName: String? = null,
        quantity: String? = null,
        unit: String? = null,
        sourceRecipeId: Long? = null
    ): Result<ShoppingListItem>

    suspend fun updateItem(
        id: Long,
        customName: String? = null,
        quantity: String? = null,
        unit: String? = null,
        isChecked: Boolean? = null
    ): Result<Unit>

    suspend fun deleteItem(id: Long): Result<Unit>

    suspend fun clearChecked(): Result<Int>

    suspend fun importFromRecipe(recipeId: Long): Result<ImportFromRecipeResult>

    suspend fun checkoutToPantry(
        defaultStorageLocation: String = "FRIDGE",
        defaultShelfLifeDays: Int? = null,
        clearSkippedCustom: Boolean = false
    ): Result<CheckoutToPantryResult>
}
