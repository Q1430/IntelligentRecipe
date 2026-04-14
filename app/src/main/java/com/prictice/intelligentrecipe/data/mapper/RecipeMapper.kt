package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeIngredient

fun RecipeDto.toDomain():Recipe{
return Recipe(
    id = this.id,
    title = this.title,
    difficulty = this.difficulty ?: "Medium",
    cookingTime = this.cookingTime ?: 0,
    category = this.category ?: "其他",
    viewCount = this.viewCount ?: 0,
    likeCount = this.likeCount ?: 0,
    description = this.description ?: "",
    coverImageUrl = this.coverImageUrl?.cleanUrl() ?: "",
    instructions = this.steps?.map { it.content ?: "" } ?: emptyList(),
    ingredients = this.ingredients?.map { ingredient ->
        RecipeIngredient(
            name = ingredient.name ?: "unKnow",
            amount = ingredient.amount ?: "适量",
            note = ingredient.note ?: "unKnow"
        )
    } ?: emptyList(),
    videoUrl = this.videoUrl,
    area = this.area?:"未知",
    rawInstructions = this.instructions?:""
)
}

private fun String.cleanUrl(): String {
    return this.trim()
        .removeSurrounding("`")
        .removeSurrounding("'")
        .trim()
}