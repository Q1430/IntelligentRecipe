package com.prictice.intelligentrecipe.ui.detail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.prictice.intelligentrecipe.ui.common.CommentThreadItem
import com.prictice.intelligentrecipe.ui.common.ReportDialog
import com.prictice.intelligentrecipe.ui.common.ReportTargetInfo

@Composable
fun RecipeDetailScreen(
    state: RecipeDetailState,
    onEvent: (RecipeDetailEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit = {},
    onNavigateToCreateHomeworkPost: (recipeId: Long, recipeTitle: String) -> Unit = { _, _ -> },
    onNavigateToUserSpace: (Long) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val orangeColor = Color(0xFFF28E2B)
    val lightOrangeBg = Color(0xFFFFF3E0)
    val context = LocalContext.current

    LaunchedEffect(state.actionMessage, state.error) {
        val tip = state.actionMessage ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(RecipeDetailEvent.DismissMessage)
        }
    }

    // AI 食材替换弹窗（点击任意食材触发）
    if (state.substituteTargetIngredient != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { onEvent(RecipeDetailEvent.DismissSubstituteDialog) },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "AI 替代「${state.substituteTargetIngredient}」",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                if (state.isSubstituting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    ) {
                        CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("正在为您寻找最佳替代食材...", fontSize = 13.sp, color = Color.Gray)
                    }
                } else {
                    val subs = state.substituteResult?.substitutes ?: emptyList()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (subs.isEmpty()) {
                            Text("暂未找到合适的替代方案", fontSize = 13.sp, color = Color.Gray)
                        } else {
                            subs.forEachIndexed { idx, opt ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFFFF8F0))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text("${idx + 1}. ${opt.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = orangeColor)
                                    if (opt.ratio.isNotBlank()) Text("比例：${opt.ratio}", fontSize = 12.sp, color = Color(0xFF2E7D32))
                                    if (opt.flavorImpact.isNotBlank()) Text("风味：${opt.flavorImpact}", fontSize = 12.sp, color = Color.DarkGray)
                                    if (opt.notes.isNotBlank()) Text("提示：${opt.notes}", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onEvent(RecipeDetailEvent.DismissSubstituteDialog) }) {
                    Text("知道了", color = orangeColor, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // 举报弹窗（支持举报菜谱或评论）
    state.reportTarget?.let { target ->
        ReportDialog(
            target = target,
            isSubmitting = state.isReporting,
            onDismiss = { onEvent(RecipeDetailEvent.DismissReport) },
            onSubmit = { reason, desc -> onEvent(RecipeDetailEvent.SubmitReport(reason, desc)) }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = orangeColor)
            }
        } else {
            AsyncImage(
                model = state.recipe?.coverImageUrl ?: "",
                contentDescription = "封面图",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                Spacer(modifier = Modifier.height(260.dp))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            color = Color(0xFFF9F9F9),
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                        )
                        .padding(top = 24.dp, start = 16.dp, end = 16.dp, bottom = 36.dp)
                ) {
                    // 标题与基础信息
                    Text(
                        text = state.recipe?.title ?: "未知食谱",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    state.recipe?.let { recipe ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (recipe.status.equals("DRAFT", ignoreCase = true) ||
                                recipe.status.equals("REJECTED", ignoreCase = true)
                            ) {
                                val isRejected = recipe.status.equals("REJECTED", ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isRejected) Color(0xFFFFEBEE) else Color(0xFFFFF3E0))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isRejected) "已下架/驳回" else "草稿",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRejected) Color(0xFFC62828) else orangeColor
                                    )
                                }
                            }
                            Text("难度：${recipe.difficulty}", fontSize = 12.sp, color = Color.Gray)
                            Text("耗时：${recipe.cookingTime}分钟", fontSize = 12.sp, color = Color.Gray)
                            Text("份量：${recipe.servings}人份", fontSize = 12.sp, color = Color.Gray)
                            if (recipe.category.isNotBlank()) {
                                Text(recipe.category, fontSize = 12.sp, color = orangeColor)
                            }
                        }
                        if (recipe.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = recipe.description,
                                fontSize = 14.sp,
                                color = Color(0xFF616161),
                                lineHeight = 21.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 作者信息与点赞数（点击作者进入公开主页）
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val authorId = state.recipe?.authorId
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = authorId != null) {
                                    authorId?.let { onNavigateToUserSpace(it) }
                                }
                        ) {
                            AsyncImage(
                                model = state.recipe?.authorAvatar?.takeIf { it.isNotBlank() },
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEEEEEE))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = state.recipe?.authorName?.ifBlank { "官方精选菜谱" } ?: "官方精选菜谱",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF333333)
                            )
                        }
                        TextButton(onClick = { onEvent(RecipeDetailEvent.ToggleLike) }) {
                            Icon(
                                imageVector = if (state.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                contentDescription = "点赞",
                                tint = if (state.isLiked) orangeColor else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.likeCount}",
                                color = if (state.isLiked) orangeColor else Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 厨房闭环快捷操作：缺料一键加购 + 烹饪打卡扣库存
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onEvent(RecipeDetailEvent.ImportMissingToShoppingList) },
                            enabled = !state.isImportingShopping,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            if (state.isImportingShopping) {
                                CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = orangeColor, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("缺料加购", fontSize = 13.sp, color = orangeColor, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { onEvent(RecipeDetailEvent.ConsumePantryByRecipe) },
                            enabled = !state.isConsumingPantry,
                            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            if (state.isConsumingPantry) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("烹饪打卡扣库存", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // AI 营养分析卡片（按需触发）
                    Card(
                        colors = CardDefaults.cardColors(containerColor = lightOrangeBg),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = orangeColor)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("AI 营养分析", fontWeight = FontWeight.Bold, color = orangeColor, fontSize = 16.sp)
                                }

                                if (state.aiAnalysis == null && !state.isAiLoading) {
                                    Button(
                                        onClick = { onEvent(RecipeDetailEvent.TriggerAiAnalysis) },
                                        colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                                        shape = RoundedCornerShape(20.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text(
                                            text = if (state.aiError != null) "重新分析" else "立即分析",
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            when {
                                state.isAiLoading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp)
                                    ) {
                                        CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text("AI 正在分析菜谱营养成分...", fontSize = 13.sp, color = Color(0xFF8D6E63))
                                    }
                                }
                                state.aiAnalysis != null -> {
                                    val analysis = state.aiAnalysis
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        NutritionItem(analysis.calories.toString(), "大卡", "热量", orangeColor)
                                        NutritionItem(analysis.protein, "", "蛋白质", orangeColor)
                                        NutritionItem(analysis.fat, "", "脂肪", orangeColor)
                                        NutritionItem(analysis.carbs, "", "碳水", orangeColor)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = orangeColor.copy(alpha = 0.2f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(analysis.healthTips, fontSize = 13.sp, color = Color(0xFF8D6E63), lineHeight = 20.sp)
                                    if (analysis.suitableFor.isNotBlank() && analysis.suitableFor != "未知") {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("适宜人群：${analysis.suitableFor}", fontSize = 12.sp, color = Color(0xFF8D6E63))
                                    }
                                }
                                state.aiError != null -> {
                                    Text(state.aiError, fontSize = 13.sp, color = Color(0xFFD32F2F))
                                }
                                else -> {
                                    Text(
                                        text = "点击右上角「立即分析」，由 Gemini AI 为您估算本题热量、三大营养素与健康建议。",
                                        fontSize = 13.sp,
                                        color = Color(0xFF8D6E63),
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 食材清单（点击食材可呼叫 AI 食材替换助手）
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("食材清单", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Color(0xFF2C2C2C))
                        Text("点击食材可 AI 找替代", fontSize = 11.sp, color = orangeColor)
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, shape = RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val ingredientsList = state.recipe?.ingredients ?: emptyList()
                        if (ingredientsList.isEmpty()) {
                            Text("暂无食材明细", color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
                        } else {
                            ingredientsList.forEachIndexed { index, ingredient ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onEvent(RecipeDetailEvent.RequestIngredientSubstitute(ingredient.name))
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ingredient.name,
                                        fontSize = 15.sp,
                                        color = Color(0xFF424242),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = ingredient.amount,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    if (ingredient.note.isNotBlank() && ingredient.note != "unKnow") {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("(${ingredient.note})", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                                if (index < ingredientsList.size - 1) {
                                    HorizontalDivider(color = Color(0xFFEEEEEE))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 烹饪步骤（支持步骤配图）
                    Text("烹饪步骤", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Color(0xFF2C2C2C))
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, shape = RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val steps = state.recipe?.stepDetails?.takeIf { it.isNotEmpty() }
                            ?: state.recipe?.instructions?.mapIndexed { idx, txt ->
                                com.prictice.intelligentrecipe.domain.model.RecipeStepDetail(idx + 1, txt, null)
                            } ?: emptyList()

                        if (steps.isEmpty()) {
                            Text("暂无步骤说明", color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
                        } else {
                            steps.forEachIndexed { index, step ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .background(orangeColor.copy(alpha = 0.15f), shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            color = orangeColor,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = step.content,
                                            fontSize = 15.sp,
                                            color = Color(0xFF424242),
                                            lineHeight = 24.sp
                                        )
                                        if (!step.imageUrl.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            AsyncImage(
                                                model = step.imageUrl,
                                                contentDescription = "步骤图 ${index + 1}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(160.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                        }
                                    }
                                }
                                if (index < steps.size - 1) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 38.dp),
                                        color = Color(0xFFEEEEEE)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // 跟做晒图交作业聚合区
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "跟做交作业 (${state.homeworkPosts.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF2C2C2C)
                        )
                        state.recipe?.let { recipe ->
                            TextButton(onClick = { onNavigateToCreateHomeworkPost(recipe.id, recipe.title) }) {
                                Text("我也交作业 →", color = orangeColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (state.homeworkPosts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("还没有人交作业，来做第一个打卡的大厨吧~", fontSize = 13.sp, color = Color.Gray)
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.homeworkPosts, key = { it.id }) { post ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    modifier = Modifier
                                        .width(160.dp)
                                        .clickable { onNavigateToPostDetail(post.id) }
                                ) {
                                    Column {
                                        AsyncImage(
                                            model = post.imageUrls.firstOrNull() ?: state.recipe?.coverImageUrl,
                                            contentDescription = post.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp)
                                                .background(Color(0xFFEEEEEE))
                                        )
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = post.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${post.authorName} · ${post.likeCount}赞",
                                                fontSize = 11.sp,
                                                color = Color.Gray,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // 菜谱评论区（支持二级楼中楼回复、点赞、本人删除、举报）
                    Text(
                        text = "菜谱评论 (${state.comments.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF2C2C2C)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    state.replyingToComment?.let { replyTarget ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF8F0))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "正在回复 @${replyTarget.authorName}",
                                fontSize = 12.sp,
                                color = orangeColor,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onEvent(RecipeDetailEvent.CancelReply) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "取消回复", tint = orangeColor, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = state.commentInput,
                            onValueChange = { onEvent(RecipeDetailEvent.CommentInputChanged(it)) },
                            placeholder = {
                                Text(
                                    text = state.replyingToComment?.let { "回复 @${it.authorName}..." }
                                        ?: "分享你的烹饪心得或提问...",
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { onEvent(RecipeDetailEvent.SubmitComment) },
                            enabled = state.commentInput.isNotBlank() && !state.isSubmittingComment,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(orangeColor)
                                .size(44.dp)
                        ) {
                            if (state.isSubmittingComment) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        if (state.comments.isEmpty()) {
                            Text("暂无评论，快来抢沙发~", fontSize = 13.sp, color = Color.Gray)
                        } else {
                            state.comments.forEachIndexed { idx, comment ->
                                CommentThreadItem(
                                    comment = comment,
                                    currentUserId = state.currentUserId,
                                    onAuthorClick = onNavigateToUserSpace,
                                    onReplyClick = { target -> onEvent(RecipeDetailEvent.StartReply(target)) },
                                    onLikeClick = { commentId -> onEvent(RecipeDetailEvent.ToggleCommentLike(commentId)) },
                                    onDeleteClick = { commentId -> onEvent(RecipeDetailEvent.DeleteComment(commentId)) },
                                    onReportClick = { target ->
                                        onEvent(
                                            RecipeDetailEvent.OpenReport(
                                                ReportTargetInfo("COMMENT", target.id, "该评论")
                                            )
                                        )
                                    }
                                )
                                if (idx < state.comments.size - 1) {
                                    HorizontalDivider(color = Color(0xFFEEEEEE))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 顶层悬浮操作栏（返回 + 举报 + 点赞 + 收藏）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
                    .size(40.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                state.recipe?.let { recipe ->
                    val isOwnRecipe = recipe.authorId != null && recipe.authorId == state.currentUserId
                    if (!isOwnRecipe) {
                        IconButton(
                            onClick = {
                                onEvent(
                                    RecipeDetailEvent.OpenReport(
                                        ReportTargetInfo("RECIPE", recipe.id, "该菜谱")
                                    )
                                )
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                                .size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = "举报菜谱",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onEvent(RecipeDetailEvent.ToggleLike) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = if (state.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "点赞",
                        tint = if (state.isLiked) orangeColor else Color.White,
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
                    Icon(
                        imageVector = if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = if (state.isFavorite) Color.Red else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
