package com.prictice.intelligentrecipe.ui.post.createpost

import android.net.Uri

sealed class CreatePostEvent {
    data class TitleChanged(val title: String) : CreatePostEvent()
    data class ContentChanged(val content: String) : CreatePostEvent()
    data class ImagesSelected(val uris: List<Uri>) : CreatePostEvent()  // 从相册选图后触发
    data class ImageRemoved(val uri: Uri) : CreatePostEvent()
    data class ExistingImageRemoved(val url: String) : CreatePostEvent()           // 点 × 删除某张图
    object Submit : CreatePostEvent()

    // 关联食谱弹窗
    object ShowRecipePicker : CreatePostEvent()
    object DismissRecipePicker : CreatePostEvent()
    data class RecipeSelected(val recipeId: Long, val recipeName: String) : CreatePostEvent()
    object ClearRelatedRecipe : CreatePostEvent()
    data class RecipeSearchQueryChanged(val query: String) : CreatePostEvent()
}
