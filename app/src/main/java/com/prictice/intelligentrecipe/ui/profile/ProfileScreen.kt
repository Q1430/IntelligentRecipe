package com.prictice.intelligentrecipe.ui.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.ui.home.RecipeCard
import com.prictice.intelligentrecipe.ui.post.PostCard
import com.prictice.intelligentrecipe.ui.social.follow.FollowTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
    onEditClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onLoggedOut: () -> Unit,
    onNavigateToRecipeDetail: (String) -> Unit,
    onNavigateToPostDetail: (String) -> Unit,
    onNavigateToCreateRecipe: () -> Unit = {},
    onNavigateToEditRecipe: (Long) -> Unit = {},
    onNavigateToHealthProfile: () -> Unit = {},
    onNavigateToAiKitchen: () -> Unit = {},
    onNavigateToMealPlan: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToFollowList: (userId: Long, tab: String) -> Unit = { _, _ -> },
    onNavigateToAdminWorkbench: () -> Unit = {}
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) onLoggedOut()
    }

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(ProfileEvent.DismissError)
        }
    }

    var menuExpanded by remember { mutableStateOf(false) }

    if (state.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(ProfileEvent.DismissLogoutDialog) },
            title = { Text("确认退出登录？", fontWeight = FontWeight.Bold) },
            text = { Text("退出后需要重新登录才能使用，是否继续？") },
            confirmButton = {
                TextButton(onClick = { onEvent(ProfileEvent.ConfirmLogout) }) {
                    Text("确认退出", color = orangeColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(ProfileEvent.DismissLogoutDialog) }) {
                    Text("取消", color = Color.Gray)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    state.deletingRecipe?.let { recipe ->
        AlertDialog(
            onDismissRequest = { onEvent(ProfileEvent.DismissDeleteRecipeDialog) },
            title = { Text("删除菜谱？", fontWeight = FontWeight.Bold) },
            text = { Text("确定要删除菜谱「${recipe.title}」吗？删除后将无法恢复。") },
            confirmButton = {
                TextButton(onClick = { onEvent(ProfileEvent.ConfirmDeleteRecipe) }) {
                    Text("确认删除", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(ProfileEvent.DismissDeleteRecipeDialog) }) {
                    Text("取消", color = Color.Gray)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个人中心", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                actions = {
                    IconButton(onClick = onNavigateToNotifications) {
                        BadgedBox(
                            badge = {
                                if (state.unreadNotificationCount > 0) {
                                    Badge(containerColor = Color(0xFFE53935)) {
                                        Text(
                                            text = if (state.unreadNotificationCount > 99) "99+" else state.unreadNotificationCount.toString(),
                                            fontSize = 9.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = "通知", tint = Color.Black)
                        }
                    }
                    IconButton(onClick = onNavigateToCreateRecipe) {
                        Icon(Icons.Default.Add, contentDescription = "写菜谱", tint = orangeColor)
                    }
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑资料", tint = Color.Black)
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "更多", tint = Color.Black)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = Color.White
                        ) {
                            DropdownMenuItem(
                                text = { Text("修改密码") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onChangePasswordClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("退出登录", color = orangeColor) },
                                leadingIcon = {
                                    Icon(Icons.Default.Logout, contentDescription = null, tint = orangeColor)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onEvent(ProfileEvent.ShowLogoutDialog)
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        if (state.isLoading && state.profile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = orangeColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(14.dp))
                    AsyncImage(
                        model = state.profile?.avatarUrl?.takeIf { it.isNotBlank() },
                        contentDescription = "头像",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEEEEEE))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val displayName = state.profile?.let { p ->
                        p.nickname.ifBlank { p.username }
                    } ?: "未登录用户"
                    Text(
                        text = displayName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val displayBio = state.profile?.bio?.ifBlank { "这位用户很懒，还没有写个性签名~" }
                        ?: "这位用户很懒，还没有写个性签名~"
                    Text(text = displayBio, fontSize = 13.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val myId = state.profile?.id
                    StatsItem(
                        value = state.followersCount,
                        label = "粉丝",
                        onClick = myId?.let { id -> { onNavigateToFollowList(id, FollowTab.FOLLOWERS.key) } }
                    )
                    StatsItem(
                        value = state.followingCount,
                        label = "关注",
                        onClick = myId?.let { id -> { onNavigateToFollowList(id, FollowTab.FOLLOWING.key) } }
                    )
                    StatsItem(value = state.postsCount, label = "动态")
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 个人健康档案 / 周膳食计划 / AI 厨房快捷入口
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileToolChip(
                        label = "健康档案",
                        bgColor = Color(0xFFE8F5E9),
                        textColor = Color(0xFF2E7D32),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToHealthProfile
                    )
                    ProfileToolChip(
                        label = "周膳食计划",
                        bgColor = Color(0xFFFFF3E0),
                        textColor = orangeColor,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToMealPlan
                    )
                    ProfileToolChip(
                        label = "AI 智能厨房",
                        bgColor = Color(0xFFE3F2FD),
                        textColor = Color(0xFF1565C0),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToAiKitchen
                    )
                }

                // 当且仅当当前登录用户为管理员（ROLE_ADMIN）时展示管理员工作台入口
                if (state.isAdmin) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEDE7F6))
                            .clickable { onNavigateToAdminWorkbench() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "管理员工作台",
                            tint = Color(0xFF4A148C),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "管理员工作台",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A148C),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "看板 · 举报 · 审核 · 词库",
                            fontSize = 11.sp,
                            color = Color(0xFF6A1B9A)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF6A1B9A),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val selectedIdx = state.tabs.indexOf(state.selectedTab).coerceAtLeast(0)
                TabRow(
                    selectedTabIndex = selectedIdx,
                    containerColor = Color.White,
                    contentColor = orangeColor,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIdx]),
                            color = orangeColor,
                            height = 3.dp
                        )
                    },
                    divider = { HorizontalDivider(color = Color(0xFFF0F0F0)) }
                ) {
                    state.tabs.forEach { tab ->
                        Tab(
                            selected = state.selectedTab == tab,
                            onClick = { onEvent(ProfileEvent.TabSelected(tab)) },
                            text = {
                                Text(
                                    text = tab,
                                    fontSize = 14.sp,
                                    fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                    color = if (state.selectedTab == tab) orangeColor else Color.Gray
                                )
                            }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF9F9F9))
                ) {
                    val listState = rememberLazyListState()
                    val shouldLoadMore by remember {
                        derivedStateOf {
                            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                            val totalItems = listState.layoutInfo.totalItemsCount
                            lastVisibleItem != null && lastVisibleItem.index >= totalItems - 3
                        }
                    }

                    LaunchedEffect(shouldLoadMore) {
                        if (shouldLoadMore && !state.isLoadingMore) {
                            when (state.selectedTab) {
                                "我的菜谱" -> if (state.hasMoreRecipes) onEvent(ProfileEvent.LoadMoreRecipes)
                                "我的动态" -> if (state.hasMorePosts) onEvent(ProfileEvent.LoadMorePosts)
                                "我的收藏" -> if (state.hasMoreFavorites) onEvent(ProfileEvent.LoadMoreFavorites)
                            }
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 14.dp, bottom = 100.dp)
                    ) {
                        when (state.selectedTab) {
                            "我的菜谱" -> {
                                if (state.myRecipes.isEmpty()) {
                                    item {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 48.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("还没有创作过菜谱哦~", color = Color.Gray, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = onNavigateToCreateRecipe,
                                                colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                                                shape = RoundedCornerShape(20.dp)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("创作第一道菜谱", color = Color.White)
                                            }
                                        }
                                    }
                                } else {
                                    items(state.myRecipes, key = { it.id }) { recipe ->
                                        MyRecipeManageCard(
                                            recipe = recipe,
                                            orangeColor = orangeColor,
                                            onClick = { onNavigateToRecipeDetail(recipe.id.toString()) },
                                            onEditClick = { onNavigateToEditRecipe(recipe.id) },
                                            onDeleteClick = { onEvent(ProfileEvent.RequestDeleteRecipe(recipe)) }
                                        )
                                    }
                                }
                            }
                            "我的动态" -> {
                                if (state.myPosts.isEmpty()) {
                                    item { EmptyStateView("还没有发布过动态哦~") }
                                } else {
                                    items(state.myPosts, key = { it.id }) { post ->
                                        PostCard(
                                            post = post,
                                            onLikeClick = { onNavigateToPostDetail(post.id.toString()) },
                                            onCommentClick = { onNavigateToPostDetail(post.id.toString()) },
                                            likeIds = emptySet(),
                                            onCardClick = { onNavigateToPostDetail(post.id.toString()) }
                                        )
                                    }
                                }
                            }
                            "我的收藏" -> {
                                if (state.myFavorites.isEmpty()) {
                                    item { EmptyStateView("还没有收藏任何菜谱哦~") }
                                } else {
                                    items(state.myFavorites, key = { it.id }) { recipe ->
                                        Box(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        ) {
                                            RecipeCard(
                                                recipe = recipe,
                                                onClick = { onNavigateToRecipeDetail(recipe.id.toString()) },
                                                onFavoriteClick = { onEvent(ProfileEvent.ToggleFavorite(recipe.id)) },
                                                favoriteIds = state.myFavorites.map { it.id }.toSet()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = orangeColor)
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
private fun MyRecipeManageCard(
    recipe: Recipe,
    orangeColor: Color,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val (statusLabel, statusBg, statusColor) = when (recipe.status) {
        "DRAFT" -> Triple("草稿", Color(0xFFFFF8E1), Color(0xFFEF6C00))
        "REJECTED" -> Triple("已驳回", Color(0xFFFFEBEE), Color(0xFFD32F2F))
        else -> Triple("已发布", Color(0xFFE8F5E9), Color(0xFF2E7D32))
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = recipe.coverImageUrl.ifBlank { null },
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFEEEEEE))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = recipe.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(statusLabel, fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.Bold)
                    }
                    if (recipe.sourceOrigin == "ai_generated") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE3F2FD))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("AI", fontSize = 10.sp, color = Color(0xFF1565C0), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${recipe.category} · ${recipe.cookingTime}分钟 · ${recipe.likeCount}赞",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Column {
                IconButton(onClick = onEditClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑", tint = orangeColor, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "删除", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun StatsItem(
    value: String,
    label: String,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier
    ) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun EmptyStateView(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = Color.Gray, fontSize = 14.sp)
    }
}

@Composable
private fun ProfileToolChip(
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}
