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
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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

    AsyncImage(
        model = state.recipe?.coverImageUrl?:"", //
        contentDescription = "封面图",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
        )

    //顶部悬浮操作栏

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
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
        }
        //右侧按钮组
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = {/*分享*/},
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
                    .size(40.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = "分享", tint = Color.White, modifier = Modifier.size(20.dp))
            }

            IconButton(
                onClick = { onEvent(RecipeDetailEvent.ToggleFavorite) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
                    .size(40.dp)
            ) {
                val icon = if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder
                val tint = if (state.isFavorite) Color.Red else Color.White
                Icon(icon, contentDescription = "收藏", tint = tint, modifier = Modifier.size(20.dp))
            }
        }
    }

    //滚动内容区域，
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        //透明占位符，把内容推到图片下方
        Spacer(modifier = Modifier.height(260.dp))

        //白色内容面板

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.White,
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                )
                .padding(24.dp)
        ) {
            //标题
            Text(
                text = state.recipe?.title?:"未知食谱",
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
                    model = "" ,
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
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = orangeColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI 营养分析", fontWeight = FontWeight.Bold, color = orangeColor, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 四个指标数据
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NutritionItem((state.aiAnalysis?.calories ?: "未知").toString(), "大卡", "热量", orangeColor)
                    NutritionItem(state.aiAnalysis?.protein?:"未知", "", "蛋白质", orangeColor)
                    NutritionItem(state.aiAnalysis?.fat?:"未知", "", "脂肪", orangeColor)
                    NutritionItem(state.aiAnalysis?.carbs?:"未知", "", "碳水", orangeColor)
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = orangeColor.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))

                // AI 建议
                Text(
                    text = state.aiAnalysis?.healthTips ?: "“这道菜富含优质蛋白和脂肪，适合需要高能量补充的人群，但减肥期间建议少吃。”",
                    fontSize = 13.sp,
                    color = Color(0xFF8D6E63), // 深棕色字体
                    lineHeight = 20.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        //食材清单
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
        ) {

        }

        Spacer(modifier = Modifier.height(16.dp))

        // 食材列表
        val ingredients = state.recipe?.ingredients?.forEach {(name, amount,note) ->
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                Text(name, fontSize = 15.sp, color = Color.DarkGray)
                Text(amount, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(note, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(modifier = Modifier.height(32.dp))
        }

        //烹饪步骤
        Text("烹饪步骤", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))

        val steps = state.recipe?.instructions?.forEachIndexed{index,step ->
            Row(modifier = Modifier.padding(bottom = 20.dp)) {
                // 序号圆圈
                Box(
                    modifier = Modifier.size(24.dp).background(orangeColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${index + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(step, fontSize = 15.sp, color = Color.DarkGray, lineHeight = 22.sp)
            }
        }

        // 底部留白，防止被悬浮条挡住
        Spacer(modifier = Modifier.height(100.dp))

        // 4. 底部固定操作栏 (开始烹饪 & 购物车)
        Surface(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            shadowElevation = 8.dp,
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onEvent(RecipeDetailEvent.StartCookingClicked) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("开始烹饪", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
//                Spacer(modifier = Modifier.width(16.dp))
//                IconButton(
//                    onClick = { onEvent(RecipeDetailEvent.AddToCartClicked) },
//                    modifier = Modifier.size(50.dp).background(Color(0xFFF5F5F5), CircleShape)
//                ) {
//                    Icon(Icons.Default.ShoppingCart, contentDescription = "加入购物车", tint = orangeColor)
//                }
            }
        }
    }
}