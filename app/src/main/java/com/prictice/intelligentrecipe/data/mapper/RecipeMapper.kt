package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.Recipe

fun RecipeDto.toDomain():Recipe{
return Recipe(
    id = this.id.toString(),
    title = this.title,
    difficulty = this.difficulty ?: "medium",
    cookingTime = this.cookingTime ?: 0,
    category = this.category ?: "其他",
    viewCount = this.viewCount?:0,
    likeCount = this.likeCount?:0,
    description = this.description?:"",
    coverImageUrl = this.videoUrl?:"",
    instructions = this.steps?.map { it.content } ?: emptyList(),
    ingredients = this.ingredients?.map {
        Ingredient(
            name = it.name,
            amount = it.amount?:""
        )
    }?: emptyList()
    )
}