package com.prictice.intelligentrecipe.domain.model

import java.util.Date

data class UserPantry(
    val id: String,              // 冰箱记录的唯一ID（用于删除）
    val ingredientId: String,    // 食材的字典ID（用于智能匹配发给后端）
    val name: String,            // UI展示：食材名
    val imageUrl: String,        // UI展示：图片
    val category: String,        // UI展示：分类 (如"蔬菜")
    val quantity: String,        // UI展示：数量 (如"500g")
    val expireDate: String       // UI展示：过期日期 (如"2026-03-07")，如果为空可以显示"未设置"
)
