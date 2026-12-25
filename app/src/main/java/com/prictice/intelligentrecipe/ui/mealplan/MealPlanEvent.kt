package com.prictice.intelligentrecipe.ui.mealplan

import java.time.LocalDate

sealed class MealPlanEvent {
    data class TabSelected(val tab: MealPlanTab) : MealPlanEvent()
    object PreviousWeek : MealPlanEvent()
    object NextWeek : MealPlanEvent()
    data class DateSelected(val date: LocalDate) : MealPlanEvent()
    data class OpenAddMealDialog(val mealType: MealTypeOption) : MealPlanEvent()
    object DismissAddMealDialog : MealPlanEvent()
    data class SearchRecipesForPlan(val keyword: String) : MealPlanEvent()
    data class ConfirmAddMeal(val recipeId: Long, val servings: Int, val note: String) : MealPlanEvent()
    data class DeleteMeal(val id: Long) : MealPlanEvent()
    object GenerateWeeklyShoppingList : MealPlanEvent()
    object DismissShoppingListDialog : MealPlanEvent()
    object ImportWeeklyToBuyToShoppingList : MealPlanEvent()
    object Refresh : MealPlanEvent()
    object DismissMessage : MealPlanEvent()
}
