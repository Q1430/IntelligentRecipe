package com.prictice.intelligentrecipe.ui.pantry.smart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetMyPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetSmartRecommendationsUseCase
import com.prictice.intelligentrecipe.domain.use_case.RecommendByIngredientsUseCase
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
    private val getSmartRecommendationsUseCase: GetSmartRecommendationsUseCase,
    private val recommendByIngredientsUseCase: RecommendByIngredientsUseCase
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
                    val updated = current.selectedIngredientIds.toMutableSet().apply {
                        if (contains(event.ingredientId)) remove(event.ingredientId)
                        else add(event.ingredientId)
                    }
                    current.copy(selectedIngredientIds = updated)
                }
            }
            is SmartMatchEvent.SelectAll -> {
                _state.update { it.copy(selectedIngredientIds = it.pantryItems.map { p -> p.ingredientId }.toSet()) }
            }
            is SmartMatchEvent.ClearSelection -> {
                _state.update { it.copy(selectedIngredientIds = emptySet()) }
            }
            is SmartMatchEvent.RefreshMatch -> matchByCurrentSelection()
        }
    }

    //首次进入：先拉冰箱列表，默认全选，再调用 recommendByPantry
    private fun loadPantryAndMatch() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getMyPantryUseCase().collect { result ->
                result.onSuccess { items ->
                    _state.update {
                        it.copy(
                            pantryItems = items,
                            selectedIngredientIds = items.map { p -> p.ingredientId }.toSet()
                        )
                    }
                    matchByPantry()
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "无法加载冰箱食材") }
                }
            }
        }
    }

    private fun matchByPantry() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getSmartRecommendationsUseCase().collect { result ->
                result.onSuccess { recipes ->
                    _state.update { it.copy(isLoading = false, recipes = recipes) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "智能匹配失败") }
                }
            }
        }
    }

    private fun matchByCurrentSelection() {
        val ids = _state.value.selectedIngredientIds.toList()
        if (ids.isEmpty()) {
            _state.update { it.copy(recipes = emptyList(), error = "请至少选择一种食材") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            recommendByIngredientsUseCase(ids).collect { result ->
                result.onSuccess { recipes ->
                    _state.update { it.copy(isLoading = false, recipes = recipes) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "智能匹配失败") }
                }
            }
        }
    }
}