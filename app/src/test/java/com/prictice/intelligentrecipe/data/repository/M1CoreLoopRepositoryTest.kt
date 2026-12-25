package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.remote.api.PantryApi
import com.prictice.intelligentrecipe.data.remote.api.ShoppingListApi
import com.prictice.intelligentrecipe.data.remote.api.SmartKitchenApi
import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.CheckoutToPantryResponse
import com.prictice.intelligentrecipe.data.remote.dto.ImportFromRecipeResponse
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PantryConsumeResponse
import com.prictice.intelligentrecipe.data.remote.dto.RecipeIngredientDto
import com.prictice.intelligentrecipe.data.remote.dto.ShoppingListItemDto
import com.prictice.intelligentrecipe.data.remote.dto.SmartRecipeRecommendDto
import com.prictice.intelligentrecipe.domain.model.SmartRecommendFilter
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class M1CoreLoopRepositoryTest {

    @Test
    fun `smart kitchen 2_0 maps matchRate, expiringMatchedCount, and missingIngredients`() = runTest {
        val api = mockk<SmartKitchenApi>()
        coEvery { api.recommendAdvanced(any()) } returns ApiResponse(
            code = 200,
            data = PageResponse(
                total = 1,
                pageNum = 1,
                pageSize = 20,
                pages = 1,
                items = listOf(
                    SmartRecipeRecommendDto(
                        id = 101,
                        title = "番茄炒蛋",
                        matchRate = 66.7,
                        matchedCount = 2,
                        missingCount = 1,
                        totalIngredientsCount = 3,
                        expiringMatchedCount = 1,
                        score = 76.7,
                        matchedIngredients = listOf(RecipeIngredientDto(1, "鸡蛋", "3个", null)),
                        missingIngredients = listOf(RecipeIngredientDto(15, "小葱", "1根", "切葱花"))
                    )
                )
            )
        )

        val repo = SmartKitchenRepositoryImpl(api)
        val result = repo.recommendAdvanced(SmartRecommendFilter()).first()

        assertTrue(result.isSuccess)
        val rec = result.getOrThrow().items.first()
        assertEquals("番茄炒蛋", rec.title)
        assertEquals(66.7, rec.matchRate, 0.01)
        assertEquals(1, rec.expiringMatchedCount)
        assertEquals("小葱", rec.missingIngredients.first().name)
    }

    @Test
    fun `shopping list importFromRecipe and checkoutToPantry return accurate counts`() = runTest {
        val api = mockk<ShoppingListApi>()
        coEvery { api.importFromRecipe(101L) } returns ApiResponse(
            code = 200,
            data = ImportFromRecipeResponse(
                addedCount = 2,
                items = listOf(
                    ShoppingListItemDto(id = 1, ingredientId = 15, ingredientName = "小葱", displayName = "小葱", quantity = "1根")
                )
            )
        )
        coEvery { api.checkoutToPantry(match { !it.clearSkippedCustom }) } returns ApiResponse(
            code = 200,
            data = CheckoutToPantryResponse(checkedOutCount = 4, addedToPantryCount = 4, skippedCustomCount = 1)
        )
        coEvery { api.checkoutToPantry(match { it.clearSkippedCustom }) } returns ApiResponse(
            code = 200,
            data = CheckoutToPantryResponse(checkedOutCount = 5, addedToPantryCount = 4, skippedCustomCount = 1)
        )

        val repo = ShoppingListRepositoryImpl(api)
        val importRes = repo.importFromRecipe(101L)
        assertTrue(importRes.isSuccess)
        assertEquals(2, importRes.getOrThrow().addedCount)

        val keepCustomRes = repo.checkoutToPantry("FRIDGE", 7, clearSkippedCustom = false)
        assertTrue(keepCustomRes.isSuccess)
        assertEquals(4, keepCustomRes.getOrThrow().checkedOutCount)
        assertEquals(4, keepCustomRes.getOrThrow().addedToPantryCount)
        assertEquals(1, keepCustomRes.getOrThrow().skippedCustomCount)

        val clearCustomRes = repo.checkoutToPantry("FRIDGE", 7, clearSkippedCustom = true)
        assertTrue(clearCustomRes.isSuccess)
        assertEquals(5, clearCustomRes.getOrThrow().checkedOutCount)
    }

    @Test
    fun `smart kitchen caps ingredientIds to 100 items to satisfy v2_1 backend validation`() = runTest {
        val api = mockk<SmartKitchenApi>()
        coEvery { api.recommendByIngredients(match { it.size == 100 }) } returns ApiResponse(
            code = 200,
            data = emptyList()
        )

        val repo = SmartKitchenRepositoryImpl(api)
        val oversizedIds = (1L..130L).toList()
        val result = repo.recommendByIds(oversizedIds).first()

        assertTrue(result.isSuccess)
    }

    @Test
    fun `pantry consumeByRecipe returns consumed ingredient names`() = runTest {
        val api = mockk<PantryApi>()
        coEvery { api.consumeByRecipe(101L) } returns ApiResponse(
            code = 200,
            data = PantryConsumeResponse(consumedCount = 2, consumedIngredients = listOf("鸡蛋", "番茄"))
        )

        val repo = UserPantryRepositoryImpl(api)
        val res = repo.consumeByRecipe(101L)

        assertTrue(res.isSuccess)
        assertEquals(2, res.getOrThrow().consumedCount)
        assertEquals(listOf("鸡蛋", "番茄"), res.getOrThrow().consumedIngredients)
    }
}
