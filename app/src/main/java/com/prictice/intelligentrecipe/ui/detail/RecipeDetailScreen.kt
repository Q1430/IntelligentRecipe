package com.prictice.intelligentrecipe.ui.detail

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.prictice.intelligentrecipe.domain.model.Recipe

@Composable
fun RecipeDetailScreen(
    state: RecipeDetailState,
    onEvent:(RecipeDetailEvent) ->Unit,
    onBackClick:() ->Unit
){
    val scrollState = rememberScrollState()
    val orangeColor = Color(0xFFF28E2B)
    val lightOrangeBg = Color(0xFFFFF3E0)

    Box(modifier = Modifier.fillMaxSize()) {

        // ⭐️ 根据加载状态切换 UI
        if (state.isLoading) {
            // 加载中动画：全屏居中显示橙色 Loading
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = orangeColor)
            }
        } else {
            // 底层：封面图作为固定背景，不随滚动
            AsyncImage(
                model = state.recipe?.coverImageUrl ?: "",
                contentDescription = "封面图",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )

            // 中层：滚动内容（顶部留出透明区域露出封面，下方为白色内容面板）
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // 透明占位符，让封面图在内容上方可见
                Spacer(modifier = Modifier.height(260.dp))

                //白色内容面板
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            color = Color(0xFFF9F9F9),
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                        )
                        .padding(top = 24.dp, start = 5.dp, end = 5.dp)
                ) {
                    //标题
                    Text(
                        text = state.recipe?.title ?: "未知食谱",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    //作者管信息与关注按钮,均为假数据
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()

                    ) {
                        //TODO("作者信息，目前仅考虑系统上传，不考虑用户上传食谱")
                        AsyncImage(
                            model = "",
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("关注", fontSize = 12.sp)
                        }
                    }

                    //ai营养分析卡片
                    //TODO("后边考虑关于ai分析是否应该做一个弹窗，这里暂时只用一个小卡片")
                    Card(
                        colors = CardDefaults.cardColors(containerColor = lightOrangeBg),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // AI 标题
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = "AI",
                                    tint = orangeColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "AI 营养分析",
                                    fontWeight = FontWeight.Bold,
                                    color = orangeColor,
                                    fontSize = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // 四个指标数据
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                NutritionItem(
                                    (state.aiAnalysis?.calories ?: "未知").toString(),
                                    "大卡",
                                    "热量",
                                    orangeColor
                                )
                                NutritionItem(
                                    state.aiAnalysis?.protein ?: "未知",
                                    "",
                                    "蛋白质",
                                    orangeColor
                                )
                                NutritionItem(state.aiAnalysis?.fat ?: "未知", "", "脂肪", orangeColor)
                                NutritionItem(state.aiAnalysis?.carbs ?: "未知", "", "碳水", orangeColor)
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = orangeColor.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // AI 建议
                            Text(
                                text = state.aiAnalysis?.healthTips
                                    ?: "“这道菜富含优质蛋白和脂肪，适合需要高能量补充的人群，但减肥期间建议少吃。”",
                                fontSize = 13.sp,
                                color = Color(0xFF8D6E63), // 深棕色字体
                                lineHeight = 20.sp
                            )
                        }
                    }

                    // --- 食材清单 Header ---
                    Text(
                        text = "食材清单",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF2C2C2C), // 深灰色标题
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // --- 食材列表内容区域 ---
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFFF9F9F9), // 极其清爽的浅灰白色底
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val ingredientsList = state.recipe?.ingredients ?: emptyList()

                        ingredientsList.forEachIndexed { index, ingredient ->
                            val (name, amount, note) = ingredient

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 左侧：食材名称
                                Text(
                                    text = name,
                                    fontSize = 16.sp,
                                    color = Color(0xFF424242),
                                    modifier = Modifier.weight(1f) // 占据剩余空间，把右边挤过去
                                )

                                // 右侧：用量与备注组合在一起
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = amount,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )

                                    //TODO: "备注目前为空，后边改下数据库"
//                            // 如果有备注，紧跟在用量后面，并缩小字号调浅颜色
//                            if (note.isNotEmpty()) {
//                                Spacer(modifier = Modifier.width(6.dp))
//                                Text(
//                                    text = "($note)",
//                                    fontSize = 13.sp,
//                                    color = Color(0xFF9E9E9E) // 浅灰色辅助说明
//                                )
//                            }
                                }
                            }

                            // 分割线（优雅的细线，并且最后一条食材下面不显示分割线）
                            if (index < ingredientsList.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                    thickness = 1.dp, // 修复了你原来 32.dp 的巨型分割线
                                    color = Color(0xFFEEEEEE) // 极浅的灰色
                                )
                            }
                        }
                    }

                    // --- 烹饪步骤 Header ---
                    Text(
                        text = "烹饪步骤",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF2C2C2C), // 深灰色标题
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // --- 烹饪步骤内容区域 ---
                    // 使用与食材清单一致的浅灰白底色和圆角，保持视觉统一
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFFF9F9F9), // 极其清爽的浅灰白色底
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val instructionsList = state.recipe?.instructions ?: emptyList()

                        instructionsList.forEachIndexed { index, step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                // ⚠️ 关键点：使用 Top 对齐。这样当右侧步骤文字有多行时，左侧的序号依然稳稳停在第一行的位置
                                verticalAlignment = Alignment.Top
                            ) {
                                // 左侧：更精致的序号标识
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(
                                            color = orangeColor.copy(alpha = 0.15f), // 柔和的半透明橙色底
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        color = orangeColor, // 亮橙色字体
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                // 右侧：步骤文字
                                Text(
                                    text = step,
                                    fontSize = 16.sp,
                                    color = Color(0xFF424242), // 柔和的深灰黑，适合长文阅读
                                    lineHeight = 26.sp, // 增加行高，让长句子不拥挤
                                    modifier = Modifier.weight(1f) // 占满剩余宽度，自动换行
                                )
                            }

                            // 步骤之间的分割线
                            if (index < instructionsList.size - 1) {
                                HorizontalDivider(
                                    // ⚠️ 关键细节：start 设置为 44.dp，让分割线只在文字下方划过，不穿过序号下方，视觉更干净
                                    modifier = Modifier.padding(start = 44.dp, end = 4.dp),
                                    thickness = 1.dp,
                                    color = Color(0xFFEEEEEE)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 顶层：悬浮操作栏（最后声明 = 在最上层，优先接收触摸事件）
        // ⭐️ 保持在 if-else 的外面！这样加载时依然可以点击返回键！
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp), // 避开状态栏
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            //返回
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
                    .size(40.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = Color.White
                )
            }
            //右侧按钮组
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = {/*分享*/ },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "分享",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = { onEvent(RecipeDetailEvent.ToggleFavorite) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .size(40.dp)
                ) {
                    val icon =
                        if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder
                    val tint = if (state.isFavorite) Color.Red else Color.White
                    Icon(
                        icon,
                        contentDescription = "收藏",
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}