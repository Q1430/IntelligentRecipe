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
            }
            is PantryEvent.SearchQueryChanged ->{
                _state.update { it.copy(searchQuery = event.query) }
            }
            is PantryEvent.ToggleSearchBar ->{
                _state.update {
                    it.copy(
                        isSearchBarVisible = !it.isSearchBarVisible,
                        //收起搜索时清空关键词
                        searchQuery = if (it.isSearchBarVisible) "" else it.searchQuery
                    )
                }
            }
            is PantryEvent.DeleteItem ->{ deleteItem(event.id) }
            // AddItemClicked 和 SmartMatchClicked 通常交给 UI 层处理页面跳转
            else ->{}
        }
    }

    //刷新冰箱列表（添加食材成功后从其他页面回来时调用）
    fun refresh() {
        loadPantryItems()
    }

    private fun deleteItem(pantryId: Long) {
        viewModelScope.launch {
            //注意：传入后端的是冰箱记录的主键ID，而不是食材字典ID
            val result = removeFromPantryUseCase(pantryId)
            if (result.isSuccess) {
                //删除成功后，刷新列表
                loadPantryItems()
            } else {
                _state.update { it.copy(error = "删除失败") }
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