package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.data.remote.dto.RecipeAiAnalysisDto
import com.prictice.intelligentrecipe.domain.model.RecipeAiAnalysis
import com.prictice.intelligentrecipe.domain.repository.RecipeAiAnalysisRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AiAnalysisUseCase @Inject constructor(
    private val recipeAiAnalysisRepository: RecipeAiAnalysisRepository
) {
    suspend operator fun invoke(recipeId:Long): Flow<Result<RecipeAiAnalysis>>{
        return recipeAiAnalysisRepository.aiAnalyze(recipeId)
    }
}