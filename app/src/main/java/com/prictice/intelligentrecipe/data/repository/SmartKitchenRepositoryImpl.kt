package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.SmartKitchenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SmartKitchenRepositoryImpl @Inject constructor(
    private val apiService: ApiService
):SmartKitchenRepository{
    override suspend fun recommendByPantry(): Flow<Result<List<Recipe>>>  = flow{
        try {
            val dtos = apiService.recommendByPantry()
            emit(Result.success(dtos.map { it.toDomain() }))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }

    override suspend fun recommendByIds(ingredientIds: List<Long>): Flow<Result<List<Recipe>>> =flow{
        try {
            val dtos = apiService.recommendByIngredients(ingredientIds)
            emit(Result.success(dtos.map { it.toDomain()}))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }

}