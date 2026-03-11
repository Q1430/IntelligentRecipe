package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.RecipeAiAnalysisDto
import com.prictice.intelligentrecipe.domain.model.RecipeAiAnalysis

fun RecipeAiAnalysisDto.toDomain():RecipeAiAnalysis{
    return RecipeAiAnalysis(
        calories = this.calories?:0,
        protein = this.protein?:"未知",
        fat = this.fat?:"未知",
        carbohydrates = this.carbs?:"未知",
        suitableFor = this.suitableFor?:"未知",
        healthTips = this.healthTips?:"未知"
    )
}