package com.prictice.intelligentrecipe.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * 通用分页响应 DTO（对应后端 PageInfo<T>）
 */
data class PageResponse<T>(
    val total: Long = 0L,
    @SerializedName("list")
    val items: List<T> = emptyList(),
    val pageNum: Int = 1,
    val pageSize: Int = 10,
    val pages: Int = 0
) {
    val hasMore: Boolean
        get() = if (pages > 0) pageNum < pages else items.size >= pageSize
}
