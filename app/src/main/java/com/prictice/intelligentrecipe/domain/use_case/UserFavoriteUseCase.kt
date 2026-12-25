package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.UserFavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(private val repository: UserFavoriteRepository) {
    suspend operator fun invoke(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Recipe>>> =
        repository.getFavorites(page, size)
}

class ToggleFavoriteUseCase @Inject constructor(private val repository: UserFavoriteRepository) {
    suspend operator fun invoke(recipeId: Long): Flow<Result<Boolean>> =
        repository.toggleFavorite(recipeId)
}

class CheckIsFavoriteUseCase @Inject constructor(private val repository: UserFavoriteRepository) {
    suspend operator fun invoke(recipeId: Long): Flow<Result<Boolean>> =
        repository.checkIsFavorite(recipeId)
}
