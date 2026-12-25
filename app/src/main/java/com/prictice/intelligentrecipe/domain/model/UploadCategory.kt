package com.prictice.intelligentrecipe.domain.model

/**
 * 后端 POST /api/files/upload 支持的图片业务分类白名单。
 */
enum class UploadCategory(val value: String) {
    AVATAR("avatar"),
    POST("post"),
    RECIPE("recipe")
}
