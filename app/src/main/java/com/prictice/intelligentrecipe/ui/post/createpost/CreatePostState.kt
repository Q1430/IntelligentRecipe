package com.prictice.intelligentrecipe.ui.post.createpost

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.Recipe

data class CreatePostState(
    val editingPostId: Long? = null,
    val title: String = "",
    val content: String = "",
    val existingImageUrls: List<String> = emptyList(),
    val selectedImageUris: List<Uri> = emptyList(),
    val relatedRecipeId: Long? = null,
    val relatedRecipeName: String? = null,
    val showRecipePickerDialog: Boolean = false,
    val availableRecipes: List<Recipe> = emptyList(),
    val isLoadingRecipes: Boolean = false,
    val recipeSearchQuery: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val successMessage: String? = null,
    val error: String? = null
) {
    val isEditMode: Boolean
        get() = editingPostId != null
}
