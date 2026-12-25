package com.prictice.intelligentrecipe.ui.post.postdetail

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.ui.common.CommentThreadItem
import com.prictice.intelligentrecipe.ui.common.ReportDialog
import com.prictice.intelligentrecipe.ui.common.ReportTargetInfo
import com.prictice.intelligentrecipe.ui.post.PostImageGrid
import com.prictice.intelligentrecipe.ui.post.buildHashtagText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    state: PostDetailState,
    onEvent: (PostDetailEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToRecipeDetail: (String) -> Unit = {},
    onNavigateToUserSpace: (Long) -> Unit = {},
    onNavigateToEditPost: (Long) -> Unit = {}
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(state.isPostDeleted) {
        if (state.isPostDeleted) {
            Toast.makeText(context, "动态已删除", Toast.LENGTH_SHORT).show()
            onBackClick()
        }
    }

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null && !state.isPostDeleted) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(PostDetailEvent.DismissMessage)
        }
    }

    if (state.showDeletePostDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(PostDetailEvent.DismissDeletePostDialog) },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = { Text("删除这条动态？", fontWeight = FontWeight.Bold) },
            text = { Text("删除后将同时清理动态图片与互动记录，无法恢复。") },
            confirmButton = {
                TextButton(onClick = { onEvent(PostDetailEvent.ConfirmDeletePost) }) {
                    Text("确认删除", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(PostDetailEvent.DismissDeletePostDialog) }) {
                    Text("取消", color = Color.Gray)
                }
            }
        )
    }

    state.reportTarget?.let { target ->
        ReportDialog(
            target = target,
            isSubmitting = state.isReporting,
            onDismiss = { onEvent(PostDetailEvent.DismissReport) },
            onSubmit = { reason, desc -> onEvent(PostDetailEvent.SubmitReport(reason, desc)) }
        )
    }

    if (state.isLoading && state.post == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = orangeColor)
        }
        return
    }

    val post = state.post ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.Black)
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(enabled = post.authorId != null) {
                            post.authorId?.let { onNavigateToUserSpace(it) }
                        }
                    ) {
                        AsyncImage(
                            model = post.authorAvatar.ifEmpty { null },
                            contentDescription = "头像",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEEEEEE))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(post.authorName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Text(post.createdAt, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                },
                actions = {
                    if (!state.isAuthor && post.authorId != null) {
                        OutlinedButton(
                            onClick = { onEvent(PostDetailEvent.ToggleFollowAuthor) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (state.isFollowingAuthor) Color.LightGray else orangeColor
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (state.isFollowingAuthor) Color.Gray else orangeColor
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(if (state.isFollowingAuthor) "已关注" else "关注", fontSize = 12.sp)
                        }
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "更多", tint = Color.Gray)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = Color.White
                        ) {
                            if (state.isAuthor) {
                                DropdownMenuItem(
                                    text = { Text("编辑动态") },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onNavigateToEditPost(post.id)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("删除动态", color = Color(0xFFD32F2F)) },
                                    leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFD32F2F)) },
                                    onClick = {
                                        menuExpanded = false
                                        onEvent(PostDetailEvent.RequestDeletePost)
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("举报动态") },
                                    leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null, tint = Color.Gray) },
                                    onClick = {
                                        menuExpanded = false
                                        onEvent(
                                            PostDetailEvent.OpenReport(
                                                ReportTargetInfo("POST", post.id, "该动态")
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    state.replyingToComment?.let { replyTarget ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF8F0))
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "正在回复 @${replyTarget.authorName}",
                                fontSize = 12.sp,
                                color = orangeColor,
                                fontWeight = FontWeight.Medium
                            )
                            IconButton(
                                onClick = { onEvent(PostDetailEvent.CancelReply) },
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "取消回复", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.inputText,
                            onValueChange = { onEvent(PostDetailEvent.InputChanged(it)) },
                            placeholder = {
                                Text(
                                    text = state.replyingToComment?.let { "回复 @${it.authorName}…" } ?: "说说你的看法…",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = orangeColor,
                                unfocusedBorderColor = Color(0xFFE0E0E0),
                                cursorColor = orangeColor
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { onEvent(PostDetailEvent.SubmitComment) },
                            enabled = state.inputText.isNotBlank() && !state.isSubmitting,
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    color = if (state.inputText.isNotBlank()) orangeColor else Color(0xFFE0E0E0),
                                    shape = CircleShape
                                )
                        ) {
                            if (state.isSubmitting) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            item {
                Text(
                    text = post.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = buildHashtagText(post.content, orangeColor),
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = Color(0xFF333333)
                )

                if (post.imageUrls.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    PostImageGrid(
                        imageUrls = post.imageUrls,
                        maxDisplay = 9,
                        enablePreview = true
                    )
                }

                // 关联菜谱卡片
                if (post.relatedRecipeId != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToRecipeDetail(post.relatedRecipeId.toString()) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!post.relatedRecipeCover.isNullOrBlank()) {
                                AsyncImage(
                                    model = post.relatedRecipeCover,
                                    contentDescription = post.relatedRecipeTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = orangeColor)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("关联参考菜谱", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = post.relatedRecipeTitle ?: "菜谱 #${post.relatedRecipeId}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = orangeColor
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = orangeColor)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 浏览量 + 点赞栏
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${post.viewCount} 次浏览", fontSize = 12.sp, color = Color.Gray)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (post.isLiked) Color(0xFFFFF3E0) else Color(0xFFF5F5F5))
                            .clickable { onEvent(PostDetailEvent.ToggleLike) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = "点赞",
                            tint = if (post.isLiked) orangeColor else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${post.likeCount}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (post.isLiked) orangeColor else Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFF0F0F0))
                Spacer(modifier = Modifier.height(12.dp))

                // 评论区 Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("全部评论 (${state.comments.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("正序", "倒序").forEach { sort ->
                            Text(
                                text = sort,
                                fontSize = 12.sp,
                                color = if (state.selectedCommentSort == sort) orangeColor else Color.Gray,
                                fontWeight = if (state.selectedCommentSort == sort) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.clickable { onEvent(PostDetailEvent.CommentSortSelected(sort)) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (state.comments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("还没有评论，快来发表第一条评论吧~", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                items(state.comments, key = { it.id }) { comment ->
                    CommentThreadItem(
                        comment = comment,
                        currentUserId = state.currentUserId,
                        onAuthorClick = onNavigateToUserSpace,
                        onReplyClick = { onEvent(PostDetailEvent.StartReply(it)) },
                        onLikeClick = { onEvent(PostDetailEvent.ToggleCommentLike(it)) },
                        onDeleteClick = { onEvent(PostDetailEvent.DeleteComment(it)) },
                        onReportClick = { c ->
                            onEvent(
                                PostDetailEvent.OpenReport(
                                    ReportTargetInfo("COMMENT", c.id, "该评论")
                                )
                            )
                        }
                    )
                    HorizontalDivider(color = Color(0xFFF5F5F5))
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
