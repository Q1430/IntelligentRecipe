package com.prictice.intelligentrecipe.ui.ai

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.GenerateRecipeParam
import com.prictice.intelligentrecipe.domain.model.PantryBatchItem
import com.prictice.intelligentrecipe.domain.use_case.BatchAddToPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.EstimateMealUseCase
import com.prictice.intelligentrecipe.domain.use_case.GenerateAiRecipeUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyAiUsageUseCase
import com.prictice.intelligentrecipe.domain.use_case.ScanIngredientsUseCase
import com.prictice.intelligentrecipe.domain.use_case.SubstituteIngredientUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiKitchenViewModel @Inject constructor(
    private val scanIngredientsUseCase: ScanIngredientsUseCase,
    private val batchAddToPantryUseCase: BatchAddToPantryUseCase,
    private val estimateMealUseCase: EstimateMealUseCase,
    private val generateAiRecipeUseCase: GenerateAiRecipeUseCase,
    private val substituteIngredientUseCase: SubstituteIngredientUseCase,
    private val getMyAiUsageUseCase: GetMyAiUsageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AiKitchenState())
    val state: StateFlow<AiKitchenState> = _state.asStateFlow()

    fun onEvent(event: AiKitchenEvent) {
        when (event) {
            is AiKitchenEvent.TabSelected -> {
                _state.update { it.copy(selectedTab = event.tab) }
                if (event.tab == AiKitchenTab.USAGE && _state.value.usageSummary == null) {
                    loadUsage()
                }
            }
            is AiKitchenEvent.ScanImagePicked -> scanImage(event.uri)
            is AiKitchenEvent.ToggleScannedItem -> {
                _state.update { s ->
                    s.copy(
                        scannedDrafts = s.scannedDrafts.mapIndexed { idx, draft ->
                            if (idx == event.index && draft.item.matchedIngredientId != null) {
                                draft.copy(isSelected = !draft.isSelected)
                            } else {
                                draft
                            }
                        }
                    )
                }
            }
            is AiKitchenEvent.UpdateScannedLocation -> {
                _state.update { s ->
                    s.copy(
                        scannedDrafts = s.scannedDrafts.mapIndexed { idx, draft ->
                            if (idx == event.index) draft.copy(storageLocation = event.location) else draft
                        }
                    )
                }
            }
            is AiKitchenEvent.BatchSaveToPantry -> batchSaveToPantry()
            is AiKitchenEvent.MealImagePicked -> estimateMeal(event.uri)
            is AiKitchenEvent.ToggleUsePantry -> _state.update { it.copy(usePantry = event.enabled) }
            is AiKitchenEvent.ExtraIngredientsChanged -> _state.update { it.copy(extraIngredientsInput = event.value) }
            is AiKitchenEvent.MaxCookingTimeSelected -> _state.update { it.copy(maxCookingTime = event.minutes) }
            is AiKitchenEvent.CuisineChanged -> _state.update { it.copy(cuisine = event.value) }
            is AiKitchenEvent.TastePreferenceChanged -> _state.update { it.copy(tastePreference = event.value) }
            is AiKitchenEvent.ToggleSaveToRecipes -> _state.update { it.copy(saveToRecipes = event.enabled) }
            is AiKitchenEvent.GenerateRecipe -> generateRecipe()
            is AiKitchenEvent.SubIngredientChanged -> _state.update { it.copy(subIngredientName = event.value) }
            is AiKitchenEvent.SubRecipeTitleChanged -> _state.update { it.copy(subRecipeTitle = event.value) }
            is AiKitchenEvent.SubReasonChanged -> _state.update { it.copy(subReason = event.value) }
            is AiKitchenEvent.RequestSubstitute -> requestSubstitute()
            is AiKitchenEvent.RefreshUsage -> loadUsage()
            is AiKitchenEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun scanImage(uri: Uri) {
        if (_state.value.isScanning) return
        viewModelScope.launch {
            _state.update { it.copy(scanImageUri = uri, isScanning = true, scannedDrafts = emptyList(), error = null) }
            val result = scanIngredientsUseCase(uri)
            result.onSuccess { items ->
                _state.update {
                    it.copy(
                        isScanning = false,
                        scannedDrafts = items.map { item -> ScannedIngredientDraft(item) },
                        message = if (items.isEmpty()) "未识别到明确食材，请换张清晰图片重试" else "已识别出 ${items.size} 项食材"
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isScanning = false, error = e.message ?: "AI 识图失败，请重试") }
            }
        }
    }

    private fun batchSaveToPantry() {
        val selected = _state.value.scannedDrafts.filter { it.isSelected && it.item.matchedIngredientId != null }
        if (selected.isEmpty()) {
            _state.update { it.copy(error = "请至少勾选一项已匹配食材字典的条目") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBatchSavingPantry = true, error = null) }
            val batchItems = selected.map { draft ->
                PantryBatchItem(
                    ingredientId = draft.item.matchedIngredientId!!,
                    quantity = draft.quantity.ifBlank { "1" },
                    storageLocation = draft.storageLocation
                )
            }
            val result = batchAddToPantryUseCase(batchItems)
            result.onSuccess { savedCount ->
                _state.update {
                    it.copy(
                        isBatchSavingPantry = false,
                        scannedDrafts = emptyList(),
                        message = "已成功批量入库 $savedCount 项食材到虚拟冰箱！"
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isBatchSavingPantry = false, error = e.message ?: "批量入库失败") }
            }
        }
    }

    private fun estimateMeal(uri: Uri) {
        if (_state.value.isEstimatingMeal) return
        viewModelScope.launch {
            _state.update { it.copy(mealImageUri = uri, isEstimatingMeal = true, mealEstimate = null, error = null) }
            val result = estimateMealUseCase(uri)
            result.onSuccess { estimate ->
                _state.update { it.copy(isEstimatingMeal = false, mealEstimate = estimate) }
            }.onFailure { e ->
                _state.update { it.copy(isEstimatingMeal = false, error = e.message ?: "餐食热量估算失败，请重试") }
            }
        }
    }

    private fun generateRecipe() {
        val s = _state.value
        if (s.isGeneratingRecipe) return
        val extraList = s.extraIngredientsInput
            .split(",", "，", "、", ";", "；")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(20)

        viewModelScope.launch {
            _state.update { it.copy(isGeneratingRecipe = true, generatedRecipe = null, error = null) }
            val result = generateAiRecipeUseCase(
                GenerateRecipeParam(
                    usePantry = s.usePantry,
                    extraIngredients = extraList,
                    maxCookingTime = s.maxCookingTime,
                    cuisine = s.cuisine.ifBlank { null },
                    tastePreference = s.tastePreference.ifBlank { null },
                    saveToRecipes = s.saveToRecipes
                )
            )
            result.onSuccess { recipe ->
                val tip = if (recipe.savedRecipeId != null) {
                    "创意菜谱已生成并保存为草稿，可在「我的菜谱」确认后发布！"
                } else {
                    "AI 创意菜谱已生成！"
                }
                _state.update { it.copy(isGeneratingRecipe = false, generatedRecipe = recipe, message = tip) }
            }.onFailure { e ->
                _state.update { it.copy(isGeneratingRecipe = false, error = e.message ?: "AI 生成菜谱失败，请稍后重试") }
            }
        }
    }

    private fun requestSubstitute() {
        val s = _state.value
        if (s.subIngredientName.isBlank()) {
            _state.update { it.copy(error = "请输入需要替换的食材名称") }
            return
        }
        if (s.isSubstituting) return
        viewModelScope.launch {
            _state.update { it.copy(isSubstituting = true, substituteResult = null, error = null) }
            val result = substituteIngredientUseCase(
                ingredientName = s.subIngredientName,
                recipeTitle = s.subRecipeTitle.ifBlank { null },
                reason = s.subReason.ifBlank { null }
            )
            result.onSuccess { res ->
                _state.update { it.copy(isSubstituting = false, substituteResult = res) }
            }.onFailure { e ->
                _state.update { it.copy(isSubstituting = false, error = e.message ?: "获取替代方案失败") }
            }
        }
    }

    private fun loadUsage() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingUsage = true, error = null) }
            val result = getMyAiUsageUseCase(limit = 30)
            result.onSuccess { summary ->
                _state.update { it.copy(isLoadingUsage = false, usageSummary = summary) }
            }.onFailure { e ->
                _state.update { it.copy(isLoadingUsage = false, error = e.message ?: "加载 AI 用量失败") }
            }
        }
    }
}
