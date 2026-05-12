package com.prictice.intelligentrecipe.ui.pantry

sealed class PantryEvent {
    data class CategorySelected(val category: String) : PantryEvent()
    data class SearchQueryChanged(val query: String) : PantryEvent()
    //冰箱记录的主键ID（PantryDto.id），不是食材字典ID
    data class DeleteItem(val id: Long) : PantryEvent()
    object ToggleSearchBar : PantryEvent()
    object AddItemClicked : PantryEvent()
    object SmartMatchClicked : PantryEvent()
}