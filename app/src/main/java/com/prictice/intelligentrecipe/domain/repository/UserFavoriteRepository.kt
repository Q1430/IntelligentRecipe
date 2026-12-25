package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface UserFavoriteRepository {
    suspend fun getFavorites(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Recipe>>>

    suspend fun toggleFavorite(recipeId: Long): Flow<Result<Boolean>>

    suspend fun checkIsFavorite(recipeId: Long): Flow<Result<Boolean>>
}
