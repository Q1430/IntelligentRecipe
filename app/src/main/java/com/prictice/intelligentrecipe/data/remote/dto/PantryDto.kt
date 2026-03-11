package com.prictice.intelligentrecipe.data.remote.dto

data class PantryDto(
    val id: Long,
    val quantity: String?,
    val expireDate: String?, // 后端的 Date 通常会被 Gson 序列化为时间戳(Long)或时间字符串(String)，用 String 接收最稳妥
    val ingredientId: Long,
    val ingredientName: String?,
    val ingredientImage: String?,
    val ingredientCategory: String?
)