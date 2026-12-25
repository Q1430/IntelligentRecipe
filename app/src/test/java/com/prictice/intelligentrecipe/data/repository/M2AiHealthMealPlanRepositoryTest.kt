package com.prictice.intelligentrecipe.data.repository

import android.content.Context
import com.prictice.intelligentrecipe.data.remote.api.AiApi
import com.prictice.intelligentrecipe.data.remote.api.HealthProfileApi
import com.prictice.intelligentrecipe.data.remote.api.MealPlanApi
import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AiUsageLogDto
import com.prictice.intelligentrecipe.data.remote.dto.AiUsageSummaryDto
import com.prictice.intelligentrecipe.data.remote.dto.DailyNutritionDto
import com.prictice.intelligentrecipe.data.remote.dto.GeneratedRecipeResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.GeneratedStepDto
import com.prictice.intelligentrecipe.data.remote.dto.HealthProfileDto
import com.prictice.intelligentrecipe.data.remote.dto.MealPlanShoppingItemDto
import com.prictice.intelligentrecipe.data.remote.dto.MealPlanShoppingListDto
import com.prictice.intelligentrecipe.data.remote.dto.NutritionSummaryDto
import com.prictice.intelligentrecipe.data.remote.dto.SubstituteIngredientResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.SubstituteOptionDto
import com.prictice.intelligentrecipe.domain.model.GenerateRecipeParam
import com.prictice.intelligentrecipe.domain.model.HealthProfileUpsertParam
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class M2AiHealthMealPlanRepositoryTest {

    @Test
    fun `ai kitchen generateRecipe, substituteIngredient, and getMyAiUsage map accurately`() = runTest {
        val context = mockk<Context>(relaxed = true)
        val aiApi = mockk<AiApi>()

        coEvery { aiApi.generateRecipe(any()) } returns ApiResponse(
            code = 200,
            data = GeneratedRecipeResponseDto(
                title = "金黄番茄滑蛋豆腐煲",
                cookingTime = 18,
                estimatedCalories = 340,
                usedPantryIngredients = listOf("番茄", "鸡蛋"),
                steps = listOf(GeneratedStepDto(1, "先炒蛋再煮番茄")),
                savedRecipeId = 515L
            )
        )
        coEvery { aiApi.substituteIngredient(any()) } returns ApiResponse(
            code = 200,
            data = SubstituteIngredientResponseDto(
                originalIngredient = "淡奶油",
                substitutes = listOf(
                    SubstituteOptionDto("纯牛奶+黄油", "3/4牛奶+1/4黄油", "奶香略轻", "不适合打发")
                )
            )
        )
        coEvery { aiApi.getMyAiUsage(20) } returns ApiResponse(
            code = 200,
            data = AiUsageSummaryDto(
                totalTokensUsed = 18420L,
                recentLogs = listOf(
                    AiUsageLogDto(id = 1, featureType = "GENERATE_RECIPE", totalTokens = 1100, latencyMs = 2340, status = "SUCCESS")
                )
            )
        )

        val repo = AiKitchenRepositoryImpl(context, aiApi)
        val gen = repo.generateRecipe(GenerateRecipeParam(saveToRecipes = true)).getOrThrow()
        assertEquals("金黄番茄滑蛋豆腐煲", gen.title)
        assertEquals(515L, gen.savedRecipeId)

        val sub = repo.substituteIngredient("淡奶油", "奶油意面", "家里没有").getOrThrow()
        assertEquals("淡奶油", sub.originalIngredient)
        assertEquals("纯牛奶+黄油", sub.substitutes.first().name)

        val usage = repo.getMyAiUsage(20).getOrThrow()
        assertEquals(18420L, usage.totalTokensUsed)
        assertEquals(1, usage.recentLogs.size)
    }

    @Test
    fun `health profile save returns computed BMI and nutrition targets`() = runTest {
        val api = mockk<HealthProfileApi>()
        coEvery { api.upsertHealthProfile(any()) } returns ApiResponse(
            code = 200,
            data = HealthProfileDto(
                userId = 1L,
                bmi = 22.9,
                bmiCategory = "正常",
                goal = "LOSE_FAT",
                allergyList = listOf("花生", "海鲜"),
                dailyCalorieTarget = 1957
            )
        )

        val repo = HealthProfileRepositoryImpl(api)
        val res = repo.saveHealthProfile(
            HealthProfileUpsertParam(gender = "MALE", age = 28, heightCm = 175.0, weightKg = 70.0, goal = "LOSE_FAT")
        )

        assertTrue(res.isSuccess)
        val profile = res.getOrThrow()
        assertEquals(22.9, profile.bmi ?: 0.0, 0.01)
        assertEquals("正常", profile.bmiCategory)
        assertEquals(1957, profile.dailyCalorieTarget)
    }

    @Test
    fun `meal plan nutrition summary and weekly shopping list map accurately`() = runTest {
        val api = mockk<MealPlanApi>()
        coEvery { api.getNutritionSummary("2026-12-25", "2026-12-31") } returns ApiResponse(
            code = 200,
            data = NutritionSummaryDto(
                plannedDays = 2,
                totalMeals = 4,
                totalCalories = 2680,
                avgDailyCalories = 1340,
                dailyCalorieTarget = 1957,
                calorieCompletionRate = 68.5,
                dailyBreakdown = listOf(DailyNutritionDto("2026-12-25", 2, 1340, 72.5, 39.3, 160.0))
            )
        )
        coEvery { api.generateShoppingList("2026-12-25", "2026-12-31", false) } returns ApiResponse(
            code = 200,
            data = MealPlanShoppingListDto(
                totalRecipeCount = 3,
                toBuyItems = listOf(MealPlanShoppingItemDto(5L, "鸡胸肉", "肉类", listOf("200g"), listOf("宫保鸡丁"), null)),
                inPantryItems = listOf(MealPlanShoppingItemDto(1L, "鸡蛋", "蛋奶", listOf("3个"), listOf("番茄炒蛋"), "6个"))
            )
        )
        coEvery { api.generateShoppingList("2026-12-25", "2026-12-31", true) } returns ApiResponse(
            code = 200,
            data = MealPlanShoppingListDto(
                totalRecipeCount = 3,
                toBuyItems = listOf(MealPlanShoppingItemDto(5L, "鸡胸肉", "肉类", listOf("200g ×2"), listOf("宫保鸡丁"), null)),
                inPantryItems = emptyList()
            )
        )

        val repo = MealPlanRepositoryImpl(api)
        val summary = repo.getNutritionSummary("2026-12-25", "2026-12-31").getOrThrow()
        assertEquals(68.5, summary.calorieCompletionRate ?: 0.0, 0.01)
        assertEquals(1, summary.dailyBreakdown.size)

        val shopping = repo.generateShoppingList("2026-12-25", "2026-12-31").getOrThrow()
        assertEquals(1, shopping.toBuyItems.size)
        assertEquals("鸡胸肉", shopping.toBuyItems.first().ingredientName)
        assertEquals("6个", shopping.inPantryItems.first().pantryQuantity)

        val synced = repo.generateShoppingList("2026-12-25", "2026-12-31", saveToShoppingList = true).getOrThrow()
        assertEquals("200g ×2", synced.toBuyItems.first().requiredAmounts.first())
    }
}
