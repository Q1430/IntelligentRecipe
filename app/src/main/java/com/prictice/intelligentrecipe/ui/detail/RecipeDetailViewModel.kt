package com.prictice.intelligentrecipe.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.AiAnalysisUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipeDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val getRecipeAiAnalysisUseCase: AiAnalysisUseCase
) :ViewModel(){

    private val _state = MutableStateFlow(RecipeDetailState())
    val state: StateFlow<RecipeDetailState> = _state.asStateFlow()

    init {
        //从navigation路由中获取recipeId
        val recipeId = savedStateHandle.get<String>("recipeId")
        recipeId?.toLongOrNull()?.let { id ->
            loadRecipeDetail(id)
        }
    }

    fun onEvent(event: RecipeDetailEvent){
        when(event){
            is RecipeDetailEvent.ToggleFavorite ->{
                _state.update { it.copy(isFavorite = !it.isFavorite) }
            }
            // 返回、开始烹饪等事件通常交给 UI 层的回调处理，不需要改变内部 State
            else ->{}
        }
    }


    private fun loadRecipeDetail(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                val aiAnalysisResult = async { getRecipeAiAnalysisUseCase(id) }
                //使用async并发拉取Recipe和AiAnalyze
                val recipeResult = async{ getRecipeDetailUseCase(id)}


                //收集结果
                aiAnalysisResult.await().collect{ aiAnalysisRes ->
                    aiAnalysisRes.onSuccess { aiAnalysis ->
                        _state.update { it.copy(aiAnalysis = aiAnalysis, isLoading = false) }
                    }.onFailure {
                        _state.update { it.copy(isLoading = false, error = "加载失败") }
                    }
                }

                recipeResult.await().collect{ recipeRes ->
                    recipeRes.onSuccess { recipe ->
                        _state.update { it.copy(recipe = recipe, isLoading = false) }
                    }.onFailure {
                        _state.update { it.copy(isLoading = false, error = "加载失败") }
                    }
                }
            }catch (e:Exception){
                _state.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }
}