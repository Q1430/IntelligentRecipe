package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.CheckoutToPantryResult
import com.prictice.intelligentrecipe.domain.model.ImportFromRecipeResult
import com.prictice.intelligentrecipe.domain.model.ShoppingListItem
import com.prictice.intelligentrecipe.domain.repository.ShoppingListRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetShoppingListUseCase @Inject constructor(
    private val repository: ShoppingListRepository
) {
    operator fun invoke(): Flow<Result<List<ShoppingListItem>>> = repository.getShoppingList()
}

class AddShoppingItemUseCase @Inject constructor(
    private val repository: ShoppingListRepository
) {
    suspend operator fun invoke(
        ingredientId: Long? = null,
        customName: String? = null,
        quantity: String? = null,
        unit: String? = null,
        sourceRecipeId: Long? = null
    ): Result<ShoppingListItem> = repository.addItem(
        ingredientId = ingredientId,
        customName = customName,
        quantity = quantity,
        unit = unit,
        sourceRecipeId = sourceRecipeId
    )
}

class UpdateShoppingItemUseCase @Inject constructor(
    private val repository: ShoppingListRepository
) {
    suspend operator fun invoke(
        id: Long,
        customName: String? = null,
        quantity: String? = null,
        unit: String? = null,
        isChecked: Boolean? = null
    ): Result<Unit> = repository.updateItem(
        id = id,
        customName = customName,
        quantity = quantity,
        unit = unit,
        isChecked = isChecked
    )
}

class DeleteShoppingItemUseCase @Inject constructor(
    private val repository: ShoppingListRepository
) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.deleteItem(id)
}

class ClearCheckedShoppingItemsUseCase @Inject constructor(
    private val repository: ShoppingListRepository
) {
    suspend operator fun invoke(): Result<Int> = repository.clearChecked()
}

class ImportMissingFromRecipeUseCase @Inject constructor(
    private val repository: ShoppingListRepository
) {
    suspend operator fun invoke(recipeId: Long): Result<ImportFromRecipeResult> =
        repository.importFromRecipe(recipeId)
}

class CheckoutShoppingToPantryUseCase @Inject constructor(
    private val repository: ShoppingListRepository
) {
    suspend operator fun invoke(
        defaultStorageLocation: String = "FRIDGE",
        defaultShelfLifeDays: Int? = null,
        clearSkippedCustom: Boolean = false
    ): Result<CheckoutToPantryResult> = repository.checkoutToPantry(
        defaultStorageLocation = defaultStorageLocation,
        defaultShelfLifeDays = defaultShelfLifeDays,
        clearSkippedCustom = clearSkippedCustom
    )
}
