package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.MealPlanItem
import com.prictice.intelligentrecipe.domain.model.MealPlanShoppingList
import com.prictice.intelligentrecipe.domain.model.NutritionSummary
import com.prictice.intelligentrecipe.domain.repository.MealPlanRepository
import javax.inject.Inject

class GetMealPlansUseCase @Inject constructor(
    private val repository: MealPlanRepository
) {
    suspend operator fun invoke(startDate: String, endDate: String): Result<List<MealPlanItem>> =
        repository.getMealPlans(startDate, endDate)
}

class AddMealPlanUseCase @Inject constructor(
    private val repository: MealPlanRepository
) {
    suspend operator fun invoke(
        planDate: String,
        mealType: String,
        recipeId: Long,
        servings: Int = 1,
        note: String? = null
    ): Result<MealPlanItem> = repository.addMealPlan(planDate, mealType, recipeId, servings, note)
}

class DeleteMealPlanUseCase @Inject constructor(
    private val repository: MealPlanRepository
) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.deleteMealPlan(id)
}

class GetMealPlanNutritionSummaryUseCase @Inject constructor(
    private val repository: MealPlanRepository
) {
    suspend operator fun invoke(startDate: String, endDate: String): Result<NutritionSummary> =
        repository.getNutritionSummary(startDate, endDate)
}

class GenerateMealPlanShoppingListUseCase @Inject constructor(
    private val repository: MealPlanRepository
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        saveToShoppingList: Boolean = false
    ): Result<MealPlanShoppingList> = repository.generateShoppingList(
        startDate = startDate,
        endDate = endDate,
        saveToShoppingList = saveToShoppingList
    )
}
