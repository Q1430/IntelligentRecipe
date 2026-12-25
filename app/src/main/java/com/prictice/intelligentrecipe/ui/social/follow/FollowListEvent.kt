package com.prictice.intelligentrecipe.ui.social.follow

sealed class FollowListEvent {
    data class SelectTab(val tab: FollowTab) : FollowListEvent()
    object LoadMore : FollowListEvent()
    object Refresh : FollowListEvent()
    object DismissError : FollowListEvent()
}
