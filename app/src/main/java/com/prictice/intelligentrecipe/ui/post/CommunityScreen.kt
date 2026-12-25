package com.prictice.intelligentrecipe.ui.post

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    state: CommunityState,
    onEvent: (CommunityEvent) -> Unit,
    onNavigateToCreatePost: () -> Unit,
    onNavigateToPostDetail: (String) -> Unit,
    onNavigateToUserSpace: (Long) -> Unit = {},
    onNavigateToRecipeDetail: (Long) -> Unit = {},
    onNavigateToNotifications: () -> Unit = {}
) {
    val orangeColor = Color(0xFFF28E2B)
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(state.isSearchMode) {
        if (state.isSearchMode) focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                AnimatedContent(
                    targetState = state.isSearchMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
                    },
                    label = "topBarAnimation"
                ) { isSearching ->
                    if (isSearching) {
                        TopAppBar(
                            title = {
                                TextField(
                                    value = state.searchQuery,
                                    onValueChange = { onEvent(CommunityEvent.SearchQueryChanged(it)) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester),
                                    placeholder = { Text("搜索动态标题或作者", fontSize = 15.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { onEvent(CommunityEvent.ToggleSearchMode) }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "退出搜索")
                                }
                            },
                            actions = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onEvent(CommunityEvent.SearchQueryChanged("")) }) {
                                        Icon(Icons.Default.Clear, contentDescription = "清空")
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                        )
                    } else {
                        TopAppBar(
                            title = { Text("美食社区", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                            actions = {
                                IconButton(onClick = { onEvent(CommunityEvent.ToggleSearchMode) }) {
                                    Icon(Icons.Default.Search, contentDescription = "搜索", tint = Color.Black)
                                }
                                IconButton(onClick = onNavigateToNotifications) {
                                    BadgedBox(
                                        badge = {
                                            if (state.unreadNotificationCount > 0) {
                                                Badge(containerColor = Color(0xFFE53935)) {
                                                    Text(
                                                        text = if (state.unreadNotificationCount > 99) "99+" else "${state.unreadNotificationCount}",
                                                        color = Color.White,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.NotificationsNone, contentDescription = "站内通知", tint = Color.Black)
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                        )
                    }
                }

                // 广场 / 关注 Tab
                if (!state.isSearchMode) {
                    val selectedIdx = state.tabs.indexOf(state.selectedTab).coerceAtLeast(0)
                    TabRow(
                        selectedTabIndex = selectedIdx,
                        containerColor = Color.White,
                        contentColor = orangeColor,
                        indicator = { positions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(positions[selectedIdx]),
                                color = orangeColor,
                                height = 3.dp
                            )
                        }
                    ) {
                        state.tabs.forEach { tab ->
                            Tab(
                                selected = state.selectedTab == tab,
                                onClick = { onEvent(CommunityEvent.TabSelected(tab)) },
                                text = {
                                    Text(
                                        text = tab,
                                        fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                        color = if (state.selectedTab == tab) orangeColor else Color.Gray
                                    )
                                }
                            )
                        }
                    }
                }

                // 仅在广场模式展示排序行
                if (!state.isSearchMode && state.selectedTab == "广场") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "排序规则",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.weight(1f)
                        )
                        state.sortOptions.forEach { sort ->
                            Text(
                                text = sort,
                                fontSize = 12.sp,
                                color = if (state.selectedSort == sort) orangeColor else Color.Gray,
                                fontWeight = if (state.selectedSort == sort) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .clickable { onEvent(CommunityEvent.SortSelected(sort)) }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFFF0F0F0))
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreatePost,
                containerColor = orangeColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 80.dp)
            ) {
                Icon(Icons.Default.Create, contentDescription = "发动态")
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = orangeColor)
            }
        } else if (state.posts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                val emptyText = when {
                    state.error != null -> state.error
                    state.selectedTab == "关注" -> "你还没有关注任何美食作者，去广场看看吧~"
                    else -> "暂无相关动态"
                }
                Text(text = emptyText, color = Color.Gray, fontSize = 14.sp)
            }
        } else {
            val listState = rememberLazyListState()
            val shouldLoadMore by remember {
                derivedStateOf {
                    val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                    val totalItems = listState.layoutInfo.totalItemsCount
                    lastVisibleItem != null && lastVisibleItem.index >= totalItems - 3
                }
            }

            LaunchedEffect(shouldLoadMore) {
                if (shouldLoadMore && !state.isLoadingMore && state.hasMoreData) {
                    onEvent(CommunityEvent.LoadMorePosts)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(state.posts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        onLikeClick = { onEvent(CommunityEvent.ToggleLike(post.id)) },
                        onCommentClick = { onNavigateToPostDetail(post.id.toString()) },
                        onCardClick = { onNavigateToPostDetail(post.id.toString()) },
                        onAuthorClick = onNavigateToUserSpace,
                        onRecipeClick = onNavigateToRecipeDetail,
                        likeIds = state.likePostIds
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
                            CircularProgressIndicator(color = orangeColor)
                        }
                    }
                }
            }
        }
    }
}
