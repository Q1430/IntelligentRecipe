package com.prictice.intelligentrecipe.ui.common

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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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

/**
 * 通用二级楼中楼评论项组件（复用于帖子详情页与菜谱详情页）
 * 支持：二级回复、评论点赞、本人删除、举报、点击作者头像跳转公开主页
 */
@Composable
fun CommentThreadItem(
    comment: Comment,
    currentUserId: Long?,
    onAuthorClick: (Long) -> Unit,
    onReplyClick: (Comment) -> Unit,
    onLikeClick: (Long) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onReportClick: (Comment) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // 一级评论
        SingleCommentRow(
            comment = comment,
            isReply = false,
            currentUserId = currentUserId,
            orangeColor = orangeColor,
            onAuthorClick = onAuthorClick,
            onReplyClick = { onReplyClick(comment) },
            onLikeClick = { onLikeClick(comment.id) },
            onDeleteClick = { onDeleteClick(comment.id) },
            onReportClick = { onReportClick(comment) }
        )

        // 二级楼中楼回复列表
        if (comment.replies.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF7F7F7))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                comment.replies.forEach { reply ->
                    SingleCommentRow(
                        comment = reply,
                        isReply = true,
                        currentUserId = currentUserId,
                        orangeColor = orangeColor,
                        onAuthorClick = onAuthorClick,
                        onReplyClick = { onReplyClick(reply) },
                        onLikeClick = { onLikeClick(reply.id) },
                        onDeleteClick = { onDeleteClick(reply.id) },
                        onReportClick = { onReportClick(reply) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleCommentRow(
    comment: Comment,
    isReply: Boolean,
    currentUserId: Long?,
    orangeColor: Color,
    onAuthorClick: (Long) -> Unit,
    onReplyClick: () -> Unit,
    onLikeClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit
) {
    val avatarSize = if (isReply) 24.dp else 30.dp
    val isMine = currentUserId != null && comment.userId == currentUserId

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = comment.authorAvatar.ifBlank { null },
            contentDescription = comment.authorName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(Color(0xFFEEEEEE))
                .clickable(enabled = comment.userId > 0L) { onAuthorClick(comment.userId) }
        )
        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = comment.authorName,
                    fontSize = if (isReply) 12.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333),
                    modifier = Modifier.clickable(enabled = comment.userId > 0L) { onAuthorClick(comment.userId) }
                )
                if (isReply && !comment.replyToUserName.isNullOrBlank()) {
                    Text(
                        text = " 回复 @${comment.replyToUserName}",
                        fontSize = 11.sp,
                        color = orangeColor
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = comment.createdAt,
                    fontSize = 10.sp,
                    color = Color(0xFF9E9E9E)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = comment.content,
                fontSize = if (isReply) 13.sp else 14.sp,
                color = Color(0xFF222222),
                lineHeight = 20.sp,
                modifier = Modifier.clickable { onReplyClick() }
            )

            Spacer(modifier = Modifier.height(5.dp))

            // 评论底部操作栏：回复 / 点赞 / 删除或举报
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "回复",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onReplyClick() }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLikeClick() }
                ) {
                    Icon(
                        imageVector = if (comment.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "点赞评论",
                        tint = if (comment.isLiked) orangeColor else Color.Gray,
                        modifier = Modifier.size(13.dp)
                    )
                    if (comment.likeCount > 0) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${comment.likeCount}",
                            fontSize = 11.sp,
                            color = if (comment.isLiked) orangeColor else Color.Gray
                        )
                    }
                }

                if (isMine) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onDeleteClick() }
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "删除评论",
                            tint = Color(0xFF9E9E9E),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("删除", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onReportClick() }
                    ) {
                        Icon(
                            Icons.Default.Flag,
                            contentDescription = "举报评论",
                            tint = Color(0xFFBDBDBD),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("举报", fontSize = 11.sp, color = Color(0xFFBDBDBD))
                    }
                }
            }
        }
    }
}
