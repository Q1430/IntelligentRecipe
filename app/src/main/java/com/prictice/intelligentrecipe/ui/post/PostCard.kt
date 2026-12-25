package com.prictice.intelligentrecipe.ui.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.Post

internal fun buildHashtagText(content: String, hashtagColor: Color) = buildAnnotatedString {
    val regex = Regex("#[^#\\s]+#?")
    var lastIndex = 0
    for (match in regex.findAll(content)) {
        append(content.substring(lastIndex, match.range.first))
        withStyle(SpanStyle(color = hashtagColor, fontWeight = FontWeight.Bold)) {
            append(match.value)
        }
        lastIndex = match.range.last + 1
    }
    if (lastIndex < content.length) {
        append(content.substring(lastIndex))
    }
}

@Composable
fun PostCard(
    post: Post,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    likeIds: Set<Long>,
    onCardClick: () -> Unit = {},
    onAuthorClick: (Long) -> Unit = {},
    onRecipeClick: (Long) -> Unit = {}
) {
    val orangeColor = Color(0xFFF28E2B)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // 头部：点击头像或昵称可进入作者公开主页
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(enabled = post.authorId != null) {
                post.authorId?.let { onAuthorClick(it) }
            }
        ) {
            AsyncImage(
                model = post.authorAvatar.ifEmpty { null },
                contentDescription = "头像",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEEEEE))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                Spacer(modifier = Modifier.height(2.dp))
                Text(post.createdAt, fontSize = 12.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (post.title.isNotBlank() && post.title != "无标题") {
            Text(
                text = post.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        // 正文
        Text(
            text = buildHashtagText(post.content, orangeColor),
            fontSize = 14.sp,
            lineHeight = 21.sp,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
            color = Color(0xFF333333)
        )

        // 图片区
        if (post.imageUrls.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            PostImageGrid(imageUrls = post.imageUrls, maxDisplay = 3)
        }

        // 关联参考菜谱条（跟做交作业）
        if (post.relatedRecipeId != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF8F0))
                    .clickable { onRecipeClick(post.relatedRecipeId) }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                if (!post.relatedRecipeCover.isNullOrBlank()) {
                    AsyncImage(
                        model = post.relatedRecipeCover,
                        contentDescription = post.relatedRecipeTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                } else {
                    Icon(
                        Icons.Default.RestaurantMenu,
                        contentDescription = null,
                        tint = orangeColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "参考菜谱：${post.relatedRecipeTitle ?: "#${post.relatedRecipeId}"}",
                    fontSize = 12.sp,
                    color = orangeColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 底部互动区：点赞 / 评论 / 浏览
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ActionItem(
                icon = if (post.isLiked || likeIds.contains(post.id)) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                tint = if (post.isLiked || likeIds.contains(post.id)) orangeColor else Color(0xFF999999),
                count = post.likeCount,
                onClick = onLikeClick
            )
            ActionItem(
                icon = Icons.Default.ChatBubbleOutline,
                tint = Color(0xFF999999),
                count = post.commentCount,
                onClick = onCommentClick
            )
            ActionItem(
                icon = Icons.Default.Visibility,
                tint = Color(0xFF999999),
                count = post.viewCount,
                onClick = onCardClick
            )
        }
    }

    HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp)
}

@Composable
private fun ActionItem(
    icon: ImageVector,
    tint: Color,
    count: Int?,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 2.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        if (count != null && count > 0) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(count.toString(), fontSize = 12.sp, color = Color(0xFF999999))
        }
    }
}
