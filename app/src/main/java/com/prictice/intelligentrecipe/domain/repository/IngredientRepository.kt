package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import com.prictice.intelligentrecipe.domain.model.Ingredient
import kotlinx.coroutines.flow.Flow

interface IngredientRepository {
    suspend fun searchIngredients(keyword:String?): Flow<Result<List<Ingredient>>>
}