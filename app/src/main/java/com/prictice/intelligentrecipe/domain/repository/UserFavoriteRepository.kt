package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface UserFavoriteRepository {
    // 获取我的收藏列表
    suspend fun getFavorites(): Flow<Result<List<Recipe>>>

    // 添加收藏/改变收藏状态
    suspend fun toggleFavorite(recipeId: Long): Result<Unit>

    // 检查某个菜谱是否已被我收藏
    suspend fun checkIsFavorite(recipeId: Long): Flow<Result<Boolean>>
}