package com.prictice.intelligentrecipe.ui.profile

/**
 * 个人中心页面所有可触发的"用户意图"事件
 *
 * 沿用项目里 LoginEvent / PantryEvent 的写法：sealed class + data class/object。
 * UI 层只负责"发事件"，具体处理逻辑全部下沉到 ViewModel.onEvent()。
 *
 * 注意：编辑资料 / 修改密码 等需要"页面跳转"的入口，是通过 Screen 层的回调
 * （onEditClick / onChangePasswordClick）直接交给 NavController 处理，
 * 不放在 Event 里——保持 ViewModel 与导航解耦。
 */
sealed class ProfileEvent {
    //切换底部 Tab："我的动态" 或 "我的收藏"
    data class TabSelected(val tab: String) : ProfileEvent()

    //下拉刷新 / 重新拉取个人资料 + 当前 Tab 内容
    object RefreshProfile : ProfileEvent()

    //在"我的收藏"列表里取消某个菜谱的收藏（带乐观更新 + 失败回滚）
    data class ToggleFavorite(val recipeId: Long) : ProfileEvent()

    //=== 退出登录相关 ===
    //点击"退出登录"按钮：弹出二次确认对话框
    object ShowLogoutDialog : ProfileEvent()
    //点击对话框"取消"或点击对话框外部
    object DismissLogoutDialog : ProfileEvent()
    //在确认对话框上点击"确认退出"
    object ConfirmLogout : ProfileEvent()

    //通用：错误提示已被用户感知，清掉 state.error
    object DismissError : ProfileEvent()

    //加载更多动态
    object LoadMorePosts : ProfileEvent()
    //加载更多收藏
    object LoadMoreFavorites : ProfileEvent()
}