package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.repository.IngredientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class IngredientRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : IngredientRepository {

    override suspend fun searchIngredients(keyword: String?): Flow<Result<List<Ingredient>>> = flow {
        try {
            val dtos = apiService.searchIngredients(keyword = keyword)
            emit(Result.success(dtos.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun getAllIngredients(): Flow<Result<List<Ingredient>>> = flow {
        try {
            val dtos = apiService.getAllIngredients()
            emit(Result.success(dtos.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}