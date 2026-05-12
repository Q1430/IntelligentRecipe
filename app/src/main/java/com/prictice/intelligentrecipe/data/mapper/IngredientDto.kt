package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import com.prictice.intelligentrecipe.domain.model.Ingredient

fun IngredientDto.toDomain(): Ingredient {
    return Ingredient(
        id = this.id,
        name = this.name ?: "未知食材",
        category = this.category ?: "其他",
        imageUrl = this.imageUrl ?: ""
    )
}