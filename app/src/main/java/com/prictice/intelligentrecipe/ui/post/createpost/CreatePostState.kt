package com.prictice.intelligentrecipe.ui.post.createpost

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.Recipe

data class CreatePostState(
    //内容
    val title: String = "",
    val content: String = "",
    val selectedImageUris: List<Uri> = emptyList(),
    // 关联食谱
    val relatedRecipeId: Long? = null,
    val relatedRecipeName: String? = null,   // 仅用于 UI 显示已选食谱名

    // 食谱选择弹窗
    val showRecipePickerDialog: Boolean = false,
    val availableRecipes: List<Recipe> = emptyList(),
    val isLoadingRecipes: Boolean = false,
    val recipeSearchQuery: String = "",

    //发布状态
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val successMessage:String? = null,
    val error: String? = null
)
