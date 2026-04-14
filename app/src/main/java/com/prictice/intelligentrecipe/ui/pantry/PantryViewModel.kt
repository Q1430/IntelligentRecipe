package com.prictice.intelligentrecipe.ui.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.AddToPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.RemoveFromPantryUseCase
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
    private val removeFromPantryUseCase: RemoveFromPantryUseCase,
    private val addToPantryUseCase: AddToPantryUseCase,
//    private val
) :ViewModel(){

    private val _state = MutableStateFlow(PantryState())
    val state:StateFlow<PantryState> = _state.asStateFlow()

    init {
        loadPantryItems()
    }

    fun onEvent(event: PantryEvent){
        when(event){
            is PantryEvent.CategorySelected ->{
                _state.update { it.copy(selectedCategory = event.category) }
                // 本地过滤：如果选择了非"全部"，可以在 UI 层做 list.filter
            }
            is PantryEvent.DeleteItem ->{deleteItem(event.ingredientId.toString())}
            // AddItemClicked 和 SmartMatchClicked 通常交给 UI 层处理页面跳转
            else ->{}
        }
    }

    private fun deleteItem(ingredientId: String) {
        viewModelScope.launch {
            // 将 String 类型的 ID 转回 Long 传给 UseCase
            ingredientId.toLongOrNull()?.let { id ->
                val result = removeFromPantryUseCase(id)
                if (result.isSuccess) {
                    // 删除成功后，刷新列表
                    loadPantryItems()
                } else {
                    _state.update { it.copy(error = "删除失败") }
                }
            }
        }
    }

    private fun loadPantryItems() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getMyPantryUseCase().collect { result ->
                result.onSuccess { items ->
                    _state.update { it.copy(items = items, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }
}