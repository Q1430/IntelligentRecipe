package com.prictice.intelligentrecipe.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

/**
 * 个人中心主页
 *
 * 页面分为四块（自上而下）：
 *  1. 顶部资料区：头像 + 昵称 + 个性签名
 *  2. 统计数据区：获赞 / 关注 / 动态
 *  3. Tab 切换区：我的动态 / 我的收藏
 *  4. 列表内容区：根据 Tab 复用 PostCard / RecipeCard
 *
 * 所有"页面跳转"的入口（编辑资料、修改密码、查看帖子详情等）都通过函数参数回调，
 * 不在这里直接持有 NavController——保持 Composable 与导航解耦，便于单测和 Preview。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
    onEditClick: () -> Unit,                   //跳转到编辑资料页
    onChangePasswordClick: () -> Unit,         //跳转到修改密码页
    onLoggedOut: () -> Unit,                   //登出完成后跳转到登录页
    onNavigateToRecipeDetail: (String) -> Unit, //点击收藏菜谱卡片
    onNavigateToPostDetail: (String) -> Unit    //点击我的动态卡片
) {
    val orangeColor = Color(0xFFF28E2B)

    //监听一次性事件：登出成功 -> 通知导航层跳走
    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) {
            onLoggedOut()
        }
    }

    //顶部右上角"更多"菜单的展开/收起（纯 UI 状态，无需放进 ViewModel）
    var menuExpanded by remember { mutableStateOf(false) }

    //退出登录的二次确认弹窗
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
                    //编辑资料快捷入口
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑资料", tint = Color.Black)
                    }
                    //更多菜单（修改密码 / 退出登录）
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

        //首次加载且数据尚未到位时，整个页面展示一个 loading 圈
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

                    //头像（圆形裁剪；后端返回为空时给一个灰底占位）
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

                    //昵称（后端没设置时回退展示"用户名"）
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

                    //个性签名（用户没填则展示默认引导文案）
                    val displayBio = state.profile?.bio?.ifBlank { "这位用户很懒，还没有写个性签名~" }
                        ?: "这位用户很懒，还没有写个性签名~"
                    Text(
                        text = displayBio,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // === 2. 统计数据区 ===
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

                // === 3. Tab 切换区 ===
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

                // === 4. 列表内容区（根据 Tab 切换） ===
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF9F9F9))
                ) {
                    LazyColumn(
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
                                            //在个人中心暂不开放点赞/评论的二次操作，统一交给详情页处理
                                            onLikeClick = { onNavigateToPostDetail(post.id.toString()) },
                                            onCommentClick = { onNavigateToPostDetail(post.id.toString()) },
                                            likeIds = emptySet(),
                                            //点击整张卡片进入帖子详情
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
                                                //在收藏列表里点心 = 取消收藏（乐观更新交给 ViewModel）
                                                onFavoriteClick = {
                                                    onEvent(ProfileEvent.ToggleFavorite(recipe.id))
                                                },
                                                //当前列表里展示的都是已收藏菜谱，红心默认填充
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
}

/**
 * 统计数字小组件：上下结构（数字 + 标签）
 * 用 String 而非 Int，方便后端在数字超大时返回"1.2w"这类格式化文案
 */
@Composable
fun StatsItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

/**
 * 列表为空时的占位提示
 */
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
