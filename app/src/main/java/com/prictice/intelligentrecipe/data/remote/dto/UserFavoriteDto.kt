package com.prictice.intelligentrecipe.data.remote.dto

data class UserFavoriteDto(
    val id:String,
    val userId:String,
    val recipeId:Long,
    val createdAt:Long
)
