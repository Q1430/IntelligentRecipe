package com.prictice.intelligentrecipe.domain.model


data class Ingredient(
    val id: Long,
    val name: String,
    val category: String,
    val imageUrl: String?
)