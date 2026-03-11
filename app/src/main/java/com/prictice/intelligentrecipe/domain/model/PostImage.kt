package com.prictice.intelligentrecipe.domain.model

data class PostImage(
    val id:String,
    val postId:String,
    val imageUrl:String,
    val ortOrder:Int
)
