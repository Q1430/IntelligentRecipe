package com.prictice.intelligentrecipe.domain.model

sealed class CommentTarget {
    data class RecipeTarget(val recipeId:Long):CommentTarget()
    data class PostTarget(val postId:Long):CommentTarget()
}