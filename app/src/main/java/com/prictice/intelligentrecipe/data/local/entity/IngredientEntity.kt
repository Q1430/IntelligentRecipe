package com.prictice.intelligentrecipe.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.prictice.intelligentrecipe.domain.model.Ingredient

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val category: String,
    val imageUrl: String?,
    val cachedAtMs: Long
)

fun IngredientEntity.toDomain(): Ingredient = Ingredient(
    id = id,
    name = name,
    category = category,
    imageUrl = imageUrl
)

fun Ingredient.toEntity(cachedAtMs: Long): IngredientEntity = IngredientEntity(
    id = id,
    name = name,
    category = category,
    imageUrl = imageUrl,
    cachedAtMs = cachedAtMs
)
