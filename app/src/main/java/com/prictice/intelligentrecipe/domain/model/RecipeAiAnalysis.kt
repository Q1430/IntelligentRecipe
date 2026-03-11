package com.prictice.intelligentrecipe.domain.model

import java.util.Date
//给ui展示的纯净数据
data class RecipeAiAnalysis(
    val calories: Int,          // 卡路里
    val protein: String,        // 蛋白质
    val fat: String,            // 脂肪
    val carbohydrates: String,  // 碳水化合物
    val suitableFor:String,     // 适宜
    val healthTips: String      // AI 生成的健康建议
)

