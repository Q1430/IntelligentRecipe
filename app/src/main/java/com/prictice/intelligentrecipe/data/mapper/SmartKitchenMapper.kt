package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.RecipeIngredientDto
import com.prictice.intelligentrecipe.data.remote.dto.SmartRecipeRecommendDto
import com.prictice.intelligentrecipe.domain.model.RecipeIngredient
import com.prictice.intelligentrecipe.domain.model.SmartRecipeRecommendation

fun SmartRecipeRecommendDto.toRecommendation(): SmartRecipeRecommendation {
    return SmartRecipeRecommendation(
        id = id,
        title = title,
        description = description ?: "",
        coverImageUrl = coverImageUrl?.trim()?.removeSurrounding("`")?.removeSurrounding("'")?.trim() ?: "",
        difficulty = difficulty ?: "Medium",
        cookingTime = cookingTime ?: 0,
        servings = servings ?: 2,
        category = category ?: "家常菜",
        totalIngredientsCount = totalIngredientsCount ?: 0,
        matchedCount = matchedCount ?: 0,
        missingCount = missingCount ?: 0,
        matchRate = matchRate ?: 0.0,
        expiringMatchedCount = expiringMatchedCount ?: 0,
        score = score ?: 0.0,
        matchedIngredients = matchedIngredients?.map { it.toDomainIngredient() } ?: emptyList(),
        missingIngredients = missingIngredients?.map { it.toDomainIngredient() } ?: emptyList()
    )
}

private fun RecipeIngredientDto.toDomainIngredient(): RecipeIngredient {
    return RecipeIngredient(
        name = name ?: "未知食材",
        amount = amount ?: "适量",
        note = note ?: "",
        ingredientId = ingredientId
    )
}
