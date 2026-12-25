package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.SmartRecipeRecommendation
import com.prictice.intelligentrecipe.domain.model.SmartRecommendFilter
import kotlinx.coroutines.flow.Flow

interface SmartKitchenRepository {
    suspend fun recommendAdvanced(
        filter: SmartRecommendFilter
    ): Flow<Result<PagedData<SmartRecipeRecommendation>>>

    suspend fun recommendByPantry(): Flow<Result<List<Recipe>>>

    suspend fun recommendByIds(ingredients: List<Long>): Flow<Result<List<Recipe>>>
}
