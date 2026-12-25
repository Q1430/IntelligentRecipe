package com.prictice.intelligentrecipe.domain.model

data class MealPlanItem(
    val id: Long,
    val planDate: String,
    val mealType: String,
    val recipeId: Long,
    val servings: Int,
    val note: String,
    val recipeTitle: String,
    val recipeCover: String,
    val cookingTime: Int,
    val difficulty: String,
    val calories: Int?,
    val protein: String?,
    val fat: String?,
    val carbs: String?
)

data class DailyNutrition(
    val date: String,
    val mealCount: Int,
    val calories: Int,
    val proteinGrams: Double,
    val fatGrams: Double,
    val carbsGrams: Double
)

data class MissingAnalysisRecipe(
    val recipeId: Long,
    val recipeTitle: String
)

data class NutritionSummary(
    val startDate: String,
    val endDate: String,
    val plannedDays: Int,
    val totalMeals: Int,
    val totalCalories: Int,
    val totalProteinGrams: Double,
    val totalFatGrams: Double,
    val totalCarbsGrams: Double,
    val avgDailyCalories: Int,
    val avgDailyProteinGrams: Double,
    val avgDailyFatGrams: Double,
    val avgDailyCarbsGrams: Double,
    val dailyCalorieTarget: Int?,
    val calorieCompletionRate: Double?,
    val dailyBreakdown: List<DailyNutrition>,
    val recipesMissingAnalysis: List<MissingAnalysisRecipe>
)

data class MealPlanShoppingItem(
    val ingredientId: Long?,
    val ingredientName: String,
    val category: String,
    val requiredAmounts: List<String>,
    val sourceRecipes: List<String>,
    val pantryQuantity: String?
)

data class MealPlanShoppingList(
    val startDate: String,
    val endDate: String,
    val totalRecipeCount: Int,
    val toBuyItems: List<MealPlanShoppingItem>,
    val inPantryItems: List<MealPlanShoppingItem>
)
