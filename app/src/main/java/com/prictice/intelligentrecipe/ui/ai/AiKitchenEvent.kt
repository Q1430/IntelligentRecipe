package com.prictice.intelligentrecipe.ui.ai

import android.net.Uri

sealed class AiKitchenEvent {
    data class TabSelected(val tab: AiKitchenTab) : AiKitchenEvent()
    // 1. 拍冰箱识图
    data class ScanImagePicked(val uri: Uri) : AiKitchenEvent()
    data class ToggleScannedItem(val index: Int) : AiKitchenEvent()
    data class UpdateScannedLocation(val index: Int, val location: String) : AiKitchenEvent()
    object BatchSaveToPantry : AiKitchenEvent()
    // 2. 拍餐盘估热量
    data class MealImagePicked(val uri: Uri) : AiKitchenEvent()
    // 3. 清冰箱生菜谱
    data class ToggleUsePantry(val enabled: Boolean) : AiKitchenEvent()
    data class ExtraIngredientsChanged(val value: String) : AiKitchenEvent()
    data class MaxCookingTimeSelected(val minutes: Int?) : AiKitchenEvent()
    data class CuisineChanged(val value: String) : AiKitchenEvent()
    data class TastePreferenceChanged(val value: String) : AiKitchenEvent()
    data class ToggleSaveToRecipes(val enabled: Boolean) : AiKitchenEvent()
    object GenerateRecipe : AiKitchenEvent()
    // 4. 食材替换
    data class SubIngredientChanged(val value: String) : AiKitchenEvent()
    data class SubRecipeTitleChanged(val value: String) : AiKitchenEvent()
    data class SubReasonChanged(val value: String) : AiKitchenEvent()
    object RequestSubstitute : AiKitchenEvent()
    // 5. AI 用量
    object RefreshUsage : AiKitchenEvent()
    object DismissMessage : AiKitchenEvent()
}
