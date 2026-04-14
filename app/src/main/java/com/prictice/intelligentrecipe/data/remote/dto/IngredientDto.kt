package com.prictice.intelligentrecipe.data.remote.dto

data class IngredientDto(
    val id:Long,
    val name:String?,
    val imageUrl:String?,
    val category: String?,
    val createdAt:String?
)