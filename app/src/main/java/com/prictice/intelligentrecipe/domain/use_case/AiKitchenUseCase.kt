package com.prictice.intelligentrecipe.domain.use_case

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.AiUsageSummary
import com.prictice.intelligentrecipe.domain.model.GenerateRecipeParam
import com.prictice.intelligentrecipe.domain.model.GeneratedRecipe
import com.prictice.intelligentrecipe.domain.model.MealEstimate
import com.prictice.intelligentrecipe.domain.model.ScannedIngredient
import com.prictice.intelligentrecipe.domain.model.SubstituteIngredientResult
import com.prictice.intelligentrecipe.domain.repository.AiKitchenRepository
import javax.inject.Inject

class ScanIngredientsUseCase @Inject constructor(
    private val repository: AiKitchenRepository
) {
    suspend operator fun invoke(imageUri: Uri): Result<List<ScannedIngredient>> =
        repository.scanIngredients(imageUri)
}

class EstimateMealUseCase @Inject constructor(
    private val repository: AiKitchenRepository
) {
    suspend operator fun invoke(imageUri: Uri): Result<MealEstimate> =
        repository.estimateMeal(imageUri)
}

class GenerateAiRecipeUseCase @Inject constructor(
    private val repository: AiKitchenRepository
) {
    suspend operator fun invoke(param: GenerateRecipeParam): Result<GeneratedRecipe> =
        repository.generateRecipe(param)
}

class SubstituteIngredientUseCase @Inject constructor(
    private val repository: AiKitchenRepository
) {
    suspend operator fun invoke(
        ingredientName: String,
        recipeTitle: String? = null,
        reason: String? = null
    ): Result<SubstituteIngredientResult> =
        repository.substituteIngredient(ingredientName, recipeTitle, reason)
}

class GetMyAiUsageUseCase @Inject constructor(
    private val repository: AiKitchenRepository
) {
    suspend operator fun invoke(limit: Int = 20): Result<AiUsageSummary> =
        repository.getMyAiUsage(limit)
}
