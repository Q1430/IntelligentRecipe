package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.CommentDto
import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget

fun CommentDto.toDomain():Comment{
    val formattedDate = this.createdAt?.substringBefore("T")?:"2000-1-1"

    val target = when{
        this.recipeId != null -> CommentTarget.RecipeTarget(this.recipeId)
        this.postId != null -> CommentTarget.PostTarget(this.postId)
        else ->{
            //如果后端数据异常可以抛出异常或给一个默认值让Data层解决
            CommentTarget.PostTarget(99999)
        }
    }
    return Comment(
        id = this.id,
        userId = this.userId ?: 0,
        authorAvatar = authorDto?.avatarUrl ?: "",
        content = this.content ?: "",
        createdAt = formattedDate,
        target = target,
        authorName   = this.authorDto?.nickname ?: this.authorDto?.username ?: "匿名"
    )
}