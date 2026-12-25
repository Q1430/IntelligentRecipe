package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.PantryBatchItem
import com.prictice.intelligentrecipe.domain.model.PantryConsumeResult
import com.prictice.intelligentrecipe.domain.model.UserPantry
import kotlinx.coroutines.flow.Flow

interface UserPantryRepository {
    fun getMyPantry(storageLocation: String? = null): Flow<Result<List<UserPantry>>>

    fun getExpiringPantry(days: Int = 3): Flow<Result<List<UserPantry>>>

    suspend fun addToPantry(
        ingredientId: Long,
        quantity: String,
        expiration: String = "",
        unit: String? = null,
        storageLocation: String = "FRIDGE"
    ): Result<Unit>

    suspend fun batchAddToPantry(items: List<PantryBatchItem>): Result<Int>

    suspend fun updatePantryItem(
        id: Long,
        quantity: String? = null,
        unit: String? = null,
        storageLocation: String? = null,
        expiration: String? = null
    ): Result<Unit>

    suspend fun consumeByRecipe(recipeId: Long): Result<PantryConsumeResult>

    suspend fun clearExpired(): Result<Int>

    suspend fun removeFromPantry(id: Long): Result<Unit>

    suspend fun removeByIngredientId(ingredientId: Long): Result<Unit>
}
