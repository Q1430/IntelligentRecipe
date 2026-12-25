package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.mapper.toRecommendation
import com.prictice.intelligentrecipe.data.remote.api.SmartKitchenApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.dto.SmartRecommendRequest
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.SmartRecipeRecommendation
import com.prictice.intelligentrecipe.domain.model.SmartRecommendFilter
import com.prictice.intelligentrecipe.domain.repository.SmartKitchenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SmartKitchenRepositoryImpl @Inject constructor(
    private val smartKitchenApi: SmartKitchenApi
) : SmartKitchenRepository {

    companion object {
        const val MAX_INGREDIENT_IDS = 100
    }

    override suspend fun recommendAdvanced(
        filter: SmartRecommendFilter
    ): Flow<Result<PagedData<SmartRecipeRecommendation>>> = flow {
        val sanitizedIds = filter.ingredientIds
            ?.distinct()
            ?.take(MAX_INGREDIENT_IDS)
            ?.takeIf { it.isNotEmpty() }
        val result = safeApiCall {
            smartKitchenApi.recommendAdvanced(
                SmartRecommendRequest(
                    usePantry = filter.usePantry,
                    ingredientIds = sanitizedIds,
                    category = filter.category?.ifBlank { null },
                    difficulty = filter.difficulty?.ifBlank { null },
                    maxCookingTime = filter.maxCookingTime,
                    excludeAllergies = filter.excludeAllergies,
                    page = filter.page,
                    size = filter.size.coerceIn(1, 50)
                )
            )
        }.map { pageResp ->
            PagedData(
                items = pageResp.items.map { it.toRecommendation() },
                total = pageResp.total,
                pageNum = pageResp.pageNum,
                pageSize = pageResp.pageSize,
                pages = pageResp.pages
            )
        }
        emit(result)
    }

    override suspend fun recommendByPantry(): Flow<Result<List<Recipe>>> = flow {
        val result = safeApiCall { smartKitchenApi.recommendByPantry() }
            .map { dtos -> dtos.map { it.toDomain() } }
        emit(result)
    }

    override suspend fun recommendByIds(ingredients: List<Long>): Flow<Result<List<Recipe>>> = flow {
        val sanitizedIds = ingredients.distinct().take(MAX_INGREDIENT_IDS)
        val result = safeApiCall { smartKitchenApi.recommendByIngredients(sanitizedIds) }
            .map { dtos -> dtos.map { it.toDomain() } }
        emit(result)
    }
}
