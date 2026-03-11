package com.prictice.intelligentrecipe.domain.model

import java.util.Date

data class Like(
    val id:String,
    val userId:String,
    val recipeId:String,
    val postId:String,
    val createdAt:Date,
)
