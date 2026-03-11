package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.model.RecipeAiAnalysis
import com.prictice.intelligentrecipe.domain.repository.RecipeAiAnalysisRepository
import com.prictice.intelligentrecipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

import javax.inject.Inject

class RecipeAiAnalysisRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) :RecipeAiAnalysisRepository {
    override suspend fun aiAnalyze(recipeId: Long): Flow<Result<RecipeAiAnalysis>>  = flow{
        try {
            val dto = apiService.aiAnalyze(recipeId)
            emit(Result.success(dto.toDomain()))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }
}