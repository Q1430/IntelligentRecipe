package com.prictice.intelligentrecipe.ui.pantry

import com.prictice.intelligentrecipe.domain.model.UserPantry

enum class StorageLocationFilter(val label: String, val apiValue: String?) {
    ALL("全部", null),
    FRIDGE("冷藏", "FRIDGE"),
    FREEZER("冷冻", "FREEZER"),
    PANTRY("常温", "PANTRY")
}

data class PantryState(
    val items: List<UserPantry> = emptyList(),
    val expiringItems: List<UserPantry> = emptyList(),
    val isLoading: Boolean = false,
    val isOperating: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val selectedLocation: StorageLocationFilter = StorageLocationFilter.ALL,
    val searchQuery: String = "",
    val isSearchBarVisible: Boolean = false,
    // 当前正在编辑的冰箱食材（非 null 时弹出编辑框）
    val editingItem: UserPantry? = null
) {
    val expiredCount: Int
        get() = expiringItems.count { it.expiryStatus == "EXPIRED" }

    val expiringSoonCount: Int
        get() = expiringItems.count { it.expiryStatus == "EXPIRING_SOON" }
}
