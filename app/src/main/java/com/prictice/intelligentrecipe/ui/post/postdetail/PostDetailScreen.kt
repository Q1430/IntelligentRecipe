package com.prictice.intelligentrecipe.ui.post.postdetail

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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.ui.post.PostImageGrid
import com.prictice.intelligentrecipe.ui.post.buildHashtagText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    state: PostDetailState,
    onEvent: (PostDetailEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToRecipeDetail: (String) -> Unit = {}
) {
    val orangeColor = Color(0xFFF28E2B)

    // 加载中且无数据时显示全屏转圈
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = post.authorAvatar.ifEmpty { "" },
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
                    OutlinedButton(
                        onClick = { },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, orangeColor),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = orangeColor),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("关注", fontSize = 13.sp)
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多", tint = Color.Gray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        // 底部评论输入栏
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = { onEvent(PostDetailEvent.InputChanged(it)) },
                        placeholder = { Text("说说你的看法…", fontSize = 14.sp, color = Color.Gray) },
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
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "发送",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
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
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            // 1. 帖子标题 + 正文
            item {
                PostDetailContent(post = post, orangeColor = orangeColor)
            }

            // 2. 图片区：详情页展示全部图片
            if (post.imageUrls.isNotEmpty()) {
                item {
                    PostImageGrid(
                        imageUrls = post.imageUrls,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // 3. 关联菜谱卡片
            if (post.relatedRecipeId != null) {
                item {
                    RelatedRecipeCard(
                        recipeId = post.relatedRecipeId,
                        orangeColor = orangeColor,
                        onNavigate = { onNavigateToRecipeDetail(post.relatedRecipeId.toString()) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // 4. 元数据行：位置 + 点赞互动
            item {
                PostMetaRow(
                    post = post,
                    orangeColor = orangeColor,
                    onLikeClick = { onEvent(PostDetailEvent.ToggleLike) }
                )
            }

            // 5. 评论排序头
            item {
                CommentSortHeader(
                    totalCount = state.comments.size,
                    selectedSort = state.selectedCommentSort,
                    orangeColor = orangeColor,
                    onSortSelected = { onEvent(PostDetailEvent.CommentSortSelected(it)) }
                )
            }

            // 6. 评论列表
            if (state.comments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("还没有评论，快来抢沙发吧~", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                items(state.comments, key = { it.id }) { comment ->
                    PostDetailCommentItem(comment = comment)
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color(0xFFF0F0F0)
                    )
                }
            }
        }
    }
}

// 帖子主体内容
@Composable
private fun PostDetailContent(post: Post, orangeColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // 标题（加粗展示）
        if (post.title.isNotBlank()) {
            Text(
                text = post.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        // 正文：hashtag 高亮，不限行数
        Text(
            text = buildHashtagText(post.content, orangeColor),
            fontSize = 15.sp,
            lineHeight = 24.sp,
            color = Color(0xFF333333)
        )
    }
}

// 关联菜谱卡片
@Composable
private fun RelatedRecipeCard(recipeId: Long, orangeColor: Color, onNavigate: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onNavigate() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = "菜谱",
                tint = orangeColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("关联菜谱", fontSize = 12.sp, color = orangeColor, fontWeight = FontWeight.Bold)
                Text("点击查看关联菜谱详情", fontSize = 13.sp, color = Color(0xFF666666))
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "进入",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// 元数据行：位置 + 点赞/浏览数
@Composable
private fun PostMetaRow(post: Post, orangeColor: Color, onLikeClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = "位置",
                    tint = Color.Gray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text("发布于 未知", fontSize = 12.sp, color = Color.Gray)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onLikeClick() }
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = if (post.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                    contentDescription = "点赞",
                    tint = if (post.isLiked) orangeColor else Color(0xFF999999),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${post.likeCount} 赞 · ${post.viewCount} 浏览",
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFFF0F0F0))
    }
}

// 评论区排序头
@Composable
private fun CommentSortHeader(
    totalCount: Int,
    selectedSort: String,
    orangeColor: Color,
    onSortSelected: (String) -> Unit
) {
    val sortOptions = listOf("正序", "倒序")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "共 $totalCount 条回复",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.weight(1f)
        )
        sortOptions.forEach { sort ->
            Text(
                text = sort,
                fontSize = 12.sp,
                color = if (selectedSort == sort) orangeColor else Color.Gray,
                fontWeight = if (selectedSort == sort) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clickable { onSortSelected(sort) }
                    .padding(horizontal = 8.dp)
            )
        }
    }
}

// 评论条目
@Composable
private fun PostDetailCommentItem(comment: Comment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = comment.authorAvatar.ifEmpty { "" },
            contentDescription = "头像",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFEEEEEE))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = comment.authorName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = comment.content,
                fontSize = 14.sp,
                color = Color(0xFF333333),
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(comment.createdAt, fontSize = 11.sp, color = Color.Gray)
        }
        Icon(
            imageVector = Icons.Outlined.ThumbUp,
            contentDescription = "点赞",
            tint = Color(0xFFBBBBBB),
            modifier = Modifier
                .size(16.dp)
                .padding(top = 2.dp)
        )
    }
}
