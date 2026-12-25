package com.prictice.intelligentrecipe.data.repository

import android.content.Context
import android.net.Uri
import com.prictice.intelligentrecipe.data.remote.api.AiApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.dto.GenerateRecipeRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.SubstituteIngredientRequestDto
import com.prictice.intelligentrecipe.domain.model.AiUsageLog
import com.prictice.intelligentrecipe.domain.model.AiUsageSummary
import com.prictice.intelligentrecipe.domain.model.GenerateRecipeParam
import com.prictice.intelligentrecipe.domain.model.GeneratedRecipe
import com.prictice.intelligentrecipe.domain.model.MealEstimate
import com.prictice.intelligentrecipe.domain.model.RecipeIngredient
import com.prictice.intelligentrecipe.domain.model.ScannedIngredient
import com.prictice.intelligentrecipe.domain.model.SubstituteIngredientResult
import com.prictice.intelligentrecipe.domain.model.SubstituteOption
import com.prictice.intelligentrecipe.domain.repository.AiKitchenRepository
import com.prictice.intelligentrecipe.util.ImageCompressor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AiKitchenRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val aiApi: AiApi
) : AiKitchenRepository {

    override suspend fun scanIngredients(imageUri: Uri): Result<List<ScannedIngredient>> =
        withContext(Dispatchers.IO) {
            val part = ImageCompressor.toMultipartPart(context, imageUri, filePrefix = "scan")
                .getOrElse { return@withContext Result.failure(it) }

            safeApiCall { aiApi.scanIngredients(part) }.map { dto ->
                dto.items.map { item ->
                    ScannedIngredient(
                        name = item.name ?: "未知食材",
                        quantity = item.quantity ?: "1",
                        category = item.category ?: "其他",
                        confidence = item.confidence ?: "MEDIUM",
                        matchedIngredientId = item.matchedIngredientId,
                        matchedIngredientName = item.matchedIngredientName
                    )
                }
            }
        }

    override suspend fun estimateMeal(imageUri: Uri): Result<MealEstimate> =
        withContext(Dispatchers.IO) {
            val part = ImageCompressor.toMultipartPart(context, imageUri, filePrefix = "meal")
                .getOrElse { return@withContext Result.failure(it) }

            safeApiCall { aiApi.estimateMeal(part) }.map { dto ->
                MealEstimate(
                    dishName = dto.dishName ?: "未识别餐食",
                    estimatedCalories = dto.estimatedCalories ?: 0,
                    protein = dto.protein ?: "未知",
                    fat = dto.fat ?: "未知",
                    carbs = dto.carbs ?: "未知",
                    ingredientsGuess = dto.ingredientsGuess,
                    portionAssessment = dto.portionAssessment ?: "",
                    healthComment = dto.healthComment ?: ""
                )
            }
        }

    override suspend fun generateRecipe(param: GenerateRecipeParam): Result<GeneratedRecipe> {
        return safeApiCall {
            aiApi.generateRecipe(
                GenerateRecipeRequestDto(
                    usePantry = param.usePantry,
                    extraIngredients = param.extraIngredients.takeIf { it.isNotEmpty() },
                    maxCookingTime = param.maxCookingTime,
                    cuisine = param.cuisine?.trim()?.ifBlank { null },
                    tastePreference = param.tastePreference?.trim()?.ifBlank { null },
                    saveToRecipes = param.saveToRecipes
                )
            )
        }.map { dto ->
            GeneratedRecipe(
                title = dto.title ?: "AI 创意菜谱",
                description = dto.description ?: "",
                difficulty = dto.difficulty ?: "Easy",
                cookingTime = dto.cookingTime ?: 20,
                category = dto.category ?: "家常菜",
                estimatedCalories = dto.estimatedCalories ?: 0,
                usedPantryIngredients = dto.usedPantryIngredients,
                extraNeededIngredients = dto.extraNeededIngredients,
                ingredients = dto.ingredients.map {
                    RecipeIngredient(
                        name = it.name ?: "",
                        amount = it.amount ?: "适量",
                        note = it.note ?: ""
                    )
                },
                steps = dto.steps.sortedBy { it.stepOrder ?: Int.MAX_VALUE }.map { it.content ?: "" },
                tips = dto.tips ?: "",
                savedRecipeId = dto.savedRecipeId
            )
        }
    }

    override suspend fun substituteIngredient(
        ingredientName: String,
        recipeTitle: String?,
        reason: String?
    ): Result<SubstituteIngredientResult> {
        return safeApiCall {
            aiApi.substituteIngredient(
                SubstituteIngredientRequestDto(
                    ingredientName = ingredientName.trim(),
                    recipeTitle = recipeTitle?.trim()?.ifBlank { null },
                    reason = reason?.trim()?.ifBlank { null }
                )
            )
        }.map { dto ->
            SubstituteIngredientResult(
                originalIngredient = dto.originalIngredient ?: ingredientName,
                substitutes = dto.substitutes.map {
                    SubstituteOption(
                        name = it.name ?: "",
                        ratio = it.ratio ?: "",
                        flavorImpact = it.flavorImpact ?: "",
                        notes = it.notes ?: ""
                    )
                }
            )
        }
    }

    override suspend fun getMyAiUsage(limit: Int): Result<AiUsageSummary> {
        return safeApiCall { aiApi.getMyAiUsage(limit) }.map { dto ->
            AiUsageSummary(
                totalTokensUsed = dto.totalTokensUsed,
                recentLogs = dto.recentLogs.map { log ->
                    AiUsageLog(
                        id = log.id,
                        featureType = log.featureType ?: "UNKNOWN",
                        modelName = log.modelName ?: "gemini-2.5-flash",
                        promptTokens = log.promptTokens,
                        outputTokens = log.outputTokens,
                        totalTokens = log.totalTokens,
                        latencyMs = log.latencyMs,
                        status = log.status ?: "SUCCESS",
                        errorMessage = log.errorMessage,
                        createdAt = log.createdAt ?: ""
                    )
                }
            )
        }
    }
}
