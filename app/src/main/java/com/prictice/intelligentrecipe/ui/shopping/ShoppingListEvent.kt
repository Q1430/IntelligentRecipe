package com.prictice.intelligentrecipe.ui.shopping

sealed class ShoppingListEvent {
    object Refresh : ShoppingListEvent()
    data class ToggleChecked(val itemId: Long, val isChecked: Boolean) : ShoppingListEvent()
    data class DeleteItem(val itemId: Long) : ShoppingListEvent()
    object ClearChecked : ShoppingListEvent()
    object OpenAddDialog : ShoppingListEvent()
    object DismissAddDialog : ShoppingListEvent()
    data class SearchIngredientSuggestions(val keyword: String) : ShoppingListEvent()
    data class AddItem(
        val ingredientId: Long?,
        val customName: String?,
        val quantity: String,
        val unit: String
    ) : ShoppingListEvent()
    object OpenCheckoutDialog : ShoppingListEvent()
    object DismissCheckoutDialog : ShoppingListEvent()
    data class ConfirmCheckout(
        val storageLocation: String,
        val shelfLifeDays: Int?,
        val clearSkippedCustom: Boolean = false
    ) : ShoppingListEvent()
    object DismissMessage : ShoppingListEvent()
}
