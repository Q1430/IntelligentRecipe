package com.prictice.intelligentrecipe.domain.model

data class UserFavorite(
    val id:String,
    val userId:String,
    val recipeId:Long,
    val createdAt:Long
)

//暂时不需要展示时间和其他信息
//// Data 层 DTO
//data class FavoriteItemDto(
//    val favoriteId: Long,
//    val addedAt: String,
//    val recipe: RecipeDto // 嵌套完整的菜谱数据
//)
//
//// Domain 层 Model
//data class FavoriteItem(
//    val recipe: Recipe,
//    val addedAtFormatted: String // UI 直接展示："2026年3月8日收藏"
//)