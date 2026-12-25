package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ShoppingListApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.AddShoppingItemRequest
import com.prictice.intelligentrecipe.data.remote.dto.CheckoutToPantryRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdateShoppingItemRequest
import com.prictice.intelligentrecipe.domain.model.CheckoutToPantryResult
import com.prictice.intelligentrecipe.domain.model.ImportFromRecipeResult
import com.prictice.intelligentrecipe.domain.model.ShoppingListItem
import com.prictice.intelligentrecipe.domain.repository.ShoppingListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ShoppingListRepositoryImpl @Inject constructor(
    private val shoppingListApi: ShoppingListApi
) : ShoppingListRepository {

    override fun getShoppingList(): Flow<Result<List<ShoppingListItem>>> = flow {
        val result = safeApiCall { shoppingListApi.getShoppingList() }
            .map { list -> list.map { it.toDomain() } }
        emit(result)
    }

    override suspend fun addItem(
        ingredientId: Long?,
        customName: String?,
        quantity: String?,
        unit: String?,
        sourceRecipeId: Long?
    ): Result<ShoppingListItem> {
        return safeApiCall {
            shoppingListApi.addItem(
                AddShoppingItemRequest(
                    ingredientId = ingredientId,
                    customName = customName?.ifBlank { null },
                    quantity = quantity?.ifBlank { null },
                    unit = unit?.ifBlank { null },
                    sourceRecipeId = sourceRecipeId
                )
            )
        }.map { it.toDomain() }
    }

    override suspend fun updateItem(
        id: Long,
        customName: String?,
        quantity: String?,
        unit: String?,
        isChecked: Boolean?
    ): Result<Unit> {
        return safeUnitApiCall {
            shoppingListApi.updateItem(
                id = id,
                request = UpdateShoppingItemRequest(
                    customName = customName?.ifBlank { null },
                    quantity = quantity?.ifBlank { null },
                    unit = unit?.ifBlank { null },
                    isChecked = isChecked
                )
            )
        }
    }

    override suspend fun deleteItem(id: Long): Result<Unit> {
        return safeUnitApiCall { shoppingListApi.deleteItem(id) }
    }

    override suspend fun clearChecked(): Result<Int> {
        return safeApiCall { shoppingListApi.clearChecked() }.map { it.deletedCount }
    }

    override suspend fun importFromRecipe(recipeId: Long): Result<ImportFromRecipeResult> {
        return safeApiCall { shoppingListApi.importFromRecipe(recipeId) }.map { it.toDomain() }
    }

    override suspend fun checkoutToPantry(
        defaultStorageLocation: String,
        defaultShelfLifeDays: Int?,
        clearSkippedCustom: Boolean
    ): Result<CheckoutToPantryResult> {
        return safeApiCall {
            shoppingListApi.checkoutToPantry(
                CheckoutToPantryRequest(
                    defaultStorageLocation = defaultStorageLocation,
                    defaultShelfLifeDays = defaultShelfLifeDays,
                    clearSkippedCustom = clearSkippedCustom
                )
            )
        }.map { it.toDomain() }
    }
}
