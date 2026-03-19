package com.prictice.intelligentrecipe.ui.pantry

sealed class PantryEvent {
    data class CategorySelected(val category: String) : PantryEvent()
    data class DeleteItem(val ingredientId: String) : PantryEvent()
    object AddItemClicked : PantryEvent()
    object SmartMatchClicked : PantryEvent()
}