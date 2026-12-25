package com.prictice.intelligentrecipe.domain.repository

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.AiUsageSummary
import com.prictice.intelligentrecipe.domain.model.GenerateRecipeParam
import com.prictice.intelligentrecipe.domain.model.GeneratedRecipe
import com.prictice.intelligentrecipe.domain.model.MealEstimate
import com.prictice.intelligentrecipe.domain.model.ScannedIngredient
import com.prictice.intelligentrecipe.domain.model.SubstituteIngredientResult

interface AiKitchenRepository {
    suspend fun scanIngredients(imageUri: Uri): Result<List<ScannedIngredient>>

    suspend fun estimateMeal(imageUri: Uri): Result<MealEstimate>

    suspend fun generateRecipe(param: GenerateRecipeParam): Result<GeneratedRecipe>

    suspend fun substituteIngredient(
        ingredientName: String,
        recipeTitle: String? = null,
        reason: String? = null
    ): Result<SubstituteIngredientResult>

    suspend fun getMyAiUsage(limit: Int = 20): Result<AiUsageSummary>
}
