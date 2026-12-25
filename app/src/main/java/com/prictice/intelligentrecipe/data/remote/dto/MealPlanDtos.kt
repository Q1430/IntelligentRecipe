package com.prictice.intelligentrecipe.data.remote.dto

data class MealPlanItemDto(
    val id: Long,
    val planDate: String? = null,
    val mealType: String? = null,
    val recipeId: Long,
    val servings: Int = 1,
    val note: String? = null,
    val recipeTitle: String? = null,
    val recipeCover: String? = null,
    val cookingTime: Int? = null,
    val difficulty: String? = null,
    val calories: Int? = null,
    val protein: String? = null,
    val fat: String? = null,
    val carbs: String? = null
)

data class CreateMealPlanRequestDto(
    val planDate: String,
    val mealType: String,
    val recipeId: Long,
    val servings: Int = 1,
    val note: String? = null
)

data class NutritionSummaryDto(
    val startDate: String? = null,
    val endDate: String? = null,
    val plannedDays: Int = 0,
    val totalMeals: Int = 0,
    val totalCalories: Int = 0,
    val totalProteinGrams: Double = 0.0,
    val totalFatGrams: Double = 0.0,
    val totalCarbsGrams: Double = 0.0,
    val avgDailyCalories: Int = 0,
    val avgDailyProteinGrams: Double = 0.0,
    val avgDailyFatGrams: Double = 0.0,
    val avgDailyCarbsGrams: Double = 0.0,
    val dailyCalorieTarget: Int? = null,
    val calorieCompletionRate: Double? = null,
    val dailyBreakdown: List<DailyNutritionDto> = emptyList(),
    val recipesMissingAnalysis: List<MissingAnalysisRecipeDto> = emptyList()
)

data class DailyNutritionDto(
    val date: String? = null,
    val mealCount: Int = 0,
    val calories: Int = 0,
    val proteinGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val carbsGrams: Double = 0.0
)

data class MissingAnalysisRecipeDto(
    val recipeId: Long,
    val recipeTitle: String? = null
)

data class MealPlanShoppingListDto(
    val startDate: String? = null,
    val endDate: String? = null,
    val totalRecipeCount: Int = 0,
    val toBuyItems: List<MealPlanShoppingItemDto> = emptyList(),
    val inPantryItems: List<MealPlanShoppingItemDto> = emptyList()
)

data class MealPlanShoppingItemDto(
    val ingredientId: Long? = null,
    val ingredientName: String? = null,
    val category: String? = null,
    val requiredAmounts: List<String> = emptyList(),
    val sourceRecipes: List<String> = emptyList(),
    val pantryQuantity: String? = null
)
