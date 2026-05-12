package com.prictice.intelligentrecipe.ui.pantry

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PantryItemRow(
    item: UserPantry,
    onDeleteClick: () -> Unit
){
    //定义与后端字符串完全匹配的解析格式
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    //过期判断逻辑：mapper 在后端日期为 null 时返回 "未设置过期时间"，
    //此时直接跳过解析，避免 LocalDate.parse 抛 DateTimeParseException
    val parsedDate: LocalDate? = runCatching { LocalDate.parse(item.expireDate, formatter) }.getOrNull()
    val isExpiringSoon = parsedDate != null && parsedDate < LocalDate.now()

    val expireColor = if (isExpiringSoon) Color(0xFFE53935) else Color.Gray

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        //食材圆形图标
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ){
            AsyncImage(
                model = item.imageUrl.ifEmpty { " " },
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(36.dp).clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        //中间文字信息
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "数量：${item.quantity}", fontSize = 12.sp, color = Color.Gray)
        }

        // 右侧过期提示与删除按钮
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (isExpiringSoon) "已过期 ${item.expireDate}" else item.expireDate,
                fontSize = 12.sp,
                color = expireColor,
                fontWeight = if (isExpiringSoon) FontWeight.Bold else FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(4.dp))
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "删除", tint = Color.Gray, modifier = Modifier.size(18.dp))
            }
        }
    }
}