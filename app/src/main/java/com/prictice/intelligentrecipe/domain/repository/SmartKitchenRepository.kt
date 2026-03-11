package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface SmartKitchenRepository {
    suspend fun recommendByPantry(): Flow<Result<List<Recipe>>>

    suspend fun recommendByIds(ingredients:List<Long>):Flow<Result<List<Recipe>>>
}