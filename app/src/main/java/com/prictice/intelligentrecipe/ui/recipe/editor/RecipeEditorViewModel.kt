package com.prictice.intelligentrecipe.ui.recipe.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.RecipeIngredientParam
import com.prictice.intelligentrecipe.domain.model.RecipeStepParam
import com.prictice.intelligentrecipe.domain.model.RecipeUpsertParam
import com.prictice.intelligentrecipe.domain.model.UploadCategory
import com.prictice.intelligentrecipe.domain.use_case.CheckIsAdminUseCase
import com.prictice.intelligentrecipe.domain.use_case.CreateRecipeUseCase
import com.prictice.intelligentrecipe.domain.use_case.FileUploadUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipeDetailUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchIngredientsUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdateRecipeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val createRecipeUseCase: CreateRecipeUseCase,
    private val updateRecipeUseCase: UpdateRecipeUseCase,
    private val fileUploadUseCase: FileUploadUseCase,
    private val searchIngredientsUseCase: SearchIngredientsUseCase,
    private val checkIsAdminUseCase: CheckIsAdminUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeEditorState())
    val state: StateFlow<RecipeEditorState> = _state.asStateFlow()

    init {
        val editId = savedStateHandle.get<String>("recipeId")?.toLongOrNull()
        if (editId != null && editId > 0L) {
            _state.update { it.copy(editingRecipeId = editId) }
            loadExistingRecipe(editId)
        }
    }

    fun onEvent(event: RecipeEditorEvent) {
        when (event) {
            is RecipeEditorEvent.TitleChanged -> _state.update { it.copy(title = event.value, error = null) }
            is RecipeEditorEvent.DescriptionChanged -> _state.update { it.copy(description = event.value) }
            is RecipeEditorEvent.CoverSelected -> _state.update { it.copy(localCoverUri = event.uri) }
            is RecipeEditorEvent.DifficultyChanged -> _state.update { it.copy(difficulty = event.value) }
            is RecipeEditorEvent.CookingTimeChanged -> _state.update { it.copy(cookingTime = event.value.filter { ch -> ch.isDigit() }) }
            is RecipeEditorEvent.ServingsChanged -> _state.update { it.copy(servings = event.value.filter { ch -> ch.isDigit() }) }
            is RecipeEditorEvent.CategoryChanged -> _state.update { it.copy(category = event.value) }
            is RecipeEditorEvent.AreaChanged -> _state.update { it.copy(area = event.value) }
            is RecipeEditorEvent.OpenIngredientPicker -> {
                _state.update { it.copy(showIngredientPicker = true) }
                searchIngredients("")
            }
            is RecipeEditorEvent.DismissIngredientPicker -> _state.update { it.copy(showIngredientPicker = false) }
            is RecipeEditorEvent.SearchIngredient -> searchIngredients(event.keyword)
            is RecipeEditorEvent.AddIngredient -> {
                _state.update {
                    it.copy(
                        ingredients = it.ingredients + RecipeIngredientDraft(
                            ingredientId = event.ingredient.id,
                            name = event.ingredient.name,
                            amount = event.amount.ifBlank { "适量" },
                            note = event.note
                        ),
                        showIngredientPicker = false
                    )
                }
            }
            is RecipeEditorEvent.RemoveIngredient -> {
                _state.update {
                    it.copy(ingredients = it.ingredients.filterIndexed { idx, _ -> idx != event.index })
                }
            }
            is RecipeEditorEvent.AddStep -> {
                if (_state.value.steps.size < 50) {
                    _state.update { it.copy(steps = it.steps + RecipeStepDraft()) }
                }
            }
            is RecipeEditorEvent.RemoveStep -> {
                _state.update { current ->
                    val updated = current.steps.filterIndexed { idx, _ -> idx != event.index }
                    current.copy(steps = updated.ifEmpty { listOf(RecipeStepDraft()) })
                }
            }
            is RecipeEditorEvent.StepContentChanged -> {
                _state.update { current ->
                    current.copy(
                        steps = current.steps.mapIndexed { idx, step ->
                            if (idx == event.index) step.copy(content = event.content) else step
                        }
                    )
                }
            }
            is RecipeEditorEvent.StepImageSelected -> {
                _state.update { current ->
                    current.copy(
                        steps = current.steps.mapIndexed { idx, step ->
                            if (idx == event.index) step.copy(localImageUri = event.uri) else step
                        }
                    )
                }
            }
            is RecipeEditorEvent.Submit -> submit(event.status)
            is RecipeEditorEvent.DismissError -> _state.update { it.copy(error = null) }
        }
    }

    private fun loadExistingRecipe(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val isAdmin = runCatching { checkIsAdminUseCase() }.getOrDefault(false)
            getRecipeDetailUseCase(id).collect { res ->
                res.onSuccess { recipe ->
                    val loadedIngredients = recipe.ingredients.mapNotNull { ing ->
                        val ingId = ing.ingredientId ?: return@mapNotNull null
                        RecipeIngredientDraft(
                            ingredientId = ingId,
                            name = ing.name,
                            amount = ing.amount,
                            note = ing.note
                        )
                    }
                    val loadedSteps = recipe.stepDetails.map {
                        RecipeStepDraft(content = it.content, imageUrl = it.imageUrl)
                    }.ifEmpty {
                        recipe.instructions.map { RecipeStepDraft(content = it) }
                    }.ifEmpty {
                        listOf(RecipeStepDraft())
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            originalStatus = recipe.status,
                            isAdmin = isAdmin,
                            title = recipe.title,
                            description = recipe.description,
                            coverImageUrl = recipe.coverImageUrl,
                            difficulty = recipe.difficulty,
                            cookingTime = recipe.cookingTime.coerceAtLeast(1).toString(),
                            servings = recipe.servings.coerceAtLeast(1).toString(),
                            category = recipe.category,
                            area = if (recipe.area == "未知") "" else recipe.area,
                            ingredients = loadedIngredients,
                            steps = loadedSteps
                        )
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "加载菜谱失败") }
                }
            }
        }
    }

    private fun searchIngredients(keyword: String) {
        viewModelScope.launch {
            searchIngredientsUseCase(keyword.ifBlank { null }).collect { res ->
                res.onSuccess { list ->
                    _state.update { it.copy(ingredientSuggestions = list.take(20)) }
                }
            }
        }
    }

    private fun submit(status: String) {
        val s = _state.value
        if (s.isRejectedForNonAdmin && status.equals("PUBLISHED", ignoreCase = true)) {
            _state.update {
                it.copy(error = "该菜谱已被管理员下架，仅可修改后保存为草稿并联系管理员重新审核")
            }
            return
        }
        val title = s.title.trim()
        if (title.isEmpty() || title.length > 200) {
            _state.update { it.copy(error = "请输入菜谱标题（1~200 字符）") }
            return
        }
        val cookingTime = s.cookingTime.toIntOrNull()?.coerceIn(1, 1440) ?: 30
        val servings = s.servings.toIntOrNull()?.coerceIn(1, 50) ?: 2
        val validSteps = s.steps.filter { it.content.isNotBlank() }

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }

            // 1. 若选择了新的本地封面图，先上传换取安全 URL
            val resolvedCoverUrl: String? = if (s.localCoverUri != null) {
                val upload = fileUploadUseCase(s.localCoverUri, UploadCategory.RECIPE)
                val url = upload.getOrNull()
                if (url == null) {
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            error = "封面图上传失败：${upload.exceptionOrNull()?.message ?: "请重试"}"
                        )
                    }
                    return@launch
                }
                url
            } else {
                s.coverImageUrl.ifBlank { null }
            }

            // 2. 上传有新图的步骤配图
            val resolvedSteps = mutableListOf<RecipeStepParam>()
            for ((idx, step) in validSteps.withIndex()) {
                val stepImgUrl = if (step.localImageUri != null) {
                    val upload = fileUploadUseCase(step.localImageUri, UploadCategory.RECIPE)
                    val url = upload.getOrNull()
                    if (url == null) {
                        _state.update {
                            it.copy(
                                isSubmitting = false,
                                error = "第 ${idx + 1} 步图片上传失败：${upload.exceptionOrNull()?.message ?: "请重试"}"
                            )
                        }
                        return@launch
                    }
                    url
                } else {
                    step.imageUrl
                }
                resolvedSteps.add(
                    RecipeStepParam(
                        stepOrder = idx + 1,
                        content = step.content.trim(),
                        imageUrl = stepImgUrl
                    )
                )
            }

            val param = RecipeUpsertParam(
                title = title,
                description = s.description.trim().ifBlank { null },
                coverImageUrl = resolvedCoverUrl,
                difficulty = s.difficulty,
                cookingTime = cookingTime,
                servings = servings,
                category = s.category.trim().ifBlank { null },
                area = s.area.trim().ifBlank { null },
                status = status,
                ingredients = s.ingredients.map {
                    RecipeIngredientParam(
                        ingredientId = it.ingredientId,
                        amount = it.amount,
                        note = it.note
                    )
                },
                steps = resolvedSteps
            )

            val editId = s.editingRecipeId
            val result: Result<Any> = if (editId != null) {
                updateRecipeUseCase(editId, param)
            } else {
                createRecipeUseCase(param)
            }

            result.onSuccess {
                val msg = when {
                    status == "DRAFT" -> "已保存为草稿"
                    editId != null -> "菜谱已更新"
                    else -> "菜谱发布成功！"
                }
                _state.update { it.copy(isSubmitting = false, isSaved = true, savedMessage = msg) }
            }.onFailure { e ->
                _state.update {
                    it.copy(isSubmitting = false, error = e.message ?: "保存菜谱失败，请重试")
                }
            }
        }
    }
}
