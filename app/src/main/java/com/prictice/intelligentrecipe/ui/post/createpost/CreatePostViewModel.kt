package com.prictice.intelligentrecipe.ui.post.createpost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.CreatePostUseCase
import com.prictice.intelligentrecipe.domain.use_case.FileUploadUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
class CreatePostViewModel @Inject constructor(
    private val createPostUseCase: CreatePostUseCase,
    private val fileUploadUseCase: FileUploadUseCase,
    private val getRecipesUseCase: GetRecipesUseCase,
    private val searchRecipesUseCase: SearchRecipesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CreatePostState())
    val state: StateFlow<CreatePostState> = _state.asStateFlow()

    fun onEvent(event: CreatePostEvent) {
        when (event) {
            is CreatePostEvent.TitleChanged -> {
                _state.update { it.copy(title = event.title, error = null) }
            }
            is CreatePostEvent.ContentChanged -> {
                _state.update { it.copy(content = event.content, error = null) }
            }
            is CreatePostEvent.Submit -> {
                submitPost()
            }
            //图片
            is CreatePostEvent.ImagesSelected -> {
                val merged = (_state.value.selectedImageUris + event.uris)
                    .distinct()
                    .take(9)
                _state.update { it.copy(selectedImageUris = merged) }
            }
            is CreatePostEvent.ImageRemoved -> _state.update {
                it.copy(selectedImageUris = it.selectedImageUris.filter { uri -> uri != event.uri })
            }
            //关联食谱
             is CreatePostEvent.ShowRecipePicker -> {
                _state.update { it.copy(showRecipePickerDialog = true, recipeSearchQuery = "") }
                setupSearchPipeline()
            }
            is CreatePostEvent.ClearRelatedRecipe -> {
                _state.update { it.copy(relatedRecipeId = null, relatedRecipeName = null) }
            }

            is CreatePostEvent.RecipeSearchQueryChanged -> {
                _state.update { it.copy(recipeSearchQuery = it.recipeSearchQuery ) }
            }
            is CreatePostEvent.RecipeSelected -> {
                _state.update {
                    it.copy(
                        relatedRecipeId = event.recipeId,
                        relatedRecipeName = event.recipeName,
                        showRecipePickerDialog = false
                    )
                }
            }

            is CreatePostEvent.DismissRecipePicker -> {
                _state.update { it.copy(showRecipePickerDialog = false) }
            }
        }
    }

    //关联食谱搜索防抖
    private fun setupSearchPipeline() {
        _state.map { it.showRecipePickerDialog to it.recipeSearchQuery}
            .distinctUntilChanged()
            .debounce{(showRecipePickerDialog,recipeSearchQuery) ->
                if (showRecipePickerDialog && recipeSearchQuery.isNotBlank()) 300L else 0L
            }
            .flatMapLatest { (showRecipePickerDialog,recipeSearchQuery) ->
                _state.update { it.copy(isLoading = true, error = null) }
                if (showRecipePickerDialog && recipeSearchQuery.isNotBlank()){
                    searchRecipesUseCase(recipeSearchQuery)
                }else{
                    getRecipesUseCase(page = 1, size = 10)//默认拉取的菜谱TODO("后边考虑换成按热度来提供")
                }
            }
            .onEach { result ->
                result.onSuccess { recipes  ->
                    _state.update { it.copy(isLoading = false, availableRecipes = recipes) }
                }.onFailure { e->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "网络繁忙，请稍后再试")
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun submitPost() {
        val title = _state.value.title.trim()
        val content = _state.value.content.trim()
        val relatedRecipeId = _state.value.relatedRecipeId

        if (title.isEmpty()) {
            _state.update { it.copy(error = "标题不能为空") }
            return
        }
        if (content.isEmpty()) {
            _state.update { it.copy(error = "内容不能为空") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            //并发上传所有已选图片，拿到URL列表
            val results = _state.value.selectedImageUris
                .map { uri -> async { fileUploadUseCase(uri) } }
                .awaitAll()
//            //任意一张失败就终止整个发布
//            if (results.any { it.isFailure }) {
//                _state.update { it.copy(isLoading = false, error = "图片上传失败，请重试") }
//                return@launch
//            }
            val failureResult = results.firstOrNull(){it.isFailure}
            if (failureResult!=null){
                //获取失败原因
                val errorMsg = failureResult.exceptionOrNull()?.message?:"未知错误"
                //第几张图片失败
                val failIndex = results.indexOf(failureResult)+1
                //显示具体错误
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "第 $failIndex 张图片上传失败：$errorMsg"
                    )
                }
                return@launch
            }
            //显示具体错误信息
            val imageUrls = results.mapNotNull { it.getOrNull() }
            // 携带图片 URL 创建帖子


            val result = createPostUseCase(
                title = title,
                content = content,
                imageUrls = imageUrls,
                relatedRecipeId = relatedRecipeId
            )

            result.onSuccess {
                _state.update { it.copy(isLoading = false, isSuccess = true, successMessage = "发布成功！") }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "发布失败，请检查网络") }
            }
        }
    }
}
