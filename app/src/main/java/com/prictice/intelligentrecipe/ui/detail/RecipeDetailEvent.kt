package com.prictice.intelligentrecipe.ui.detail

sealed class RecipeDetailEvent {

    object ToggleFavorite : RecipeDetailEvent()
    object StartCookingClicked : RecipeDetailEvent()
    object AddToCartClicked : RecipeDetailEvent()
    object BackClicked : RecipeDetailEvent()
}