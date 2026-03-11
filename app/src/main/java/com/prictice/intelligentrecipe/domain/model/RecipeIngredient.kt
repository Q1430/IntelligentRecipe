package com.prictice.intelligentrecipe.domain.model

data class RecipeIngredient(

    val id:String,
    val recipeId:String,
    val ingredientId:String,
    val amount:String,
    val note:String
)
