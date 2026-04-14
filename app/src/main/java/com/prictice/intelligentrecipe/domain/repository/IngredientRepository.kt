package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Ingredient
import kotlinx.coroutines.flow.Flow

interface IngredientRepository {

    // 按关键词搜索食材（keyword 为空时返回全部）
    suspend fun searchIngredients(keyword: String?): Flow<Result<List<Ingredient>>>

    // 获取所有食材（用于选择食材页面初始化）
    suspend fun getAllIngredients(): Flow<Result<List<Ingredient>>>
}