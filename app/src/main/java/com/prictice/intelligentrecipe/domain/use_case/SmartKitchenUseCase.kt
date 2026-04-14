package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.data.repository.SmartKitchenRepositoryImpl
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.SmartKitchenRepository
import com.prictice.intelligentrecipe.domain.repository.UserPantryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RecommendByIngredientsUseCase @Inject constructor(
    private val smartKitchenRepository: SmartKitchenRepository
){
    suspend operator fun invoke (ingredientIds:List<Long>):Flow<Result<List<Recipe>>> {
        return smartKitchenRepository.recommendByIds(ingredientIds)
    }
}

class GetSmartRecommendationsUseCase @Inject constructor(private val smartKitchenRepository: SmartKitchenRepository) {
    suspend operator fun invoke(): Flow<Result<List<Recipe>>> {
        return smartKitchenRepository.recommendByPantry()
    }
}