package com.prictice.intelligentrecipe.ui.pantry.smart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.SmartRecommendFilter
import com.prictice.intelligentrecipe.domain.use_case.GetMyPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.ImportMissingFromRecipeUseCase
import com.prictice.intelligentrecipe.domain.use_case.SmartRecommendAdvancedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SmartMatchViewModel @Inject constructor(
    private val getMyPantryUseCase: GetMyPantryUseCase,
    private val smartRecommendAdvancedUseCase: SmartRecommendAdvancedUseCase,
    private val importMissingFromRecipeUseCase: ImportMissingFromRecipeUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SmartMatchState())
    val state: StateFlow<SmartMatchState> = _state.asStateFlow()

    init {
        loadPantryAndMatch()
    }

    fun onEvent(event: SmartMatchEvent) {
        when (event) {
            is SmartMatchEvent.ToggleIngredient -> {
                _state.update { current ->
                    if (!current.selectedIngredientIds.contains(event.ingredientId) &&
                        current.selectedIngredientIds.size >= 100
                    ) {
                        return@update current.copy(error = "单次手选食材最多支持 100 项")
                    }
                    val updated = current.selectedIngredientIds.toMutableSet().apply {
                        if (contains(event.ingredientId)) remove(event.ingredientId) else add(event.ingredientId)
                    }
                    current.copy(selectedIngredientIds = updated)
                }
            }
            is SmartMatchEvent.SelectAll -> {
                _state.update {
                    it.copy(
                        usePantry = true,
                        selectedIngredientIds = it.pantryItems.map { p -> p.ingredientId }.toSet()
                    )
                }
                fetchRecommendations(reset = true)
            }
            is SmartMatchEvent.ClearSelection -> {
                _state.update { it.copy(selectedIngredientIds = emptySet(), usePantry = false) }
            }
            is SmartMatchEvent.ToggleUsePantry -> {
                _state.update { it.copy(usePantry = event.enabled) }
                fetchRecommendations(reset = true)
            }
            is SmartMatchEvent.ToggleExcludeAllergies -> {
                _state.update { it.copy(excludeAllergies = event.enabled) }
                fetchRecommendations(reset = true)
            }
            is SmartMatchEvent.DifficultySelected -> {
                _state.update { it.copy(selectedDifficulty = event.difficulty) }
                fetchRecommendations(reset = true)
            }
            is SmartMatchEvent.MaxCookingTimeSelected -> {
                _state.update { it.copy(maxCookingTime = event.minutes) }
                fetchRecommendations(reset = true)
            }
            is SmartMatchEvent.RefreshMatch -> fetchRecommendations(reset = true)
            is SmartMatchEvent.LoadMore -> {
                if (!_state.value.isLoading && !_state.value.isLoadingMore && _state.value.hasMore) {
                    fetchRecommendations(reset = false)
                }
            }
            is SmartMatchEvent.ImportMissingToShoppingList -> importMissing(event.recipeId)
            is SmartMatchEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun loadPantryAndMatch() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getMyPantryUseCase().collect { result ->
                result.onSuccess { items ->
                    val validIds = items.filter { it.expiryStatus != "EXPIRED" }.map { it.ingredientId }.toSet()
                    _state.update {
                        it.copy(
                            pantryItems = items,
                            selectedIngredientIds = validIds
                        )
                    }
                    fetchRecommendations(reset = true)
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "无法加载冰箱食材") }
                }
            }
        }
    }

    private fun fetchRecommendations(reset: Boolean) {
        val current = _state.value
        val targetPage = if (reset) 1 else current.currentPage + 1
        val manualIds = current.selectedIngredientIds.toList()

        if (!current.usePantry && manualIds.isEmpty()) {
            _state.update {
                it.copy(
                    recommendations = emptyList(),
                    isLoading = false,
                    isLoadingMore = false,
                    error = "请开启冰箱库存或至少选择一种食材"
                )
            }
            return
        }

        // 若用户从冰箱列表中取消勾选了部分食材，则以手选食材为准（usePantry=false）精准匹配所选子集
        val allValidPantryIds = current.pantryItems.filter { it.expiryStatus != "EXPIRED" }.map { it.ingredientId }.toSet()
        val effectiveUsePantry = current.usePantry && (allValidPantryIds.isEmpty() || current.selectedIngredientIds == allValidPantryIds)

        val filter = SmartRecommendFilter(
            usePantry = effectiveUsePantry,
            ingredientIds = if (effectiveUsePantry) null else manualIds,
            difficulty = current.selectedDifficulty,
            maxCookingTime = current.maxCookingTime,
            excludeAllergies = current.excludeAllergies,
            page = targetPage,
            size = 15
        )

        viewModelScope.launch {
            _state.update {
                if (reset) it.copy(isLoading = true, error = null)
                else it.copy(isLoadingMore = true, error = null)
            }
            smartRecommendAdvancedUseCase(filter).collect { result ->
                result.onSuccess { paged ->
                    _state.update {
                        it.copy(
                            recommendations = if (reset) paged.items else it.recommendations + paged.items,
                            currentPage = paged.pageNum,
                            hasMore = paged.hasMore,
                            isLoading = false,
                            isLoadingMore = false
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = e.message ?: "智能匹配失败"
                        )
                    }
                }
            }
        }
    }

    private fun importMissing(recipeId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(importingRecipeId = recipeId) }
            val result = importMissingFromRecipeUseCase(recipeId)
            result.onSuccess { res ->
                val msg = if (res.addedCount > 0) {
                    "已将 ${res.addedCount} 项缺失食材加入购物清单"
                } else {
                    "所需食材已在冰箱或购物清单中"
                }
                _state.update { it.copy(importingRecipeId = null, message = msg) }
            }.onFailure { e ->
                _state.update {
                    it.copy(importingRecipeId = null, error = e.message ?: "加入购物清单失败")
                }
            }
        }
    }
}
