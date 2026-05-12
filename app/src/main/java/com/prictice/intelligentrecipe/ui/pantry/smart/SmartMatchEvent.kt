package com.prictice.intelligentrecipe.ui.pantry.smart

sealed class SmartMatchEvent {
    //切换某个食材是否参与匹配
    data class ToggleIngredient(val ingredientId: Long) : SmartMatchEvent()
    //全选 / 全不选
    object SelectAll : SmartMatchEvent()
    object ClearSelection : SmartMatchEvent()
    //依据当前选中重新匹配菜谱
    object RefreshMatch : SmartMatchEvent()
}