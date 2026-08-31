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
            val recipes = dtos.items.map { it.toDomain() }
            val enriched = recipes.map { recipe ->
                if (recipe.coverImageUrl.isBlank()) {
                    try {
                        val detail = apiService.getRecipeDetail(recipe.id).toDomain()
                        recipe.copy(
                            coverImageUrl = detail.coverImageUrl,
                            cookingTime = detail.cookingTime,
                            difficulty = detail.difficulty
                        )
                    } catch (_: Exception) {
                        recipe
                    }
                } else {
                    recipe
                }
            }
            emit(Result.success(enriched))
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