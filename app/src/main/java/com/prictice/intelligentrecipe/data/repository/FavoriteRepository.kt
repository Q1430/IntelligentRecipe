package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.UserFavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class FavoriteRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserFavoriteRepository {

    override suspend fun getFavorites(): Flow<Result<List<Recipe>>> = flow {
        try {
            val dtos = apiService.getFavorites()
            emit(Result.success(dtos.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun toggleFavorite(recipeId: Long): Result<Unit> {
        return try {
            apiService.toggleFavorite(recipeId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
//
//    override suspend fun removeFavorite(recipeId: Long): Result<Unit> {
//        return try {
//            apiService.removeFavorite(recipeId)
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }

    override suspend fun checkIsFavorite(recipeId: Long): Flow<Result<Boolean>> = flow {
        try {
            val isFav = apiService.checkIsFavorite(recipeId)
            emit(Result.success(isFav))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}