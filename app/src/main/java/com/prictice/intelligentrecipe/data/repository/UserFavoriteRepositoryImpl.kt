package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.UserFavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserFavoriteRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserFavoriteRepository {

    override suspend fun getFavorites(page: Int, size: Int): Flow<Result<List<Recipe>>> = flow {
        try {
            val dtos = apiService.getFavorites(page, size)
            // 直接复用 RecipeMapper.kt 里的 toDomain() 扩展函数！
            // 把 RecipeDto 变成了干净的 Recipe 领域模型
            emit(Result.success(dtos.items.map { it.toDomain() }))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun toggleFavorite(recipeId: Long): Flow<Result<Boolean>> = flow {
        try {
            val response = apiService.toggleFavorite(recipeId)
            emit(Result.success(response.isFavorite))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }



    override suspend fun checkIsFavorite(recipeId: Long): Flow<Result<Boolean>> = flow {
        try {
            val response = apiService.checkIsFavorite(recipeId)
            emit(Result.success(response.isFavorite))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}