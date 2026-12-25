package com.prictice.intelligentrecipe.ui.recipe.editor

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.Ingredient

data class RecipeIngredientDraft(
    val ingredientId: Long,
    val name: String,
    val amount: String = "",
    val note: String = ""
)

data class RecipeStepDraft(
    val content: String = "",
    val imageUrl: String? = null,
    val localImageUri: Uri? = null
)

data class RecipeEditorState(
    val editingRecipeId: Long? = null,
    val title: String = "",
    val description: String = "",
    val coverImageUrl: String = "",
    val localCoverUri: Uri? = null,
    val difficulty: String = "Medium",
    val cookingTime: String = "30",
    val servings: String = "2",
    val category: String = "家常菜",
    val area: String = "",
    val ingredients: List<RecipeIngredientDraft> = emptyList(),
    val steps: List<RecipeStepDraft> = listOf(RecipeStepDraft()),
    // 食材字典弹窗
    val showIngredientPicker: Boolean = false,
    val ingredientSuggestions: List<Ingredient> = emptyList(),
    // 原菜谱状态与权限（v2.1：普通作者不可直接将 REJECTED 菜谱改回 PUBLISHED）
    val originalStatus: String? = null,
    val isAdmin: Boolean = false,
    // 加载与提交状态
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSaved: Boolean = false,
    val savedMessage: String? = null,
    val error: String? = null
) {
    val isEditMode: Boolean
        get() = editingRecipeId != null

    val isRejectedForNonAdmin: Boolean
        get() = isEditMode && originalStatus.equals("REJECTED", ignoreCase = true) && !isAdmin
}
