package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.PantryDto
import com.prictice.intelligentrecipe.domain.model.UserPantry

fun PantryDto.toDomain(): UserPantry {
    val formattedDate = this.expireDate?.substringBefore("T") ?: "未设置过期时间"
    return UserPantry(
        id = this.id,
        ingredientId = this.ingredientId,
        name = this.ingredientName ?: "未知食材",
        imageUrl = this.ingredientImage ?: "",
        category = this.ingredientCategory ?: "其他",
        quantity = this.quantity ?: "适量",
        expireDate = formattedDate,
        unit = this.unit ?: "",
        storageLocation = this.storageLocation ?: "FRIDGE",
        daysToExpire = this.daysToExpire,
        expiryStatus = this.expiryStatus ?: "UNKNOWN"
    )
}
