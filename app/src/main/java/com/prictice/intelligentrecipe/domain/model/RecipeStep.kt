package com.prictice.intelligentrecipe.domain.model

data class RecipeStep(
    val id:String,
    val recipeId:String,
    val stepOrder:String,
    val imageUrl:String,
    val content:String
)