package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.data.remote.dto.SmartRecipeRecommendDto
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeIngredient

fun RecipeDto.toDomain(): Recipe {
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
        instructions = this.steps
            ?.sortedBy { it.stepOrder ?: Int.MAX_VALUE }
            ?.map { it.content ?: "" }
            ?: emptyList(),
        stepDetails = this.steps
            ?.sortedBy { it.stepOrder ?: Int.MAX_VALUE }
            ?.mapIndexed { idx, step ->
                com.prictice.intelligentrecipe.domain.model.RecipeStepDetail(
                    stepOrder = step.stepOrder ?: (idx + 1),
                    content = step.content ?: "",
                    imageUrl = step.imageUrl?.cleanUrl()?.takeIf { it.isNotBlank() }
                )
            } ?: emptyList(),
        ingredients = this.ingredients?.map { ingredient ->
            RecipeIngredient(
                name = ingredient.name ?: "未知食材",
                amount = ingredient.amount ?: "适量",
                note = ingredient.note ?: "",
                ingredientId = ingredient.ingredientId
            )
        } ?: emptyList(),
        videoUrl = this.videoUrl?.cleanUrl(),
        area = this.area ?: "未知",
        rawInstructions = this.instructions ?: "",
        servings = this.servings ?: 2,
        status = this.status ?: "PUBLISHED",
        sourceOrigin = this.sourceOrigin ?: "system",
        favoriteCount = this.favoriteCount ?: 0,
        commentCount = this.commentCount ?: 0,
        authorId = this.author?.id,
        authorName = this.author?.nickname ?: this.author?.username ?: "",
        authorAvatar = this.author?.avatarUrl?.cleanUrl() ?: "",
        isLiked = this.isLiked ?: false,
        isFavorited = this.isFavorited ?: false
    )
}

fun SmartRecipeRecommendDto.toDomain(): Recipe {
    val combinedIngredients = buildList {
        matchedIngredients?.forEach {
            add(
                RecipeIngredient(
                    name = it.name ?: "未知食材",
                    amount = it.amount ?: "适量",
                    note = it.note ?: "",
                    ingredientId = it.ingredientId
                )
            )
        }
        missingIngredients?.forEach {
            add(
                RecipeIngredient(
                    name = it.name ?: "未知食材",
                    amount = it.amount ?: "适量",
                    note = it.note ?: "",
                    ingredientId = it.ingredientId
                )
            )
        }
    }
    return Recipe(
        id = this.id,
        title = this.title,
        description = this.description ?: "",
        coverImageUrl = this.coverImageUrl?.cleanUrl() ?: "",
        difficulty = this.difficulty ?: "Medium",
        cookingTime = this.cookingTime ?: 0,
        category = this.category ?: "其他",
        viewCount = this.viewCount ?: 0,
        likeCount = this.likeCount ?: 0,
        videoUrl = null,
        area = "",
        rawInstructions = "",
        instructions = emptyList(),
        ingredients = combinedIngredients,
        servings = this.servings ?: 2,
        matchRate = this.matchRate,
        matchedCount = this.matchedCount,
        missingCount = this.missingCount,
        expiringMatchedCount = this.expiringMatchedCount
    )
}

private fun String.cleanUrl(): String {
    return this.trim()
        .removeSurrounding("`")
        .removeSurrounding("'")
        .trim()
}
