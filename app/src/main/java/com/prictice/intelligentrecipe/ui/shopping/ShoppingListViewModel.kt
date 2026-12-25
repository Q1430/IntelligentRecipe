package com.prictice.intelligentrecipe.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.AddShoppingItemUseCase
import com.prictice.intelligentrecipe.domain.use_case.CheckoutShoppingToPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.ClearCheckedShoppingItemsUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeleteShoppingItemUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetShoppingListUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchIngredientsUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdateShoppingItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val getShoppingListUseCase: GetShoppingListUseCase,
    private val addShoppingItemUseCase: AddShoppingItemUseCase,
    private val updateShoppingItemUseCase: UpdateShoppingItemUseCase,
    private val deleteShoppingItemUseCase: DeleteShoppingItemUseCase,
    private val clearCheckedShoppingItemsUseCase: ClearCheckedShoppingItemsUseCase,
    private val checkoutShoppingToPantryUseCase: CheckoutShoppingToPantryUseCase,
    private val searchIngredientsUseCase: SearchIngredientsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ShoppingListState())
    val state: StateFlow<ShoppingListState> = _state.asStateFlow()

    init {
        loadList()
    }

    fun onEvent(event: ShoppingListEvent) {
        when (event) {
            is ShoppingListEvent.Refresh -> loadList()
            is ShoppingListEvent.ToggleChecked -> toggleChecked(event.itemId, event.isChecked)
            is ShoppingListEvent.DeleteItem -> deleteItem(event.itemId)
            is ShoppingListEvent.ClearChecked -> clearChecked()
            is ShoppingListEvent.OpenAddDialog -> {
                _state.update { it.copy(showAddDialog = true) }
                searchSuggestions("")
            }
            is ShoppingListEvent.DismissAddDialog -> _state.update { it.copy(showAddDialog = false) }
            is ShoppingListEvent.SearchIngredientSuggestions -> searchSuggestions(event.keyword)
            is ShoppingListEvent.AddItem -> addItem(event)
            is ShoppingListEvent.OpenCheckoutDialog -> _state.update { it.copy(showCheckoutDialog = true) }
            is ShoppingListEvent.DismissCheckoutDialog -> _state.update { it.copy(showCheckoutDialog = false) }
            is ShoppingListEvent.ConfirmCheckout -> checkoutToPantry(
                storageLocation = event.storageLocation,
                shelfLifeDays = event.shelfLifeDays,
                clearSkippedCustom = event.clearSkippedCustom
            )
            is ShoppingListEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun loadList() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getShoppingListUseCase().collect { result ->
                result.onSuccess { items ->
                    _state.update { it.copy(items = items, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "加载购物清单失败") }
                }
            }
        }
    }

    private fun searchSuggestions(keyword: String) {
        viewModelScope.launch {
            searchIngredientsUseCase(keyword.ifBlank { null }).collect { result ->
                result.onSuccess { list ->
                    _state.update { it.copy(ingredientSuggestions = list.take(12)) }
                }
            }
        }
    }

    private fun addItem(event: ShoppingListEvent.AddItem) {
        if (event.ingredientId == null && event.customName.isNullOrBlank()) {
            _state.update { it.copy(error = "请选择食材或输入自定义名称") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isOperating = true) }
            val result = addShoppingItemUseCase(
                ingredientId = event.ingredientId,
                customName = event.customName?.trim()?.ifBlank { null },
                quantity = event.quantity.trim().ifBlank { null },
                unit = event.unit.trim().ifBlank { null }
            )
            result.onSuccess {
                _state.update {
                    it.copy(
                        isOperating = false,
                        showAddDialog = false,
                        message = "已加入购物清单"
                    )
                }
                loadList()
            }.onFailure { e ->
                _state.update { it.copy(isOperating = false, error = e.message ?: "添加失败") }
            }
        }
    }

    private fun toggleChecked(itemId: Long, targetChecked: Boolean) {
        // 乐观更新
        _state.update { current ->
            current.copy(
                items = current.items.map {
                    if (it.id == itemId) it.copy(isChecked = targetChecked) else it
                }
            )
        }
        viewModelScope.launch {
            val result = updateShoppingItemUseCase(id = itemId, isChecked = targetChecked)
            result.onFailure { e ->
                _state.update { current ->
                    current.copy(
                        items = current.items.map {
                            if (it.id == itemId) it.copy(isChecked = !targetChecked) else it
                        },
                        error = e.message ?: "更新状态失败"
                    )
                }
            }
        }
    }

    private fun deleteItem(itemId: Long) {
        val backup = _state.value.items
        _state.update { it.copy(items = it.items.filterNot { item -> item.id == itemId }) }
        viewModelScope.launch {
            val result = deleteShoppingItemUseCase(itemId)
            result.onFailure { e ->
                _state.update { it.copy(items = backup, error = e.message ?: "删除失败") }
            }
        }
    }

    private fun clearChecked() {
        viewModelScope.launch {
            _state.update { it.copy(isOperating = true) }
            val result = clearCheckedShoppingItemsUseCase()
            result.onSuccess { count ->
                _state.update {
                    it.copy(isOperating = false, message = "已清空 $count 项已购记录")
                }
                loadList()
            }.onFailure { e ->
                _state.update { it.copy(isOperating = false, error = e.message ?: "清空失败") }
            }
        }
    }

    private fun checkoutToPantry(
        storageLocation: String,
        shelfLifeDays: Int?,
        clearSkippedCustom: Boolean
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isOperating = true) }
            val result = checkoutShoppingToPantryUseCase(
                defaultStorageLocation = storageLocation,
                defaultShelfLifeDays = shelfLifeDays,
                clearSkippedCustom = clearSkippedCustom
            )
            result.onSuccess { summary ->
                val tip = buildString {
                    append("结算完成：已入库冰箱 ${summary.addedToPantryCount} 项")
                    if (summary.skippedCustomCount > 0) {
                        if (clearSkippedCustom) {
                            append("，并清空自定义项 ${summary.skippedCustomCount} 项")
                        } else {
                            append("，保留自定义项 ${summary.skippedCustomCount} 项")
                        }
                    }
                }
                _state.update {
                    it.copy(
                        isOperating = false,
                        showCheckoutDialog = false,
                        message = tip
                    )
                }
                loadList()
            }.onFailure { e ->
                _state.update {
                    it.copy(isOperating = false, error = e.message ?: "入库失败，请稍后重试")
                }
            }
        }
    }
}
