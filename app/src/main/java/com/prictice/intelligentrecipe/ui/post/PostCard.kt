package com.prictice.intelligentrecipe.ui.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.Post

@Composable
fun PostCard(
    post: Post,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    likeIds:Set<Long>,

){
    val orangeColor = Color(0xFFF28E2B)

    Card (
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ){
        Column(modifier = Modifier.padding(16.dp)) {
            // 1. 头部：头像、昵称、时间
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = post.authorAvatar.ifEmpty { "" }, //默认头像
                    contentDescription = "头像",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFEEEEEE))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = post.authorName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = post.createdAt, fontSize = 12.sp, color = Color.Gray)
                }
                // 右上角可选加个关注按钮或三个点更多菜单
            }

            Spacer(modifier = Modifier.height(12.dp))

            //文本内容
            Text(
                text = post.content,
                fontSize = 15.sp,
                color = Color(0xFF333333),
                lineHeight = 22.sp,
                maxLines = 4, // 限制最多显示4行，多余显示省略号
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))


            // 3. 图片展示区 (根据图片数量动态布局)
            if (post.imageUrls.isNotEmpty()) {
                if (post.imageUrls.size == 1) {
                    // 单图铺满
                    AsyncImage(
                        model = post.imageUrls.first(),
                        contentDescription = "动态图片",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    // 多图网格 (这里使用高度固定的简易网格，每行最多3张)

                    val rowCount = (post.imageUrls.size) / 3
                    val gridHeight = (rowCount * 110).dp//网格高度

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(gridHeight),
                        userScrollEnabled = false // 禁用内部滚动，跟随外部 LazyColumn 滚动
                    ) {
                        items(post.imageUrls) { img ->
                            AsyncImage(
                                model = img,
                                contentDescription = "动态图片",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(1f) // 1:1 正方形
                                    .clip(RoundedCornerShape(6.dp))

                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            //底部互动区：点赞、评论、分享
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 点赞按钮
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLikeClick() }.padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (likeIds.contains(post.id)) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "点赞",
                        tint = if (post.isLiked) orangeColor else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (post.likeCount > 0) post.likeCount.toString() else "点赞",
                        fontSize = 13.sp,
                        color = if (post.isLiked) orangeColor else Color.Gray
                    )
                }
                // 评论按钮
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onCommentClick() }.padding(4.dp)
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = "评论", tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "评论",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                // 分享按钮
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { /* 触发分享 */ }.padding(4.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "分享", tint = Color.Gray, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}