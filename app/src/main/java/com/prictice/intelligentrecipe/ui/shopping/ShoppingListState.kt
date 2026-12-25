package com.prictice.intelligentrecipe.ui.shopping

import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.ShoppingListItem

data class ShoppingListState(
    val items: List<ShoppingListItem> = emptyList(),
    val isLoading: Boolean = false,
    val isOperating: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    // 添加弹窗状态
    val showAddDialog: Boolean = false,
    val ingredientSuggestions: List<Ingredient> = emptyList(),
    // 结算入库弹窗状态
    val showCheckoutDialog: Boolean = false
) {
    val pendingItems: List<ShoppingListItem>
        get() = items.filter { !it.isChecked }

    val checkedItems: List<ShoppingListItem>
        get() = items.filter { it.isChecked }
}
