package com.prictice.intelligentrecipe.ui.social.notification

import android.widget.Toast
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.prictice.intelligentrecipe.domain.model.AppNotification

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    state: NotificationState,
    onEvent: (NotificationEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToUserSpace: (Long) -> Unit,
    onNavigateToPantry: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(NotificationEvent.DismissMessage)
        }
    }

    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            val total = listState.layoutInfo.totalItemsCount
            last != null && total > 0 && last.index >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && state.hasMore && !state.isLoading && !state.isLoadingMore) {
            onEvent(NotificationEvent.LoadMore)
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                TopAppBar(
                    title = {
                        Text(
                            text = if (state.unreadCount > 0) "站内通知 (${state.unreadCount})" else "站内通知",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.Black)
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = { onEvent(NotificationEvent.MarkAllRead) },
                            enabled = !state.isMarkingAllRead && state.unreadCount > 0
                        ) {
                            Icon(
                                Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = if (state.unreadCount > 0) orangeColor else Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "全部已读",
                                fontSize = 13.sp,
                                color = if (state.unreadCount > 0) orangeColor else Color.LightGray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )

                // 筛选条：全部 / 仅未读
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = !state.onlyUnread,
                        onClick = { onEvent(NotificationEvent.SetFilter(false)) },
                        label = { Text("全部消息", fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFF3E0),
                            selectedLabelColor = orangeColor
                        )
                    )
                    FilterChip(
                        selected = state.onlyUnread,
                        onClick = { onEvent(NotificationEvent.SetFilter(true)) },
                        label = {
                            Text(
                                text = if (state.unreadCount > 0) "仅未读 (${state.unreadCount})" else "仅未读",
                                fontSize = 13.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFF3E0),
                            selectedLabelColor = orangeColor
                        )
                    )
                }
                HorizontalDivider(color = Color(0xFFF0F0F0))
            }
        },
        containerColor = Color(0xFFF9F9F9)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading && state.notifications.isEmpty() -> {
                    CircularProgressIndicator(
                        color = orangeColor,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.notifications.isEmpty() -> {
                    Text(
                        text = if (state.onlyUnread) "太棒了，所有通知都已读完~" else "暂时还没有收到任何通知",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(state.notifications, key = { it.id }) { item ->
                            NotificationItemCard(
                                item = item,
                                onClick = {
                                    onEvent(NotificationEvent.MarkRead(item.id))
                                    val targetId = item.targetId
                                    when (item.targetType?.uppercase()) {
                                        "POST" -> if (targetId != null && targetId > 0L) onNavigateToPostDetail(targetId)
                                        "RECIPE" -> if (targetId != null && targetId > 0L) onNavigateToRecipeDetail(targetId)
                                        "PANTRY" -> onNavigateToPantry()
                                        "USER" -> {
                                            val uid = targetId ?: item.actor?.id
                                            if (uid != null && uid > 0L) onNavigateToUserSpace(uid)
                                        }
                                        else -> {
                                            if (item.type == "PANTRY_EXPIRING") {
                                                onNavigateToPantry()
                                            } else if (item.type == "FOLLOW" && item.actor != null) {
                                                onNavigateToUserSpace(item.actor.id)
                                            }
                                        }
                                    }
                                },
                                onActorClick = { uid -> onNavigateToUserSpace(uid) }
                            )
                        }
                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    item: AppNotification,
    onClick: () -> Unit,
    onActorClick: (Long) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val (typeLabel, badgeBg, badgeColor, icon) = when (item.type.uppercase()) {
        "LIKE" -> Quad("赞了你", Color(0xFFFFF3E0), orangeColor, Icons.Default.ThumbUp)
        "COMMENT" -> Quad("新评论", Color(0xFFE3F2FD), Color(0xFF1565C0), Icons.Default.ChatBubbleOutline)
        "REPLY" -> Quad("回复了你", Color(0xFFE3F2FD), Color(0xFF1565C0), Icons.Default.ChatBubbleOutline)
        "FOLLOW" -> Quad("新粉丝", Color(0xFFE8F5E9), Color(0xFF2E7D32), Icons.Default.PersonAdd)
        "PANTRY_EXPIRING" -> Quad("临期提醒", Color(0xFFFFF8E1), Color(0xFFE65100), Icons.Default.Kitchen)
        else -> Quad("系统通知", Color(0xFFF3E5F5), Color(0xFF6A1B9A), Icons.Default.Campaign)
    }

    val containerBg = when {
        !item.isRead && item.type == "PANTRY_EXPIRING" -> Color(0xFFFFFBF2)
        !item.isRead -> Color.White
        else -> Color(0xFFFAFAFA)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(containerBg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // 左侧头像或类型图标
            if (item.actor != null) {
                AsyncImage(
                    model = item.actor.avatarUrl.ifBlank { null },
                    contentDescription = item.actor.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEEEEE))
                        .clickable { onActorClick(item.actor.id) }
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(typeLabel, fontSize = 10.sp, color = badgeColor, fontWeight = FontWeight.Bold)
                    }
                    if (item.actor != null) {
                        Text(
                            text = item.actor.displayName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF222222)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53935))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.content,
                    fontSize = 14.sp,
                    color = if (item.isRead) Color(0xFF666666) else Color(0xFF222222),
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.createdAt,
                    fontSize = 11.sp,
                    color = Color(0xFF9E9E9E)
                )
            }
        }
    }
    HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp)
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
