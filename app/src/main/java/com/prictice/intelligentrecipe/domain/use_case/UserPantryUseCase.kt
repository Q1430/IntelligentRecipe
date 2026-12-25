package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.PantryBatchItem
import com.prictice.intelligentrecipe.domain.model.PantryConsumeResult
import com.prictice.intelligentrecipe.domain.model.UserPantry
import com.prictice.intelligentrecipe.domain.repository.UserPantryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMyPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    operator fun invoke(storageLocation: String? = null): Flow<Result<List<UserPantry>>> {
        return repository.getMyPantry(storageLocation)
    }
}

class GetExpiringPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    operator fun invoke(days: Int = 3): Flow<Result<List<UserPantry>>> {
        return repository.getExpiringPantry(days)
    }
}

class AddToPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(
        ingredientId: Long,
        quantity: String,
        expiration: String = "",
        unit: String? = null,
        storageLocation: String = "FRIDGE"
    ): Result<Unit> {
        return repository.addToPantry(
            ingredientId = ingredientId,
            quantity = quantity,
            expiration = expiration,
            unit = unit,
            storageLocation = storageLocation
        )
    }
}

class BatchAddToPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(items: List<PantryBatchItem>): Result<Int> {
        return repository.batchAddToPantry(items)
    }
}

class UpdatePantryItemUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(
        id: Long,
        quantity: String? = null,
        unit: String? = null,
        storageLocation: String? = null,
        expiration: String? = null
    ): Result<Unit> {
        return repository.updatePantryItem(
            id = id,
            quantity = quantity,
            unit = unit,
            storageLocation = storageLocation,
            expiration = expiration
        )
    }
}

class ConsumeByRecipeUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(recipeId: Long): Result<PantryConsumeResult> {
        return repository.consumeByRecipe(recipeId)
    }
}

class ClearExpiredPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(): Result<Int> = repository.clearExpired()
}

class RemoveFromPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.removeFromPantry(id)
}

class RemovePantryByIngredientUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(ingredientId: Long): Result<Unit> =
        repository.removeByIngredientId(ingredientId)
}
