package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.AiApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.domain.model.RecipeAiAnalysis
import com.prictice.intelligentrecipe.domain.repository.RecipeAiAnalysisRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RecipeAiAnalysisRepositoryImpl @Inject constructor(
    private val aiApi: AiApi
) : RecipeAiAnalysisRepository {

    override suspend fun aiAnalyze(recipeId: Long): Flow<Result<RecipeAiAnalysis>> = flow {
        val result = safeApiCall { aiApi.aiAnalyze(recipeId) }
            .map { it.toDomain() }
        emit(result)
    }
}
