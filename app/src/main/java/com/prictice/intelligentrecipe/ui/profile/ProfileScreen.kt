package com.prictice.intelligentrecipe.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.ui.home.RecipeCard
import com.prictice.intelligentrecipe.ui.post.PostCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
    onEditClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onLoggedOut: () -> Unit,
    onNavigateToRecipeDetail: (String) -> Unit,
    onNavigateToPostDetail: (String) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)

    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) {
            onLoggedOut()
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个人中心", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                actions = {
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
                    Spacer(modifier = Modifier.height(16.dp))

                    AsyncImage(
                        model = state.profile?.avatarUrl?.takeIf { it.isNotBlank() },
                        contentDescription = "头像",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEEEEEE))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val displayName = state.profile?.let { p ->
                        p.nickname.ifBlank { p.username }
                    } ?: "未登录用户"
                    Text(
                        text = displayName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val displayBio = state.profile?.bio?.ifBlank { "这位用户很懒，还没有写个性签名~" }
                        ?: "这位用户很懒，还没有写个性签名~"
                    Text(
                        text = displayBio,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatsItem(value = state.likesCount, label = "获赞")
                    StatsItem(value = state.followingCount, label = "关注")
                    StatsItem(value = state.postsCount, label = "动态")
                }

                Spacer(modifier = Modifier.height(24.dp))

                TabRow(
                    selectedTabIndex = state.tabs.indexOf(state.selectedTab),
                    containerColor = Color.White,
                    contentColor = orangeColor,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(
                                tabPositions[state.tabs.indexOf(state.selectedTab)]
                            ),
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
                                    fontSize = 15.sp,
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
                                "我的动态" -> {
                                    if (state.hasMorePosts) {
                                        onEvent(ProfileEvent.LoadMorePosts)
                                    }
                                }
                                "我的收藏" -> {
                                    if (state.hasMoreFavorites) {
                                        onEvent(ProfileEvent.LoadMoreFavorites)
                                    }
                                }
                            }
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
                    ) {
                        when (state.selectedTab) {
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
                                            modifier = Modifier.padding(
                                                horizontal = 16.dp,
                                                vertical = 8.dp
                                            )
                                        ) {
                                            RecipeCard(
                                                recipe = recipe,
                                                onClick = { onNavigateToRecipeDetail(recipe.id.toString()) },
                                                onFavoriteClick = {
                                                    onEvent(ProfileEvent.ToggleFavorite(recipe.id))
                                                },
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
fun StatsItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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