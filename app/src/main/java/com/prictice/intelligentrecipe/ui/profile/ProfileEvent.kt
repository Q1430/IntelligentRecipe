package com.prictice.intelligentrecipe.ui.profile

sealed class ProfileEvent {
    data class TabSelected(val tab: String) : ProfileEvent()
    object RefreshProfile : ProfileEvent()
    data class ToggleFavorite(val recipeId: Long) : ProfileEvent()
    // 编辑资料按钮点击通常交给 UI 回调处理路由跳转
}