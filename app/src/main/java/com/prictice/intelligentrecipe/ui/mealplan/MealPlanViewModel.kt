package com.prictice.intelligentrecipe.ui.mealplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.AddMealPlanUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeleteMealPlanUseCase
import com.prictice.intelligentrecipe.domain.use_case.GenerateMealPlanShoppingListUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMealPlanNutritionSummaryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMealPlansUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MealPlanViewModel @Inject constructor(
    private val getMealPlansUseCase: GetMealPlansUseCase,
    private val addMealPlanUseCase: AddMealPlanUseCase,
    private val deleteMealPlanUseCase: DeleteMealPlanUseCase,
    private val getNutritionSummaryUseCase: GetMealPlanNutritionSummaryUseCase,
    private val generateShoppingListUseCase: GenerateMealPlanShoppingListUseCase,
    private val getRecipesUseCase: GetRecipesUseCase,
    private val searchRecipesUseCase: SearchRecipesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MealPlanState())
    val state: StateFlow<MealPlanState> = _state.asStateFlow()

    init {
        loadCurrentWeek()
    }

    fun onEvent(event: MealPlanEvent) {
        when (event) {
            is MealPlanEvent.TabSelected -> {
                _state.update { it.copy(selectedTab = event.tab) }
                if (event.tab == MealPlanTab.NUTRITION) {
                    loadNutritionSummary()
                }
            }
            is MealPlanEvent.PreviousWeek -> {
                _state.update {
                    val newStart = it.weekStartDate.minusWeeks(1)
                    it.copy(weekStartDate = newStart, selectedDate = newStart)
                }
                loadCurrentWeek()
            }
            is MealPlanEvent.NextWeek -> {
                _state.update {
                    val newStart = it.weekStartDate.plusWeeks(1)
                    it.copy(weekStartDate = newStart, selectedDate = newStart)
                }
                loadCurrentWeek()
            }
            is MealPlanEvent.DateSelected -> _state.update { it.copy(selectedDate = event.date) }
            is MealPlanEvent.OpenAddMealDialog -> {
                _state.update { it.copy(addingMealType = event.mealType) }
                searchRecipes("")
            }
            is MealPlanEvent.DismissAddMealDialog -> _state.update { it.copy(addingMealType = null) }
            is MealPlanEvent.SearchRecipesForPlan -> searchRecipes(event.keyword)
            is MealPlanEvent.ConfirmAddMeal -> addMeal(event.recipeId, event.servings, event.note)
            is MealPlanEvent.DeleteMeal -> deleteMeal(event.id)
            is MealPlanEvent.GenerateWeeklyShoppingList -> generateWeeklyShoppingList()
            is MealPlanEvent.DismissShoppingListDialog -> _state.update { it.copy(generatedShoppingList = null) }
            is MealPlanEvent.ImportWeeklyToBuyToShoppingList -> importToBuyItems()
            is MealPlanEvent.Refresh -> loadCurrentWeek()
            is MealPlanEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun loadCurrentWeek() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val plansRes = getMealPlansUseCase(s.startDateStr, s.endDateStr)
            plansRes.onSuccess { list ->
                _state.update { it.copy(items = list, isLoading = false) }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "加载周膳食计划失败") }
            }
            loadNutritionSummary()
        }
    }

    private fun loadNutritionSummary() {
        val s = _state.value
        viewModelScope.launch {
            getNutritionSummaryUseCase(s.startDateStr, s.endDateStr).onSuccess { summary ->
                _state.update { it.copy(nutritionSummary = summary) }
            }
        }
    }

    private fun searchRecipes(keyword: String) {
        viewModelScope.launch {
            val flow = if (keyword.isBlank()) {
                getRecipesUseCase(page = 1, size = 15)
            } else {
                searchRecipesUseCase(keyword.trim(), page = 1, size = 15)
            }
            flow.collect { res ->
                res.onSuccess { paged ->
                    _state.update { it.copy(recipeCandidates = paged.items) }
                }
            }
        }
    }

    private fun addMeal(recipeId: Long, servings: Int, note: String) {
        val s = _state.value
        val mealType = s.addingMealType ?: return
        viewModelScope.launch {
            _state.update { it.copy(isOperating = true) }
            val res = addMealPlanUseCase(
                planDate = s.selectedDateStr,
                mealType = mealType.apiValue,
                recipeId = recipeId,
                servings = servings.coerceIn(1, 20),
                note = note.ifBlank { null }
            )
            res.onSuccess {
                _state.update {
                    it.copy(
                        isOperating = false,
                        addingMealType = null,
                        message = "已添加到 ${s.selectedDateStr} ${mealType.label}"
                    )
                }
                loadCurrentWeek()
            }.onFailure { e ->
                _state.update { it.copy(isOperating = false, error = e.message ?: "添加膳食计划失败") }
            }
        }
    }

    private fun deleteMeal(id: Long) {
        viewModelScope.launch {
            val res = deleteMealPlanUseCase(id)
            res.onSuccess {
                _state.update { it.copy(message = "已移除该餐次计划") }
                loadCurrentWeek()
            }.onFailure { e ->
                _state.update { it.copy(error = e.message ?: "删除失败") }
            }
        }
    }

    private fun generateWeeklyShoppingList() {
        val s = _state.value
        if (s.isGeneratingShoppingList) return
        viewModelScope.launch {
            _state.update { it.copy(isGeneratingShoppingList = true, error = null) }
            val res = generateShoppingListUseCase(s.startDateStr, s.endDateStr)
            res.onSuccess { list ->
                _state.update { it.copy(isGeneratingShoppingList = false, generatedShoppingList = list) }
            }.onFailure { e ->
                _state.update {
                    it.copy(isGeneratingShoppingList = false, error = e.message ?: "生成周采购清单失败")
                }
            }
        }
    }

    private fun importToBuyItems() {
        val s = _state.value
        val toBuy = s.generatedShoppingList?.toBuyItems ?: return
        if (toBuy.isEmpty() || s.isImportingToShoppingList) return
        viewModelScope.launch {
            _state.update { it.copy(isImportingToShoppingList = true, error = null) }
            val res = generateShoppingListUseCase(
                startDate = s.startDateStr,
                endDate = s.endDateStr,
                saveToShoppingList = true
            )
            res.onSuccess { synced ->
                _state.update {
                    it.copy(
                        isImportingToShoppingList = false,
                        generatedShoppingList = null,
                        message = "已将本周 ${synced.toBuyItems.size} 项待购食材一键同步至智能购物清单（自动去重）"
                    )
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        isImportingToShoppingList = false,
                        error = e.message ?: "同步至购物清单失败，请稍后重试"
                    )
                }
            }
        }
    }
}
