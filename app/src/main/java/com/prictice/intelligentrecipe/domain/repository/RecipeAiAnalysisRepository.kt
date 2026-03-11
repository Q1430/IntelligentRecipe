package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.RecipeAiAnalysis
import kotlinx.coroutines.flow.Flow


interface RecipeAiAnalysisRepository {
    suspend fun aiAnalyze(recipeId:Long):Flow<Result<RecipeAiAnalysis>>

}