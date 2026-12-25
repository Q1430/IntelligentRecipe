package com.prictice.intelligentrecipe.data.remote.dto

// 9.2 拍冰箱 / 小票识别食材
data class ScanIngredientsResponseDto(
    val items: List<ScannedIngredientDto> = emptyList()
)

data class ScannedIngredientDto(
    val name: String? = null,
    val quantity: String? = null,
    val category: String? = null,
    val confidence: String? = null,
    val matchedIngredientId: Long? = null,
    val matchedIngredientName: String? = null
)

// 9.3 拍餐盘估算餐食热量
data class MealEstimateResponseDto(
    val dishName: String? = null,
    val estimatedCalories: Int? = null,
    val protein: String? = null,
    val fat: String? = null,
    val carbs: String? = null,
    val ingredientsGuess: List<String> = emptyList(),
    val portionAssessment: String? = null,
    val healthComment: String? = null
)

// 9.4 AI 清冰箱创意菜谱生成
data class GenerateRecipeRequestDto(
    val usePantry: Boolean = true,
    val extraIngredients: List<String>? = null,
    val maxCookingTime: Int? = null,
    val cuisine: String? = null,
    val tastePreference: String? = null,
    val saveToRecipes: Boolean = false
)

data class GeneratedRecipeResponseDto(
    val title: String? = null,
    val description: String? = null,
    val difficulty: String? = null,
    val cookingTime: Int? = null,
    val category: String? = null,
    val estimatedCalories: Int? = null,
    val usedPantryIngredients: List<String> = emptyList(),
    val extraNeededIngredients: List<String> = emptyList(),
    val ingredients: List<GeneratedIngredientDto> = emptyList(),
    val steps: List<GeneratedStepDto> = emptyList(),
    val tips: String? = null,
    val savedRecipeId: Long? = null
)

data class GeneratedIngredientDto(
    val name: String? = null,
    val amount: String? = null,
    val note: String? = null
)

data class GeneratedStepDto(
    val stepOrder: Int? = null,
    val content: String? = null
)

// 9.5 AI 食材替换助手
data class SubstituteIngredientRequestDto(
    val ingredientName: String,
    val recipeTitle: String? = null,
    val reason: String? = null
)

data class SubstituteIngredientResponseDto(
    val originalIngredient: String? = null,
    val substitutes: List<SubstituteOptionDto> = emptyList()
)

data class SubstituteOptionDto(
    val name: String? = null,
    val ratio: String? = null,
    val flavorImpact: String? = null,
    val notes: String? = null
)

// 9.6 AI 调用记录与总 Token 消耗
data class AiUsageSummaryDto(
    val totalTokensUsed: Long = 0L,
    val recentLogs: List<AiUsageLogDto> = emptyList()
)

data class AiUsageLogDto(
    val id: Long = 0L,
    val userId: Long? = null,
    val featureType: String? = null,
    val modelName: String? = null,
    val promptTokens: Int = 0,
    val outputTokens: Int = 0,
    val totalTokens: Int = 0,
    val latencyMs: Long = 0L,
    val status: String? = null,
    val errorMessage: String? = null,
    val createdAt: String? = null
)
