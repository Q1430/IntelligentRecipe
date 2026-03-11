package com.prictice.intelligentrecipe.domain.model

data class RecipeStep(
    val id:String,
    val recipeId:String,
    val stepOrder:Int,
    val imageUrl:String,
    val content:String
)