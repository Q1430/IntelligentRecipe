package com.prictice.intelligentrecipe.domain.model

data class UserPantry(
    val id: Long,
    val ingredientId: Long,
    val name: String,
    val imageUrl: String,
    val category: String,
    val quantity: String,
    val expireDate: String,
    val unit: String = "",
    val storageLocation: String = "FRIDGE",
    val daysToExpire: Int? = null,
    val expiryStatus: String = "UNKNOWN"
)
