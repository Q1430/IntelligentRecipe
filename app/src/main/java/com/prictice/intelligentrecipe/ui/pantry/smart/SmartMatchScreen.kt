package com.prictice.intelligentrecipe.ui.pantry.smart

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.SmartRecipeRecommendation
import com.prictice.intelligentrecipe.domain.model.UserPantry
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartMatchScreen(
    state: SmartMatchState,
    onEvent: (SmartMatchEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToShoppingList: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null && state.recommendations.isNotEmpty()) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(SmartMatchEvent.DismissMessage)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("智能厨房 2.0", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToShoppingList) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "购物清单", tint = orangeColor)
                    }
                    TextButton(onClick = { onEvent(SmartMatchEvent.SelectAll) }) {
                        Text("全选", color = orangeColor, fontSize = 13.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF9F9F9)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 顶部食材选择条 + 筛选条件
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(bottom = 10.dp)
            ) {
                if (state.pantryItems.isEmpty()) {
                    Text(
                        text = "冰箱暂无可用食材，请先前往冰箱添加",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.pantryItems, key = { it.id }) { item ->
                            IngredientChip(
                                item = item,
                                isSelected = state.selectedIngredientIds.contains(item.ingredientId),
                                orangeColor = orangeColor,
                                onClick = { onEvent(SmartMatchEvent.ToggleIngredient(item.ingredientId)) }
                            )
                        }
                    }
                }

                // 筛选条：过敏原过滤 / 难度 / 时长
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.excludeAllergies,
                            onClick = { onEvent(SmartMatchEvent.ToggleExcludeAllergies(!state.excludeAllergies)) },
                            label = { Text("避开过敏原", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFE8F5E9),
                                selectedLabelColor = Color(0xFF2E7D32)
                            )
                        )
                    }
                    items(listOf(null to "全部难度", "Easy" to "简单", "Medium" to "中等", "Hard" to "困难")) { (code, label) ->
                        FilterChip(
                            selected = state.selectedDifficulty == code,
                            onClick = { onEvent(SmartMatchEvent.DifficultySelected(code)) },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = orangeColor
                            )
                        )
                    }
                    items(listOf(null to "不限时", 15 to "≤15分", 30 to "≤30分", 60 to "≤60分")) { (mins, label) ->
                        FilterChip(
                            selected = state.maxCookingTime == mins,
                            onClick = { onEvent(SmartMatchEvent.MaxCookingTimeSelected(mins)) },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = orangeColor
                            )
                        )
                    }
                }

                // 匹配统计 & 刷新按钮
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "已选 ${state.selectedIngredientIds.size} 种食材 · 临期食材优先加权",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Button(
                        onClick = { onEvent(SmartMatchEvent.RefreshMatch) },
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("重新推荐", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            // 推荐结果列表
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = orangeColor)
                        }
                    }
                    state.error != null && state.recommendations.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(state.error, color = Color(0xFFE53935), fontSize = 14.sp)
                        }
                    }
                    state.recommendations.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("暂无匹配菜谱，试试放宽条件或增减食材吧", color = Color.Gray)
                        }
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.recommendations, key = { it.id }) { item ->
                                SmartRecommendCard(
                                    item = item,
                                    orangeColor = orangeColor,
                                    isImporting = state.importingRecipeId == item.id,
                                    onCardClick = { onNavigateToRecipeDetail(item.id) },
                                    onImportMissing = {
                                        onEvent(SmartMatchEvent.ImportMissingToShoppingList(item.id))
                                    }
                                )
                            }

                            if (state.hasMore) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (state.isLoadingMore) {
                                            CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(24.dp))
                                        } else {
                                            TextButton(onClick = { onEvent(SmartMatchEvent.LoadMore) }) {
                                                Text("加载更多推荐", color = orangeColor)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartRecommendCard(
    item: SmartRecipeRecommendation,
    orangeColor: Color,
    isImporting: Boolean,
    onCardClick: () -> Unit,
    onImportMissing: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                AsyncImage(
                    model = item.coverImageUrl.ifEmpty { null },
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF2F2F2))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = String.format(Locale.getDefault(), "%.0f%% 匹配", item.matchRate),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${item.cookingTime}分钟", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text("难度：${item.difficulty}", fontSize = 12.sp, color = Color.Gray)
                        Text(item.category, fontSize = 12.sp, color = Color.Gray)
                    }

                    if (item.expiringMatchedCount > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF3E0))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "优先消耗 ${item.expiringMatchedCount} 项临期食材",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }

            // 已有食材 / 缺失食材 Chips
            if (item.matchedIngredients.isNotEmpty() || item.missingIngredients.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.matchedIngredients.take(6).forEach { ing ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("✓ ${ing.name}", fontSize = 11.sp, color = Color(0xFF2E7D32))
                        }
                    }
                    item.missingIngredients.take(6).forEach { ing ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF3E0))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("缺 ${ing.name}", fontSize = 11.sp, color = Color(0xFFE65100))
                        }
                    }
                }
            }

            // 底部快捷行动栏：缺料一键加购
            if (item.missingCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "已有 ${item.matchedCount}/${item.totalIngredientsCount} 项，缺 ${item.missingCount} 项",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    OutlinedButton(
                        onClick = onImportMissing,
                        enabled = !isImporting,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        if (isImporting) {
                            CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = orangeColor, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("缺料一键加购", fontSize = 12.sp, color = orangeColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientChip(
    item: UserPantry,
    isSelected: Boolean,
    orangeColor: Color,
    onClick: () -> Unit
) {
    val isExpiring = item.expiryStatus == "EXPIRING_SOON"
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0xFFFFF3E0) else Color(0xFFF5F5F5))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = item.imageUrl.ifEmpty { " " },
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(orangeColor)
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isExpiring) "${item.name}·临期" else item.name,
            fontSize = 11.sp,
            color = if (isExpiring) Color(0xFFE65100) else if (isSelected) orangeColor else Color.DarkGray,
            fontWeight = if (isSelected || isExpiring) FontWeight.Bold else FontWeight.Normal
        )
    }
}
