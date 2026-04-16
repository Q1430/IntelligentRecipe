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
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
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

// 解析内容中的 #...# hashtag，渲染为指定颜色加粗，其余为普通样式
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
    onCardClick: () -> Unit = {},   // 点击整张卡片跳转详情，默认空操作（兼容 ProfileScreen）
) {
    val orangeColor = Color(0xFFF28E2B)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // 头部：头像 + 昵称/时间列 + 展开图标
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = post.authorAvatar.ifEmpty { "" },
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
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = "更多",
                tint = Color(0xFFBBBBBB),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 正文：hashtag 高亮，最多 6 行
        Text(
            text = buildHashtagText(post.content, orangeColor),
            fontSize = 15.sp,
            lineHeight = 22.sp,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
            color = Color(0xFF333333)
        )

        // 图片区：社区广场最多显示前 3 张，超出部分以 "+N" 角标标记
        if (post.imageUrls.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            PostImageGrid(imageUrls = post.imageUrls, maxDisplay = 3)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 底部互动区：点赞数、评论/浏览数、分享（左对齐）
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ActionItem(
                icon = if (post.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                tint = if (post.isLiked) orangeColor else Color(0xFF999999),
                count = post.likeCount,
                onClick = onLikeClick
            )
            ActionItem(
                icon = Icons.Default.Visibility,
                tint = Color(0xFF999999),
                count = post.viewCount,
                onClick = onCommentClick
            )
            ActionItem(
                icon = Icons.Default.ChatBubbleOutline,
                tint = Color(0xFF999999),
                count = post.likeCount,
                onClick = {}
            )
            ActionItem(
                icon = Icons.Default.Share,
                tint = Color(0xFF999999),
                count = null,
                onClick = {}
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
