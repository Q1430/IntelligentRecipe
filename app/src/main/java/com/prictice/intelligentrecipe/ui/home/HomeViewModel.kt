package com.prictice.intelligentrecipe.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
):ViewModel(){

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        //页面一创建就拉取菜谱
        loadRecipes()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.CategorySelected -> {
                _state.update { it.copy(selectedCategory = event.category) }
                // 实际项目中这里可以根据分类重新过滤列表
            }
            is HomeEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
            }
            is HomeEvent.RefreshRecipes -> {
                loadRecipes()
            }
            is HomeEvent.ToggleFavorite -> {
                toggleFavorite(event.recipeId)
            }
        }
    }

    //收藏逻辑，还没写
    private fun toggleFavorite(recipeId: Long) {
        _state.update { currentState ->
            currentState.copy()
        }

    }

    private fun loadRecipes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            //默认拉去第一页十条数据
            getRecipesUseCase(page = 1,size=10).collect{result ->
                result.onSuccess { recipes ->
                    _state.update {
                        it.copy(recipes=recipes, isLoading = false)
                    }
                }.onFailure { exception ->
                    _state.update {
                        it.copy(isLoading = false, error = exception.message ?: "获取菜谱失败")
                    }
                }
            }
        }
    }
}