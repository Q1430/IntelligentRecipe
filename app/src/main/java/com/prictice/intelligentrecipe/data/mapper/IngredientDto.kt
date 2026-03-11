package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import com.prictice.intelligentrecipe.domain.model.Ingredient

fun IngredientDto.toDomain(): Ingredient {
    return Ingredient(
        name = this.name,
        category = this.category,
        imageUrl = TODO()
    )
}