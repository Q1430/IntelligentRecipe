package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.Recipe

fun RecipeDto.toDomain():Recipe{
return Recipe(
    id = this.id.toString(),
    title = this.title,
    difficulty = this.difficulty ?: "Medium",
    cookingTime = this.cookingTime ?: 0,
    category = this.category ?: "其他",
    viewCount = this.viewCount?:0,
    likeCount = this.likeCount?:0,
    description = this.description?:"",
    coverImageUrl = this.coverImageUrl?.cleanUrl() ?: "",
    instructions = this.steps?.map { it.content ?: "" } ?: emptyList(),
    ingredients = this.ingredients?.map {
        Ingredient(
            name = if (it.name.isNullOrBlank() && !it.amount.isNullOrBlank()) {
                it.amount
            } else {
                it.name ?: "未知食材"
            },
            category = "",
            imageUrl = ""
        )
    }?: emptyList()
    )
}

private fun String.cleanUrl(): String {
    return this.trim()
        .removeSurrounding("`")
        .removeSurrounding("'")
        .trim()
}