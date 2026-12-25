package com.prictice.intelligentrecipe.ui.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.prictice.intelligentrecipe.ui.common.FullscreenImageViewerDialog

/**
 * 自适应图片网格：
 *   1 张 → 全宽矩形（高 200dp）
 *   2 张 → 两列正方形
 *   3+ 张 → 三列正方形，多行自动延伸
 *
 * @param imageUrls     全部图片 URL
 * @param maxDisplay    最多展示几张；超出的数量以 "+N" 角标显示在最后一格，默认全部展示
 * @param enablePreview 是否支持点击图片全屏缩放预览（帖子详情页开启，列表卡片默认关闭以免拦截卡片点击）
 */
@Composable
fun PostImageGrid(
    imageUrls: List<String>,
    maxDisplay: Int = imageUrls.size,
    enablePreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (imageUrls.isEmpty()) return

    var previewIndex by remember { mutableStateOf<Int?>(null) }
    previewIndex?.let { startIdx ->
        FullscreenImageViewerDialog(
            imageUrls = imageUrls,
            initialIndex = startIdx,
            onDismiss = { previewIndex = null }
        )
    }

    val displayUrls = imageUrls.take(maxDisplay)
    val remaining = imageUrls.size - displayUrls.size

    // 单张：全宽矩形，不需要网格
    if (displayUrls.size == 1) {
        AsyncImage(
            model = displayUrls.first(),
            contentDescription = "动态图片",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
                .then(
                    if (enablePreview) Modifier.clickable { previewIndex = 0 } else Modifier
                )
        )
        return
    }

    // 2 张用两列，3 张及以上用三列
    val columns = if (displayUrls.size == 2) 2 else 3
    val rows = displayUrls.chunked(columns)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        rows.forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowItems.forEachIndexed { colIdx, url ->
                    val globalIndex = rowIdx * columns + colIdx
                    val isLastCell = rowIdx == rows.lastIndex && colIdx == rowItems.lastIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .then(
                                if (enablePreview) Modifier.clickable { previewIndex = globalIndex } else Modifier
                            )
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = "动态图片",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // 最后一格叠加 "+N" 遮罩
                        if (isLastCell && remaining > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x99000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+$remaining",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                // 最后一行不满时补空白，保证其余格宽度对齐
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
