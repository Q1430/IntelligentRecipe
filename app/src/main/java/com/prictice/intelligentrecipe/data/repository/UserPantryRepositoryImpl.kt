package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.PantryApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.PantryBatchRequest
import com.prictice.intelligentrecipe.data.remote.dto.PantryUpdateRequest
import com.prictice.intelligentrecipe.data.remote.dto.PantryUpsertRequest
import com.prictice.intelligentrecipe.domain.model.PantryBatchItem
import com.prictice.intelligentrecipe.domain.model.PantryConsumeResult
import com.prictice.intelligentrecipe.domain.model.UserPantry
import com.prictice.intelligentrecipe.domain.repository.UserPantryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserPantryRepositoryImpl @Inject constructor(
    private val pantryApi: PantryApi
) : UserPantryRepository {

    override fun getMyPantry(storageLocation: String?): Flow<Result<List<UserPantry>>> = flow {
        val result = safeApiCall { pantryApi.getMyPantry(storageLocation) }
            .map { dtos -> dtos.map { it.toDomain() } }
        emit(result)
    }

    override fun getExpiringPantry(days: Int): Flow<Result<List<UserPantry>>> = flow {
        val result = safeApiCall { pantryApi.getExpiringPantry(days) }
            .map { dtos -> dtos.map { it.toDomain() } }
        emit(result)
    }

    override suspend fun addToPantry(
        ingredientId: Long,
        quantity: String,
        expiration: String,
        unit: String?,
        storageLocation: String
    ): Result<Unit> {
        return safeApiCall {
            pantryApi.insertPantry(
                PantryUpsertRequest(
                    ingredientId = ingredientId,
                    quantity = quantity,
                    unit = unit?.ifBlank { null },
                    storageLocation = storageLocation,
                    expiration = expiration.ifBlank { null }
                )
            )
        }.map { }
    }

    override suspend fun batchAddToPantry(items: List<PantryBatchItem>): Result<Int> {
        return safeApiCall {
            pantryApi.batchInsertPantry(
                PantryBatchRequest(
                    items = items.map {
                        PantryUpsertRequest(
                            ingredientId = it.ingredientId,
                            quantity = it.quantity,
                            unit = it.unit?.ifBlank { null },
                            storageLocation = it.storageLocation,
                            expiration = it.expiration?.ifBlank { null }
                        )
                    }
                )
            )
        }.map { it.savedCount }
    }

    override suspend fun updatePantryItem(
        id: Long,
        quantity: String?,
        unit: String?,
        storageLocation: String?,
        expiration: String?
    ): Result<Unit> {
        return safeUnitApiCall {
            pantryApi.updatePantry(
                id = id,
                request = PantryUpdateRequest(
                    quantity = quantity?.ifBlank { null },
                    unit = unit?.ifBlank { null },
                    storageLocation = storageLocation,
                    expiration = expiration?.ifBlank { null }
                )
            )
        }
    }

    override suspend fun consumeByRecipe(recipeId: Long): Result<PantryConsumeResult> {
        return safeApiCall { pantryApi.consumeByRecipe(recipeId) }.map {
            PantryConsumeResult(
                consumedCount = it.consumedCount,
                consumedIngredients = it.consumedIngredients
            )
        }
    }

    override suspend fun clearExpired(): Result<Int> {
        return safeApiCall { pantryApi.clearExpired() }.map { it.deletedCount }
    }

    override suspend fun removeFromPantry(id: Long): Result<Unit> {
        return safeApiCall { pantryApi.removeFromPantry(id) }.map { }
    }

    override suspend fun removeByIngredientId(ingredientId: Long): Result<Unit> {
        return safeApiCall { pantryApi.removeByIngredientId(ingredientId) }.map { }
    }
}
