package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.PantryDto
import com.prictice.intelligentrecipe.domain.model.UserPantry

fun PantryDto.toDomain():UserPantry{
    //截取T之前的日期
    val formattedDate = this.expireDate?.substringBefore("T")?:"未设置过期时间"

    return UserPantry(
        id = this.id.toString(),
        ingredientId = this.ingredientId.toString(),
        name = this.ingredientName ?: "未知食材",
        imageUrl = this.ingredientImage ?: "",
        category = this.ingredientCategory ?: "其他",
        quantity = this.quantity ?: "适量",
        expireDate = formattedDate
    )
}