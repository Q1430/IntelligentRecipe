package com.prictice.intelligentrecipe.data.remote.dto

data class RecipeAiAnalysisDto (
   val id:String,
   val recipeId:String,
   val calories:Int?,
   val protein:String?,
   val fat:String?,
   val carbs:String?,
   val suitableFor:String?,
   val createdAt:String?,
   val healthTips:String?
)
//{
//    "id": 3,
//    "recipeId": 27,
//    "calories": 4150,
//    "protein": "高 (约130克)",
//    "fat": "非常高 (约250克)",
//    "carbs": "高 (约330克)",
//    "suitableFor": "适合大多数非素食者和无特殊饮食限制的人群，尤其适合作为聚会、节日或特殊场合的开胃菜或小吃。不适合素食者（帕尔玛火腿）、严格素食者（牛奶、黄油、鸡蛋、布里芝士、帕尔玛火腿）、乳糖不耐受者、麸质过敏者以及需要控制脂肪、钠、糖或热量摄入的人群。",
//    "createdAt": null,
//    "healthTips": "此菜谱整体热量、脂肪（特别是饱和脂肪）和钠含量非常高，糖分和碳水化合物也较多。布里欧修面团富含黄油和糖，布里芝士和帕尔玛火腿则贡献了大量的脂肪、蛋白质和钠。建议作为特殊场合的享受，适量食用，并搭配清淡的沙拉或蔬菜以平衡营养。不适合作为日常主食。"
//}