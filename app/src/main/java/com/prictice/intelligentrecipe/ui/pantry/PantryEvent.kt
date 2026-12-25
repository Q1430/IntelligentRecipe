package com.prictice.intelligentrecipe.ui.pantry

import com.prictice.intelligentrecipe.domain.model.UserPantry

sealed class PantryEvent {
    data class LocationSelected(val location: StorageLocationFilter) : PantryEvent()
    data class SearchQueryChanged(val query: String) : PantryEvent()
    data class DeleteItem(val id: Long) : PantryEvent()
    data class OpenEditDialog(val item: UserPantry) : PantryEvent()
    object DismissEditDialog : PantryEvent()
    data class SaveItemEdit(
        val id: Long,
        val quantity: String,
        val unit: String,
        val storageLocation: String,
        val expiration: String
    ) : PantryEvent()
    object ClearExpired : PantryEvent()
    object ToggleSearchBar : PantryEvent()
    object DismissMessage : PantryEvent()
    object Refresh : PantryEvent()
}
