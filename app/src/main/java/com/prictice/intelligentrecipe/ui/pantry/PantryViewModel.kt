package com.prictice.intelligentrecipe.ui.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.ClearExpiredPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetExpiringPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.RemoveFromPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdatePantryItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PantryViewModel @Inject constructor(
    private val getMyPantryUseCase: GetMyPantryUseCase,
    private val getExpiringPantryUseCase: GetExpiringPantryUseCase,
    private val updatePantryItemUseCase: UpdatePantryItemUseCase,
    private val clearExpiredPantryUseCase: ClearExpiredPantryUseCase,
    private val removeFromPantryUseCase: RemoveFromPantryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PantryState())
    val state: StateFlow<PantryState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun onEvent(event: PantryEvent) {
        when (event) {
            is PantryEvent.LocationSelected -> {
                _state.update { it.copy(selectedLocation = event.location) }
                loadPantryItems(event.location.apiValue)
            }
            is PantryEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
            }
            is PantryEvent.ToggleSearchBar -> {
                _state.update {
                    it.copy(
                        isSearchBarVisible = !it.isSearchBarVisible,
                        searchQuery = if (it.isSearchBarVisible) "" else it.searchQuery
                    )
                }
            }
            is PantryEvent.DeleteItem -> deleteItem(event.id)
            is PantryEvent.OpenEditDialog -> _state.update { it.copy(editingItem = event.item) }
            is PantryEvent.DismissEditDialog -> _state.update { it.copy(editingItem = null) }
            is PantryEvent.SaveItemEdit -> saveEdit(event)
            is PantryEvent.ClearExpired -> clearExpired()
            is PantryEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
            is PantryEvent.Refresh -> refresh()
        }
    }

    fun refresh() {
        loadPantryItems(_state.value.selectedLocation.apiValue)
        loadExpiringItems()
    }

    private fun loadPantryItems(storageLocation: String?) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getMyPantryUseCase(storageLocation).collect { result ->
                result.onSuccess { items ->
                    _state.update { it.copy(items = items, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "加载冰箱失败") }
                }
            }
        }
    }

    private fun loadExpiringItems() {
        viewModelScope.launch {
            getExpiringPantryUseCase(days = 3).collect { result ->
                result.onSuccess { expiring ->
                    _state.update { it.copy(expiringItems = expiring) }
                }
            }
        }
    }

    private fun saveEdit(event: PantryEvent.SaveItemEdit) {
        if (event.quantity.isBlank()) {
            _state.update { it.copy(error = "数量不能为空") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isOperating = true, error = null) }
            val result = updatePantryItemUseCase(
                id = event.id,
                quantity = event.quantity.trim(),
                unit = event.unit.trim().ifBlank { null },
                storageLocation = event.storageLocation,
                expiration = event.expiration.trim().ifBlank { null }
            )
            result.onSuccess {
                _state.update {
                    it.copy(
                        isOperating = false,
                        editingItem = null,
                        message = "冰箱库存已更新"
                    )
                }
                refresh()
            }.onFailure { e ->
                _state.update {
                    it.copy(isOperating = false, error = e.message ?: "更新失败")
                }
            }
        }
    }

    private fun clearExpired() {
        viewModelScope.launch {
            _state.update { it.copy(isOperating = true, error = null) }
            val result = clearExpiredPantryUseCase()
            result.onSuccess { count ->
                _state.update {
                    it.copy(
                        isOperating = false,
                        message = if (count > 0) "已清理 $count 项过期食材" else "没有需要清理的过期食材"
                    )
                }
                refresh()
            }.onFailure { e ->
                _state.update {
                    it.copy(isOperating = false, error = e.message ?: "清理失败")
                }
            }
        }
    }

    private fun deleteItem(pantryId: Long) {
        viewModelScope.launch {
            val result = removeFromPantryUseCase(pantryId)
            result.onSuccess {
                _state.update { it.copy(message = "已从冰箱移除") }
                refresh()
            }.onFailure { e ->
                _state.update { it.copy(error = e.message ?: "删除失败") }
            }
        }
    }
}
