package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.SmartRecipeRecommendation
import com.prictice.intelligentrecipe.domain.model.SmartRecommendFilter
import com.prictice.intelligentrecipe.domain.repository.SmartKitchenRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SmartRecommendAdvancedUseCase @Inject constructor(
    private val smartKitchenRepository: SmartKitchenRepository
) {
    suspend operator fun invoke(
        filter: SmartRecommendFilter
    ): Flow<Result<PagedData<SmartRecipeRecommendation>>> {
        return smartKitchenRepository.recommendAdvanced(filter)
    }
}

class RecommendByIngredientsUseCase @Inject constructor(
    private val smartKitchenRepository: SmartKitchenRepository
) {
    suspend operator fun invoke(ingredientIds: List<Long>): Flow<Result<List<Recipe>>> {
        return smartKitchenRepository.recommendByIds(ingredientIds)
    }
}

class GetSmartRecommendationsUseCase @Inject constructor(
    private val smartKitchenRepository: SmartKitchenRepository
) {
    suspend operator fun invoke(): Flow<Result<List<Recipe>>> {
        return smartKitchenRepository.recommendByPantry()
    }
}
