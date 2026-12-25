package com.prictice.intelligentrecipe.ui.pantry.add

import com.prictice.intelligentrecipe.domain.model.Ingredient

sealed class AddIngredientEvent {
    data class SearchQueryChanged(val query: String) : AddIngredientEvent()
    data class IngredientSelected(val ingredient: Ingredient) : AddIngredientEvent()
    data class QuantityChanged(val quantity: String) : AddIngredientEvent()
    data class UnitChanged(val unit: String) : AddIngredientEvent()
    data class StorageLocationChanged(val location: String) : AddIngredientEvent()
    data class ExpireDateChanged(val date: String) : AddIngredientEvent()
    object ClearSelection : AddIngredientEvent()
    object Submit : AddIngredientEvent()
}
