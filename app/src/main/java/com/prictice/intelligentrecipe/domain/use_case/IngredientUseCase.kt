package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.repository.IngredientRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchIngredientsUseCase @Inject constructor(private val repository: IngredientRepository) {
    suspend operator fun invoke(keyword: String?): Flow<Result<List<Ingredient>>> {
        return repository.searchIngredients(keyword)
    }
}

class GetAllIngredientsUseCase @Inject constructor(private val repository: IngredientRepository) {
    suspend operator fun invoke(): Flow<Result<List<Ingredient>>> {
        return repository.getAllIngredients()
    }
}