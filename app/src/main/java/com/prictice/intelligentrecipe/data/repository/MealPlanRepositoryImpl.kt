package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.remote.api.MealPlanApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.CreateMealPlanRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.MealPlanItemDto
import com.prictice.intelligentrecipe.data.remote.dto.MealPlanShoppingItemDto
import com.prictice.intelligentrecipe.domain.model.DailyNutrition
import com.prictice.intelligentrecipe.domain.model.MealPlanItem
import com.prictice.intelligentrecipe.domain.model.MealPlanShoppingItem
import com.prictice.intelligentrecipe.domain.model.MealPlanShoppingList
import com.prictice.intelligentrecipe.domain.model.MissingAnalysisRecipe
import com.prictice.intelligentrecipe.domain.model.NutritionSummary
import com.prictice.intelligentrecipe.domain.repository.MealPlanRepository
import javax.inject.Inject

class MealPlanRepositoryImpl @Inject constructor(
    private val mealPlanApi: MealPlanApi
) : MealPlanRepository {

    override suspend fun getMealPlans(startDate: String, endDate: String): Result<List<MealPlanItem>> {
        return safeApiCall { mealPlanApi.getMealPlans(startDate, endDate) }
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addMealPlan(
        planDate: String,
        mealType: String,
        recipeId: Long,
        servings: Int,
        note: String?
    ): Result<MealPlanItem> {
        return safeApiCall {
            mealPlanApi.addMealPlan(
                CreateMealPlanRequestDto(
                    planDate = planDate,
                    mealType = mealType,
                    recipeId = recipeId,
                    servings = servings,
                    note = note?.trim()?.ifBlank { null }
                )
            )
        }.map { it.toDomain() }
    }

    override suspend fun deleteMealPlan(id: Long): Result<Unit> {
        return safeUnitApiCall { mealPlanApi.deleteMealPlan(id) }
    }

    override suspend fun getNutritionSummary(
        startDate: String,
        endDate: String
    ): Result<NutritionSummary> {
        return safeApiCall { mealPlanApi.getNutritionSummary(startDate, endDate) }.map { dto ->
            NutritionSummary(
                startDate = dto.startDate ?: startDate,
                endDate = dto.endDate ?: endDate,
                plannedDays = dto.plannedDays,
                totalMeals = dto.totalMeals,
                totalCalories = dto.totalCalories,
                totalProteinGrams = dto.totalProteinGrams,
                totalFatGrams = dto.totalFatGrams,
                totalCarbsGrams = dto.totalCarbsGrams,
                avgDailyCalories = dto.avgDailyCalories,
                avgDailyProteinGrams = dto.avgDailyProteinGrams,
                avgDailyFatGrams = dto.avgDailyFatGrams,
                avgDailyCarbsGrams = dto.avgDailyCarbsGrams,
                dailyCalorieTarget = dto.dailyCalorieTarget,
                calorieCompletionRate = dto.calorieCompletionRate,
                dailyBreakdown = dto.dailyBreakdown.map { day ->
                    DailyNutrition(
                        date = day.date ?: "",
                        mealCount = day.mealCount,
                        calories = day.calories,
                        proteinGrams = day.proteinGrams,
                        fatGrams = day.fatGrams,
                        carbsGrams = day.carbsGrams
                    )
                },
                recipesMissingAnalysis = dto.recipesMissingAnalysis.map { m ->
                    MissingAnalysisRecipe(
                        recipeId = m.recipeId,
                        recipeTitle = m.recipeTitle ?: "菜谱 #${m.recipeId}"
                    )
                }
            )
        }
    }

    override suspend fun generateShoppingList(
        startDate: String,
        endDate: String,
        saveToShoppingList: Boolean
    ): Result<MealPlanShoppingList> {
        return safeApiCall {
            mealPlanApi.generateShoppingList(
                startDate = startDate,
                endDate = endDate,
                saveToShoppingList = saveToShoppingList
            )
        }.map { dto ->
            MealPlanShoppingList(
                startDate = dto.startDate ?: startDate,
                endDate = dto.endDate ?: endDate,
                totalRecipeCount = dto.totalRecipeCount,
                toBuyItems = dto.toBuyItems.map { it.toDomain() },
                inPantryItems = dto.inPantryItems.map { it.toDomain() }
            )
        }
    }

    private fun MealPlanItemDto.toDomain(): MealPlanItem {
        return MealPlanItem(
            id = id,
            planDate = planDate ?: "",
            mealType = mealType ?: "LUNCH",
            recipeId = recipeId,
            servings = servings,
            note = note ?: "",
            recipeTitle = recipeTitle ?: "菜谱 #$recipeId",
            recipeCover = recipeCover?.trim() ?: "",
            cookingTime = cookingTime ?: 0,
            difficulty = difficulty ?: "Medium",
            calories = calories,
            protein = protein,
            fat = fat,
            carbs = carbs
        )
    }

    private fun MealPlanShoppingItemDto.toDomain(): MealPlanShoppingItem {
        return MealPlanShoppingItem(
            ingredientId = ingredientId,
            ingredientName = ingredientName ?: "未知食材",
            category = category ?: "其他",
            requiredAmounts = requiredAmounts,
            sourceRecipes = sourceRecipes,
            pantryQuantity = pantryQuantity
        )
    }
}
