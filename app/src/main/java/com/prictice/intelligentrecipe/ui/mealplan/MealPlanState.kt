package com.prictice.intelligentrecipe.ui.mealplan

import com.prictice.intelligentrecipe.domain.model.MealPlanItem
import com.prictice.intelligentrecipe.domain.model.MealPlanShoppingList
import com.prictice.intelligentrecipe.domain.model.NutritionSummary
import com.prictice.intelligentrecipe.domain.model.Recipe
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class MealPlanTab(val label: String) {
    SCHEDULE("本周排期"),
    NUTRITION("营养报表")
}

enum class MealTypeOption(val apiValue: String, val label: String) {
    BREAKFAST("BREAKFAST", "早餐"),
    LUNCH("LUNCH", "午餐"),
    DINNER("DINNER", "晚餐"),
    SNACK("SNACK", "加餐")
}

private val shanghaiToday: LocalDate
    get() = LocalDate.now(ZoneId.of("Asia/Shanghai"))

private val defaultWeekStart: LocalDate
    get() = shanghaiToday.with(DayOfWeek.MONDAY)

data class MealPlanState(
    val selectedTab: MealPlanTab = MealPlanTab.SCHEDULE,
    val weekStartDate: LocalDate = defaultWeekStart,
    val selectedDate: LocalDate = shanghaiToday,
    val items: List<MealPlanItem> = emptyList(),
    val nutritionSummary: NutritionSummary? = null,
    val isLoading: Boolean = false,
    val isOperating: Boolean = false,
    // 添加餐次弹窗
    val addingMealType: MealTypeOption? = null,
    val recipeCandidates: List<Recipe> = emptyList(),
    // 周采购清单弹窗
    val generatedShoppingList: MealPlanShoppingList? = null,
    val isGeneratingShoppingList: Boolean = false,
    val isImportingToShoppingList: Boolean = false,
    val message: String? = null,
    val error: String? = null
) {
    val weekEndDate: LocalDate
        get() = weekStartDate.plusDays(6)

    val weekDays: List<LocalDate>
        get() = (0L..6L).map { weekStartDate.plusDays(it) }

    val startDateStr: String
        get() = weekStartDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

    val endDateStr: String
        get() = weekEndDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

    val selectedDateStr: String
        get() = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun itemsForSelectedDate(mealType: MealTypeOption): List<MealPlanItem> {
        return items.filter { it.planDate == selectedDateStr && it.mealType.equals(mealType.apiValue, ignoreCase = true) }
    }
}
