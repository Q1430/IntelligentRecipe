package com.prictice.intelligentrecipe.ui.post

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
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
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
    onNavigateToComments: (String) -> Unit // 跳转到评论区
){
    val orangeColor = Color(0xFFF28E2B)

    //用于控制搜索焦点和软键盘
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    //监听搜错模式，进入搜索时自动弹出键盘
    LaunchedEffect(state.isSearchMode) {
        if (state.isSearchMode){
            focusRequester.requestFocus()
        }
    }


    Scaffold(
        topBar = {
            Column(
                modifier = Modifier.background(Color.White)
            ) {
                // 使用 AnimatedContent 替换原有的静态 TopAppBar
                AnimatedContent(
                    targetState = state.isSearchMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                    },
                    label = "topBarAnimation"
                ) {isSearching ->
                    if (isSearching) {
                        //搜索状态
                        TopAppBar(
                            title = {
                                TextField(
                                    value = state.searchQuery,
                                    onValueChange = { onEvent(CommunityEvent.SearchQueryChanged(it)) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester),
                                    placeholder = { Text("搜索动态", fontSize = 15.sp) },
                                    singleLine = true,
                                    //让TextField透明化，融入TopAppBar
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions (
                                        onSearch = {
                                            keyboardController?.hide()
                                        }
                                    )
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = {
                                    //退出搜索模式
                                    onEvent(CommunityEvent.ToggleSearchMode)
                                    //清空搜索内容
                                    onEvent(CommunityEvent.SearchQueryChanged(""))
                                }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                                }
                            },
                            actions = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = {
                                        //点击x清空输入框内容
                                        onEvent(CommunityEvent.SearchQueryChanged(""))
                                    }) {
                                        Icon(Icons.Default.Clear, contentDescription = "清空")
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                        )
                    }else{
                        TopAppBar(
                            title = { Text("社区广场", fontWeight = FontWeight.Bold, fontSize = 18.sp)},
                            actions = {
                                IconButton(onClick = {
                                    onEvent(CommunityEvent.ToggleSearchMode)
                                }) {
                                    Icon(Icons.Default.Search, contentDescription = "搜索", tint = Color.Black)
                                }
                                IconButton(onClick = { /* 消息通知 */ }) {
                                    Icon(Icons.Default.NotificationsNone, contentDescription = "通知", tint = Color.Black)
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                        )
                    }
                }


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
                        onCommentClick = { onNavigateToComments(post.id.toString()) },
                        likeIds = state.likePostIds
                    )
                }
            }
        }
    }
}