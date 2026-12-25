package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.MealPlanItem
import com.prictice.intelligentrecipe.domain.model.MealPlanShoppingList
import com.prictice.intelligentrecipe.domain.model.NutritionSummary

interface MealPlanRepository {
    suspend fun getMealPlans(startDate: String, endDate: String): Result<List<MealPlanItem>>

    suspend fun addMealPlan(
        planDate: String,
        mealType: String,
        recipeId: Long,
        servings: Int = 1,
        note: String? = null
    ): Result<MealPlanItem>

    suspend fun deleteMealPlan(id: Long): Result<Unit>

    suspend fun getNutritionSummary(startDate: String, endDate: String): Result<NutritionSummary>

    suspend fun generateShoppingList(
        startDate: String,
        endDate: String,
        saveToShoppingList: Boolean = false
    ): Result<MealPlanShoppingList>
}
