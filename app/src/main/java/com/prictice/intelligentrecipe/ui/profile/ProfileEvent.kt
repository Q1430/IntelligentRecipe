package com.prictice.intelligentrecipe.ui.profile

import com.prictice.intelligentrecipe.domain.model.Recipe

sealed class ProfileEvent {
    data class TabSelected(val tab: String) : ProfileEvent()
    object RefreshProfile : ProfileEvent()
    data class ToggleFavorite(val recipeId: Long) : ProfileEvent()
    data class RequestDeleteRecipe(val recipe: Recipe) : ProfileEvent()
    object DismissDeleteRecipeDialog : ProfileEvent()
    object ConfirmDeleteRecipe : ProfileEvent()
    object ShowLogoutDialog : ProfileEvent()
    object DismissLogoutDialog : ProfileEvent()
    object ConfirmLogout : ProfileEvent()
    object DismissError : ProfileEvent()
    object LoadMoreRecipes : ProfileEvent()
    object LoadMorePosts : ProfileEvent()
    object LoadMoreFavorites : ProfileEvent()
}
