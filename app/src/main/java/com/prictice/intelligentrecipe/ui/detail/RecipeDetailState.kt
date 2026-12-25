package com.prictice.intelligentrecipe.ui.detail

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeAiAnalysis

data class RecipeDetailState(
    val isLoading: Boolean = false,
    val recipe: Recipe? = null,
    val aiAnalysis: RecipeAiAnalysis? = null,
    val isAiLoading: Boolean = false,
    val aiError: String? = null,
    val isFavorite: Boolean = false,
    val isLiked: Boolean = false,
    val likeCount: Int = 0,
    // 跟做交作业聚合动态
    val homeworkPosts: List<Post> = emptyList(),
    // 菜谱评论区（支持二级楼中楼回复、点赞、删除）
    val currentUserId: Long? = null,
    val comments: List<Comment> = emptyList(),
    val commentInput: String = "",
    val replyingToComment: Comment? = null,
    val isSubmittingComment: Boolean = false,
    // 厨房闭环操作态（缺料加购 / 烹饪打卡）
    val isImportingShopping: Boolean = false,
    val isConsumingPantry: Boolean = false,
    // AI 食材替换弹窗状态
    val substituteTargetIngredient: String? = null,
    val isSubstituting: Boolean = false,
    val substituteResult: com.prictice.intelligentrecipe.domain.model.SubstituteIngredientResult? = null,
    // 举报弹窗状态
    val reportTarget: com.prictice.intelligentrecipe.ui.common.ReportTargetInfo? = null,
    val isReporting: Boolean = false,
    val actionMessage: String? = null,
    val error: String? = null
)
