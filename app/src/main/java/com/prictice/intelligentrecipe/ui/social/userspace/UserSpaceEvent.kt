package com.prictice.intelligentrecipe.ui.social.userspace

sealed class UserSpaceEvent {
    data class SelectTab(val tab: UserSpaceTab) : UserSpaceEvent()
    object ToggleFollow : UserSpaceEvent()
    data class TogglePostLike(val postId: Long) : UserSpaceEvent()
    object LoadMore : UserSpaceEvent()
    object OpenReportUser : UserSpaceEvent()
    object DismissReport : UserSpaceEvent()
    data class SubmitReport(val reason: String, val description: String) : UserSpaceEvent()
    object DismissMessage : UserSpaceEvent()
}
