package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.InteractionApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.UserFavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserFavoriteRepositoryImpl @Inject constructor(
    private val interactionApi: InteractionApi
) : UserFavoriteRepository {

    override suspend fun getFavorites(page: Int, size: Int): Flow<Result<PagedData<Recipe>>> = flow {
        // 移除旧版逐条补拉 getRecipeDetail 的 N+1 性能隐患，后端 v2.0 列表已完整返回 RecipeDto
        val result = safeApiCall { interactionApi.getFavorites(page, size) }.map { pageResp ->
            PagedData(
                items = pageResp.items.map { it.toDomain() },
                total = pageResp.total,
                pageNum = pageResp.pageNum,
                pageSize = pageResp.pageSize,
                pages = pageResp.pages
            )
        }
        emit(result)
    }

    override suspend fun toggleFavorite(recipeId: Long): Flow<Result<Boolean>> = flow {
        emit(safeApiCall { interactionApi.toggleFavorite(recipeId) }.map { it.isFavorite })
    }

    override suspend fun checkIsFavorite(recipeId: Long): Flow<Result<Boolean>> = flow {
        emit(safeApiCall { interactionApi.checkIsFavorite(recipeId) }.map { it.isFavorite })
    }
}
