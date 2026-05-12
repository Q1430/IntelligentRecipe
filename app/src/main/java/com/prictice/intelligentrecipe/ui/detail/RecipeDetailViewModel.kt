package com.prictice.intelligentrecipe.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.AiAnalysisUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetFavoritesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipeDetailUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFavoriteUseCase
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
    private val getRecipeAiAnalysisUseCase: AiAnalysisUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
) :ViewModel(){

    private val _state = MutableStateFlow(RecipeDetailState())
    val state: StateFlow<RecipeDetailState> = _state.asStateFlow()

    private var recipeId: Long? = null

    init {
        //从navigation路由中获取recipeId
        val id = savedStateHandle.get<String>("recipeId")?.toLongOrNull()
        if (id != null) {
            recipeId = id
            loadRecipeDetail(id)
            loadFavoriteStatu(id)
        }
    }



    fun onEvent(event: RecipeDetailEvent){
        when(event){
            is RecipeDetailEvent.ToggleFavorite ->toggleFavorite()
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
    //加载收藏状态
    private fun loadFavoriteStatu(id: Long) {
        viewModelScope.launch {
            getFavoritesUseCase().collect { res ->
                res.onSuccess { favorites ->
                    val isFavorite = favorites.map { it.id }.toSet().contains(id)
                    _state.update { it.copy(isFavorite = isFavorite) }
                }.onFailure {
                    // 失败静默，保持默认 false
                }
            }
        }
    }
    private fun toggleFavorite(){
        val id = recipeId ?: return
        val currentFavoriteState = _state.value.isFavorite
        //乐观更新状态
        _state.update { it.copy(isFavorite = !currentFavoriteState) }

        viewModelScope.launch {
            toggleFavoriteUseCase(id).collect{res ->
                res.onFailure { e ->
                    _state.update { it.copy(
                        isFavorite = currentFavoriteState,
                        error = e.message?:"收藏失败，请检查网络"
                    ) }
                    //成功不做处理
                }
            }
        }
    }

}