package com.prictice.intelligentrecipe.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val description: String,
    val coverImageUrl: String,
    val videoUrl: String?,
    val difficulty: String,
    val cookingTime: Int,
    val category: String,
    val sourceOrigin: String,
    val sourceId: Long?,
    val authorId: Long?,
    val viewCount: Int,
    val likeCount: Int,
    val favoriteCount: Int,
    val createdAt: String?,
    val updatedAt: String?
)
