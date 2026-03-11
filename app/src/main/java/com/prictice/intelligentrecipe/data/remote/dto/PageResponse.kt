package com.prictice.intelligentrecipe.data.remote.dto

import com.google.gson.annotations.SerializedName
//通用分页响应dto
data class PageResponse<T>(
    val total: Long,
    @SerializedName("list") // 确保 Gson 能正确映射后端返回的 list 字段
    val items: List<T>,
    val pageNum: Int,
    val pageSize: Int
)