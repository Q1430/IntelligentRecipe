package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.CheckoutToPantryResponse
import com.prictice.intelligentrecipe.data.remote.dto.ImportFromRecipeResponse
import com.prictice.intelligentrecipe.data.remote.dto.ShoppingListItemDto
import com.prictice.intelligentrecipe.domain.model.CheckoutToPantryResult
import com.prictice.intelligentrecipe.domain.model.ImportFromRecipeResult
import com.prictice.intelligentrecipe.domain.model.ShoppingListItem

fun ShoppingListItemDto.toDomain(): ShoppingListItem {
    val resolvedName = displayName?.takeIf { it.isNotBlank() }
        ?: ingredientName?.takeIf { it.isNotBlank() }
        ?: customName?.takeIf { it.isNotBlank() }
        ?: "未知物品"

    return ShoppingListItem(
        id = id,
        ingredientId = ingredientId,
        ingredientName = ingredientName,
        ingredientCategory = ingredientCategory,
        customName = customName,
        displayName = resolvedName,
        quantity = quantity ?: "适量",
        unit = unit ?: "",
        sourceRecipeId = sourceRecipeId,
        sourceRecipeTitle = sourceRecipeTitle,
        isChecked = isChecked,
        createdAt = createdAt?.substringBefore("T") ?: ""
    )
}

fun ImportFromRecipeResponse.toDomain(): ImportFromRecipeResult {
    return ImportFromRecipeResult(
        addedCount = addedCount,
        items = items.map { it.toDomain() }
    )
}

fun CheckoutToPantryResponse.toDomain(): CheckoutToPantryResult {
    return CheckoutToPantryResult(
        checkedOutCount = checkedOutCount,
        addedToPantryCount = addedToPantryCount,
        skippedCustomCount = skippedCustomCount
    )
}
