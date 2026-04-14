package com.prictice.intelligentrecipe.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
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
    onNavigateToRecipeDetail: (String) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个人中心", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                actions = {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑资料", tint = Color.Black)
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
                // === 1. 头部资料区 ===
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // 头像 (超大圆角)
                    AsyncImage(
                        model = state.profile?.avatarUrl?.ifEmpty { "https://via.placeholder.com/200" },
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEEEEEE))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 昵称
                    Text(
                        text = state.profile?.nickname ?: "美食达人小王",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 个性签名
                    Text(
                        text = "发现生活的小美好，分享每一份热爱。",//TODO("暂时写死")
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // === 2. 统计数据区 ===
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatsItem(value = state.likesCount, label = "获赞")
                    StatsItem(value = state.followingCount, label = "关注")
                    StatsItem(value = state.postsCount, label = "动态")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // === 3. Tab 切换区 ===
                TabRow(
                    selectedTabIndex = state.tabs.indexOf(state.selectedTab),
                    containerColor = Color.White,
                    contentColor = orangeColor,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[state.tabs.indexOf(state.selectedTab)]),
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

                // === 4. 列表内容区 (复用之前的卡片) ===
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF9F9F9))) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
                    ) {
                        if (state.selectedTab == "我的动态") {
                            // 渲染帖子列表
                            if (state.myPosts.isEmpty()) {
                                item { EmptyStateView("还没有发布过动态哦~") }
                            } else {
                                items(state.myPosts, key = { it.id }) { post ->
                                    PostCard(
                                        post = post,
                                        onLikeClick = { /* 点赞回调 */ },
                                        onCommentClick = { /* 评论回调 */ },
                                        likeIds = state.myLikes.map { it.id }.toMutableSet()
                                    )
                                }
                            }
                        } else if (state.selectedTab == "我的收藏") {
                            // 渲染菜谱收藏列表 (注意：因为 RecipeCard 原本是为双列 Grid 设计的，
                            // 在这里我们可以通过 padding 让它在 Column 里也能优雅展示单列，或者单独写个横向小卡片)
                            if (state.myFavorites.isEmpty()) {
                                item { EmptyStateView("还没有收藏任何菜谱哦~") }
                            } else {
                                items(state.myFavorites, key = { it.id }) { recipe ->
                                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                        RecipeCard(
                                            recipe = recipe,
//                                            isFavorite = true, // 在收藏列表里，它默认就是红心
                                            onClick = { onNavigateToRecipeDetail(recipe.id.toString()) },
                                            // 👇 修改这里，把事件发给 ViewModel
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
                }
            }
        }
    }
}

// 抽取的小组件：统计数字项
@Composable
fun StatsItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

// 抽取的小组件：空状态提示
@Composable
fun EmptyStateView(message: String) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(top = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = Color.Gray, fontSize = 14.sp)
    }
}