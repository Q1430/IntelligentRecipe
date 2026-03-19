package com.prictice.intelligentrecipe.ui.detail

import androidx.compose.ui.graphics.painter.BrushPainter
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeAiAnalysis

data class RecipeDetailState(
    val isLoading: Boolean = false,
    val recipe: Recipe? = null,
    val aiAnalysis: RecipeAiAnalysis? = null,
    val isFavorite: Boolean = false,
    val error: String? = null
)
