package com.prictice.intelligentrecipe.ui.ai

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.AiUsageSummary
import com.prictice.intelligentrecipe.domain.model.GeneratedRecipe
import com.prictice.intelligentrecipe.domain.model.MealEstimate
import com.prictice.intelligentrecipe.domain.model.ScannedIngredient
import com.prictice.intelligentrecipe.domain.model.SubstituteIngredientResult

enum class AiKitchenTab(val label: String) {
    SCAN_INGREDIENTS("拍冰箱识图"),
    ESTIMATE_MEAL("拍餐盘估热量"),
    GENERATE_RECIPE("清冰箱生菜谱"),
    SUBSTITUTE("食材替换"),
    USAGE("AI 用量")
}

data class ScannedIngredientDraft(
    val item: ScannedIngredient,
    val isSelected: Boolean = item.matchedIngredientId != null,
    val quantity: String = item.quantity.ifBlank { "1" },
    val storageLocation: String = "FRIDGE"
)

data class AiKitchenState(
    val selectedTab: AiKitchenTab = AiKitchenTab.SCAN_INGREDIENTS,
    // 1. 拍冰箱识图
    val scanImageUri: Uri? = null,
    val isScanning: Boolean = false,
    val scannedDrafts: List<ScannedIngredientDraft> = emptyList(),
    val isBatchSavingPantry: Boolean = false,
    // 2. 拍餐盘估热量
    val mealImageUri: Uri? = null,
    val isEstimatingMeal: Boolean = false,
    val mealEstimate: MealEstimate? = null,
    // 3. 清冰箱创意菜谱生成
    val usePantry: Boolean = true,
    val extraIngredientsInput: String = "",
    val maxCookingTime: Int? = 30,
    val cuisine: String = "",
    val tastePreference: String = "",
    val saveToRecipes: Boolean = true,
    val isGeneratingRecipe: Boolean = false,
    val generatedRecipe: GeneratedRecipe? = null,
    // 4. 食材替换助手
    val subIngredientName: String = "",
    val subRecipeTitle: String = "",
    val subReason: String = "家里没有",
    val isSubstituting: Boolean = false,
    val substituteResult: SubstituteIngredientResult? = null,
    // 5. AI 用量记录
    val isLoadingUsage: Boolean = false,
    val usageSummary: AiUsageSummary? = null,
    // 全局提示
    val message: String? = null,
    val error: String? = null
)
