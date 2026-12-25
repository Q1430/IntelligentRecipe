package com.prictice.intelligentrecipe.ui.post.createpost

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.UploadCategory
import com.prictice.intelligentrecipe.domain.use_case.CreatePostUseCase
import com.prictice.intelligentrecipe.domain.use_case.FileUploadUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPostByIdUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdatePostUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePostViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createPostUseCase: CreatePostUseCase,
    private val updatePostUseCase: UpdatePostUseCase,
    private val getPostByIdUseCase: GetPostByIdUseCase,
    private val fileUploadUseCase: FileUploadUseCase,
    private val getRecipesUseCase: GetRecipesUseCase,
    private val searchRecipesUseCase: SearchRecipesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CreatePostState())
    val state: StateFlow<CreatePostState> = _state.asStateFlow()

    init {
        val editPostId = savedStateHandle.get<String>("editPostId")?.toLongOrNull()
        val preRecipeId = savedStateHandle.get<String>("recipeId")?.toLongOrNull()
        val preRecipeTitle = savedStateHandle.get<String>("recipeTitle")

        if (editPostId != null && editPostId > 0L) {
            _state.update { it.copy(editingPostId = editPostId) }
            loadPostForEdit(editPostId)
        } else if (preRecipeId != null && preRecipeId > 0L) {
            _state.update {
                it.copy(
                    relatedRecipeId = preRecipeId,
                    relatedRecipeName = preRecipeTitle ?: "关联菜谱 #$preRecipeId"
                )
            }
        }
        setupRecipePickerPipeline()
    }

    private fun loadPostForEdit(postId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getPostByIdUseCase(postId).collect { res ->
                res.onSuccess { post ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            title = post.title,
                            content = post.content,
                            existingImageUrls = post.imageUrls,
                            relatedRecipeId = post.relatedRecipeId,
                            relatedRecipeName = post.relatedRecipeTitle
                                ?: post.relatedRecipeId?.let { id -> "关联菜谱 #$id" }
                        )
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "加载动态失败") }
                }
            }
        }
    }

    fun onEvent(event: CreatePostEvent) {
        when (event) {
            is CreatePostEvent.TitleChanged -> _state.update { it.copy(title = event.title, error = null) }
            is CreatePostEvent.ContentChanged -> _state.update { it.copy(content = event.content, error = null) }
            is CreatePostEvent.Submit -> submitPost()
            is CreatePostEvent.ImagesSelected -> {
                val maxNew = (9 - _state.value.existingImageUrls.size).coerceAtLeast(0)
                val merged = (_state.value.selectedImageUris + event.uris).distinct().take(maxNew)
                _state.update { it.copy(selectedImageUris = merged) }
            }
            is CreatePostEvent.ImageRemoved -> _state.update {
                it.copy(selectedImageUris = it.selectedImageUris.filter { uri -> uri != event.uri })
            }
            is CreatePostEvent.ExistingImageRemoved -> _state.update {
                it.copy(existingImageUrls = it.existingImageUrls.filter { url -> url != event.url })
            }
            is CreatePostEvent.ShowRecipePicker -> {
                _state.update { it.copy(showRecipePickerDialog = true, recipeSearchQuery = "") }
            }
            is CreatePostEvent.ClearRelatedRecipe -> {
                _state.update { it.copy(relatedRecipeId = null, relatedRecipeName = null) }
            }
            is CreatePostEvent.RecipeSearchQueryChanged -> {
                _state.update { it.copy(recipeSearchQuery = event.query) }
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

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun setupRecipePickerPipeline() {
        _state.map { it.showRecipePickerDialog to it.recipeSearchQuery }
            .distinctUntilChanged()
            .filter { (showDialog, _) -> showDialog }
            .debounce { (_, query) -> if (query.isNotBlank()) 300L else 0L }
            .flatMapLatest { (_, recipeSearchQuery) ->
                _state.update { it.copy(isLoadingRecipes = true, error = null) }
                if (recipeSearchQuery.isNotBlank()) {
                    searchRecipesUseCase(recipeSearchQuery)
                } else {
                    getRecipesUseCase(page = 1, size = 10)
                }
            }
            .onEach { result ->
                result.onSuccess { paged ->
                    _state.update { it.copy(isLoadingRecipes = false, availableRecipes = paged.items) }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isLoadingRecipes = false, error = e.message ?: "网络繁忙，请稍后再试")
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun submitPost() {
        val s = _state.value
        val title = s.title.trim()
        val content = s.content.trim()
        val relatedRecipeId = s.relatedRecipeId

        if (title.isEmpty()) {
            _state.update { it.copy(error = "标题不能为空") }
            return
        }
        if (title.length > 100) {
            _state.update { it.copy(error = "标题不能超过 100 个字符") }
            return
        }
        if (content.isEmpty()) {
            _state.update { it.copy(error = "内容不能为空") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val results = s.selectedImageUris
                .map { uri -> async { fileUploadUseCase(uri, UploadCategory.POST) } }
                .awaitAll()

            val failureResult = results.firstOrNull { it.isFailure }
            if (failureResult != null) {
                val errorMsg = failureResult.exceptionOrNull()?.message ?: "未知错误"
                val failIndex = results.indexOf(failureResult) + 1
                _state.update {
                    it.copy(isLoading = false, error = "第 $failIndex 张图片上传失败：$errorMsg")
                }
                return@launch
            }

            val uploadedUrls = results.mapNotNull { it.getOrNull() }
            val finalImages = (s.existingImageUrls + uploadedUrls).take(9)

            val editId = s.editingPostId
            val result = if (editId != null) {
                updatePostUseCase(
                    postId = editId,
                    title = title,
                    content = content,
                    relatedRecipeId = relatedRecipeId,
                    imageUrls = finalImages
                )
            } else {
                createPostUseCase(
                    title = title,
                    content = content,
                    imageUrls = finalImages,
                    relatedRecipeId = relatedRecipeId
                )
            }

            result.onSuccess {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true,
                        successMessage = if (editId != null) "动态更新成功！" else "发布成功！"
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "提交失败，请检查网络") }
            }
        }
    }
}
