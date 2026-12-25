package com.prictice.intelligentrecipe.ui.pantry.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.AddToPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetAllIngredientsUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchIngredientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddIngredientViewModel @Inject constructor(
    private val searchIngredientsUseCase: SearchIngredientsUseCase,
    private val getAllIngredientsUseCase: GetAllIngredientsUseCase,
    private val addToPantryUseCase: AddToPantryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AddIngredientState())
    val state: StateFlow<AddIngredientState> = _state.asStateFlow()

    init {
        setupSearchPipeline()
    }

    fun onEvent(event: AddIngredientEvent) {
        when (event) {
            is AddIngredientEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
            }
            is AddIngredientEvent.IngredientSelected -> {
                _state.update { it.copy(selectedIngredient = event.ingredient, error = null) }
            }
            is AddIngredientEvent.QuantityChanged -> {
                _state.update { it.copy(quantity = event.quantity, error = null) }
            }
            is AddIngredientEvent.UnitChanged -> {
                _state.update { it.copy(unit = event.unit) }
            }
            is AddIngredientEvent.StorageLocationChanged -> {
                _state.update { it.copy(storageLocation = event.location) }
            }
            is AddIngredientEvent.ExpireDateChanged -> {
                _state.update { it.copy(expireDate = event.date) }
            }
            is AddIngredientEvent.ClearSelection -> {
                _state.update {
                    it.copy(
                        selectedIngredient = null,
                        quantity = "",
                        unit = "",
                        storageLocation = "FRIDGE",
                        expireDate = ""
                    )
                }
            }
            is AddIngredientEvent.Submit -> submit()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun setupSearchPipeline() {
        _state.map { it.searchQuery }
            .distinctUntilChanged()
            .debounce { query -> if (query.isNotEmpty()) 300L else 0L }
            .flatMapLatest { query ->
                _state.update { it.copy(isLoading = true, error = null) }
                if (query.isBlank()) {
                    getAllIngredientsUseCase()
                } else {
                    searchIngredientsUseCase(query.trim())
                }
            }
            .onEach { result ->
                result.onSuccess { ingredients ->
                    _state.update { it.copy(isLoading = false, ingredients = ingredients) }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "搜索食材失败")
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun submit() {
        val current = _state.value
        val ingredient = current.selectedIngredient ?: run {
            _state.update { it.copy(error = "请先选择一种食材") }
            return
        }
        if (current.quantity.isBlank()) {
            _state.update { it.copy(error = "请填写数量") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            val result = addToPantryUseCase(
                ingredientId = ingredient.id,
                quantity = current.quantity.trim(),
                expiration = current.expireDate.trim(),
                unit = current.unit.trim().ifBlank { null },
                storageLocation = current.storageLocation
            )
            result.onSuccess {
                _state.update { it.copy(isSubmitting = false, submitSuccess = true) }
            }.onFailure { e ->
                _state.update {
                    it.copy(isSubmitting = false, error = e.message ?: "添加失败，请稍后重试")
                }
            }
        }
    }
}
