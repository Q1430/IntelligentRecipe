package com.prictice.intelligentrecipe.ui.pantry.smart

sealed class SmartMatchEvent {
    data class ToggleIngredient(val ingredientId: Long) : SmartMatchEvent()
    object SelectAll : SmartMatchEvent()
    object ClearSelection : SmartMatchEvent()
    data class ToggleUsePantry(val enabled: Boolean) : SmartMatchEvent()
    data class ToggleExcludeAllergies(val enabled: Boolean) : SmartMatchEvent()
    data class DifficultySelected(val difficulty: String?) : SmartMatchEvent()
    data class MaxCookingTimeSelected(val minutes: Int?) : SmartMatchEvent()
    object RefreshMatch : SmartMatchEvent()
    object LoadMore : SmartMatchEvent()
    data class ImportMissingToShoppingList(val recipeId: Long) : SmartMatchEvent()
    object DismissMessage : SmartMatchEvent()
}
