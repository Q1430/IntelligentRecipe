package com.prictice.intelligentrecipe.domain.model

data class PagedData<T>(
    val items: List<T>,
    val total: Long,
    val pageNum: Int,
    val pageSize: Int,
    val pages: Int
) {
    val hasMore: Boolean
        get() = if (pages > 0) pageNum < pages else items.size >= pageSize
}
