package com.prictice.intelligentrecipe.ui.post

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    state: CommunityState,
    onEvent: (CommunityEvent) -> Unit,
    onNavigateToCreatePost: () -> Unit,
    onNavigateToComments: (String) -> Unit // 跳转到评论区
){
    val orangeColor = Color(0xFFF28E2B)

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier.background(Color.White)
            ) {
                TopAppBar(
                    title = { Text("社区广场", fontWeight = FontWeight.Bold, fontSize = 18.sp)},
                    actions = {
                        IconButton(onClick = {/*搜索*/}) {
                            Icon(Icons.Default.Search, contentDescription = "搜索", tint = Color.Black)
                        }
                        IconButton(onClick = { /* 消息通知 */ }) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = "通知", tint = Color.Black)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )

                //选项卡TabRow
                TabRow(
                    selectedTabIndex = state.tabs.indexOf(state.selectedTab),
                    containerColor = Color.White,
                    contentColor = orangeColor,
                    indicator = {tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[state.tabs.indexOf(state.selectedTab)]),
                            color = orangeColor,
                            height = 3.dp
                        )
                    },
                    divider = { HorizontalDivider(color = Color(0xFFF0F0F0)) }
                ){

                    state.tabs.forEach { tab ->
                        Tab(
                            selected = state.selectedTab == tab,
                            onClick = { onEvent(CommunityEvent.TabSelected(tab)) },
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
            }
        },
        //右下角悬浮按钮
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreatePost,
                containerColor = orangeColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 80.dp) // 防底部导航栏遮挡
            ) {
                Icon(Icons.Default.Create, contentDescription = "发动态")
            }
        },
        containerColor = Color(0xFFF9F9F9) // 极浅的灰色背景，让白色卡片更立体
    ) { paddingValues ->

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                CircularProgressIndicator(color = orangeColor)
            }
        }else{
            LazyColumn (
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
            ){
                items(state.posts, key = {it.id}) { post ->
                    PostCard(
                        post = post,
                        onLikeClick = { onEvent(CommunityEvent.ToggleLike(post.id)) },
                        onCommentClick = { onNavigateToComments(post.id) }
                    )
                }
            }
        }


    }
}