package com.prictice.intelligentrecipe.ui.pantry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.prictice.intelligentrecipe.domain.model.UserPantry

@Composable
fun PantryItemRow(
    item: UserPantry,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val locationLabel = when (item.storageLocation.uppercase()) {
        "FREEZER" -> "冷冻"
        "PANTRY" -> "常温"
        else -> "冷藏"
    }
    val locationBg = when (item.storageLocation.uppercase()) {
        "FREEZER" -> Color(0xFFE3F2FD)
        "PANTRY" -> Color(0xFFFFF8E1)
        else -> Color(0xFFE8F5E9)
    }
    val locationColor = when (item.storageLocation.uppercase()) {
        "FREEZER" -> Color(0xFF1565C0)
        "PANTRY" -> Color(0xFFEF6C00)
        else -> Color(0xFF2E7D32)
    }

    val (badgeText, badgeBg, badgeColor) = when (item.expiryStatus) {
        "EXPIRED" -> Triple(
            if (item.daysToExpire != null) "已过期 ${-item.daysToExpire} 天" else "已过期",
            Color(0xFFFFEBEE),
            Color(0xFFD32F2F)
        )
        "EXPIRING_SOON" -> Triple(
            when (item.daysToExpire) {
                0 -> "今日到期"
                null -> "即将过期"
                else -> "剩 ${item.daysToExpire} 天"
            },
            Color(0xFFFFF3E0),
            Color(0xFFE65100)
        )
        "FRESH" -> Triple(
            if (item.daysToExpire != null) "新鲜 · 剩 ${item.daysToExpire} 天" else "新鲜",
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32)
        )
        else -> Triple("未设保质期", Color(0xFFF5F5F5), Color(0xFF757575))
    }

    val quantityDisplay = if (item.unit.isNotBlank() && !item.quantity.endsWith(item.unit)) {
        "${item.quantity} ${item.unit}"
    } else {
        item.quantity
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable { onEditClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = item.imageUrl.ifEmpty { " " },
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(locationBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = locationLabel,
                        fontSize = 10.sp,
                        color = locationColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "数量：$quantityDisplay", fontSize = 12.sp, color = Color.Gray)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 10.sp,
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "编辑",
                    tint = Color(0xFF9E9E9E),
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "删除",
                    tint = Color(0xFF9E9E9E),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
