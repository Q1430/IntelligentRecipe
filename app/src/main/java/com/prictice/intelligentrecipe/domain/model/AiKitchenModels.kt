package com.prictice.intelligentrecipe.domain.model

data class ScannedIngredient(
    val name: String,
    val quantity: String,
    val category: String,
    val confidence: String,
    val matchedIngredientId: Long?,
    val matchedIngredientName: String?
)

data class MealEstimate(
    val dishName: String,
    val estimatedCalories: Int,
    val protein: String,
    val fat: String,
    val carbs: String,
    val ingredientsGuess: List<String>,
    val portionAssessment: String,
    val healthComment: String
)

data class GenerateRecipeParam(
    val usePantry: Boolean = true,
    val extraIngredients: List<String> = emptyList(),
    val maxCookingTime: Int? = null,
    val cuisine: String? = null,
    val tastePreference: String? = null,
    val saveToRecipes: Boolean = false
)

data class GeneratedRecipe(
    val title: String,
    val description: String,
    val difficulty: String,
    val cookingTime: Int,
    val category: String,
    val estimatedCalories: Int,
    val usedPantryIngredients: List<String>,
    val extraNeededIngredients: List<String>,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
    val tips: String,
    val savedRecipeId: Long?
)

data class SubstituteOption(
    val name: String,
    val ratio: String,
    val flavorImpact: String,
    val notes: String
)

data class SubstituteIngredientResult(
    val originalIngredient: String,
    val substitutes: List<SubstituteOption>
)

data class AiUsageLog(
    val id: Long,
    val featureType: String,
    val modelName: String,
    val promptTokens: Int,
    val outputTokens: Int,
    val totalTokens: Int,
    val latencyMs: Long,
    val status: String,
    val errorMessage: String?,
    val createdAt: String
)

data class AiUsageSummary(
    val totalTokensUsed: Long,
    val recentLogs: List<AiUsageLog>
)
