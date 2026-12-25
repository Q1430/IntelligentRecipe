package com.prictice.intelligentrecipe.ui.social.userspace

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.ui.common.ReportDialog
import com.prictice.intelligentrecipe.ui.post.PostCard
import com.prictice.intelligentrecipe.ui.social.follow.FollowTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSpaceScreen(
    state: UserSpaceState,
    onEvent: (UserSpaceEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToFollowList: (userId: Long, tab: String) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(UserSpaceEvent.DismissMessage)
        }
    }

    state.reportTarget?.let { target ->
        ReportDialog(
            target = target,
            isSubmitting = state.isReporting,
            onDismiss = { onEvent(UserSpaceEvent.DismissReport) },
            onSubmit = { reason, desc -> onEvent(UserSpaceEvent.SubmitReport(reason, desc)) }
        )
    }

    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            val total = listState.layoutInfo.totalItemsCount
            last != null && total > 0 && last.index >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore, state.selectedTab) {
        val hasMore = when (state.selectedTab) {
            UserSpaceTab.POSTS -> state.hasMorePosts
            UserSpaceTab.RECIPES -> state.hasMoreRecipes
        }
        if (shouldLoadMore && hasMore && !state.isLoadingContent && !state.isLoadingMore) {
            onEvent(UserSpaceEvent.LoadMore)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.profile?.let { it.nickname.ifBlank { it.username } } ?: "用户主页",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.Black)
                    }
                },
                actions = {
                    if (!state.isSelf && state.profile != null) {
                        IconButton(onClick = { onEvent(UserSpaceEvent.OpenReportUser) }) {
                            Icon(Icons.Default.Flag, contentDescription = "举报用户", tint = Color.Gray)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF9F9F9)
    ) { paddingValues ->
        if (state.isLoadingProfile && state.profile == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = orangeColor)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // 头部资料卡
                item {
                    val profile = state.profile
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = profile?.avatarUrl?.takeIf { it.isNotBlank() },
                            contentDescription = "头像",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEEEEEE))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = profile?.let { it.nickname.ifBlank { it.username } } ?: "未知用户",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = profile?.bio?.ifBlank { "这位厨友很神秘，还没有留下简介~" }
                                ?: "这位厨友很神秘，还没有留下简介~",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(40.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    onNavigateToFollowList(state.userId, FollowTab.FOLLOWERS.key)
                                }
                            ) {
                                Text(
                                    text = "${profile?.followerCount ?: 0}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text("粉丝", fontSize = 12.sp, color = Color.Gray)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    onNavigateToFollowList(state.userId, FollowTab.FOLLOWING.key)
                                }
                            ) {
                                Text(
                                    text = "${profile?.followingCount ?: 0}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text("关注", fontSize = 12.sp, color = Color.Gray)
                            }
                        }

                        if (!state.isSelf && profile != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            if (profile.isFollowing) {
                                OutlinedButton(
                                    onClick = { onEvent(UserSpaceEvent.ToggleFollow) },
                                    enabled = !state.isFollowSubmitting,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, Color(0xFFBDBDBD)),
                                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 6.dp)
                                ) {
                                    Text("已关注", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                }
                            } else {
                                Button(
                                    onClick = { onEvent(UserSpaceEvent.ToggleFollow) },
                                    enabled = !state.isFollowSubmitting,
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 6.dp)
                                ) {
                                    Text("+ 关注", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Tab 切换：Ta 的动态 / Ta 的菜谱
                item {
                    val tabs = UserSpaceTab.entries
                    val selectedIdx = tabs.indexOf(state.selectedTab).coerceAtLeast(0)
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
                        tabs.forEach { tab ->
                            Tab(
                                selected = state.selectedTab == tab,
                                onClick = { onEvent(UserSpaceEvent.SelectTab(tab)) },
                                text = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 14.sp,
                                        fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                        color = if (state.selectedTab == tab) orangeColor else Color.Gray
                                    )
                                }
                            )
                        }
                    }
                }

                if (state.isLoadingContent) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = orangeColor)
                        }
                    }
                } else {
                    when (state.selectedTab) {
                        UserSpaceTab.POSTS -> {
                            if (state.posts.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 56.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Ta 还没有发布动态~", fontSize = 14.sp, color = Color.Gray)
                                    }
                                }
                            } else {
                                items(state.posts, key = { "post_${it.id}" }) { post ->
                                    PostCard(
                                        post = post,
                                        likeIds = state.likedPostIds,
                                        onLikeClick = { onEvent(UserSpaceEvent.TogglePostLike(post.id)) },
                                        onCommentClick = { onNavigateToPostDetail(post.id) },
                                        onCardClick = { onNavigateToPostDetail(post.id) },
                                        onRecipeClick = { recipeId -> onNavigateToRecipeDetail(recipeId) }
                                    )
                                }
                            }
                        }
                        UserSpaceTab.RECIPES -> {
                            if (state.recipes.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 56.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Ta 还没有公开发布菜谱~", fontSize = 14.sp, color = Color.Gray)
                                    }
                                }
                            } else {
                                items(state.recipes, key = { "recipe_${it.id}" }) { recipe ->
                                    UserRecipeRowCard(
                                        recipe = recipe,
                                        onClick = { onNavigateToRecipeDetail(recipe.id) }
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
                            CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserRecipeRowCard(
    recipe: Recipe,
    onClick: () -> Unit
) {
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
                Text(
                    text = recipe.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (recipe.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = recipe.description,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${recipe.category} · ${recipe.difficulty} · ${recipe.cookingTime}分钟 · ${recipe.likeCount}赞",
                    fontSize = 11.sp,
                    color = Color(0xFF9E9E9E)
                )
            }
        }
    }
}
