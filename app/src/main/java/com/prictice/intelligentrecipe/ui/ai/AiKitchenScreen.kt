package com.prictice.intelligentrecipe.ui.ai

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiKitchenScreen(
    state: AiKitchenState,
    onEvent: (AiKitchenEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    val scanPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onEvent(AiKitchenEvent.ScanImagePicked(uri))
    }

    val mealPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onEvent(AiKitchenEvent.MealImagePicked(uri))
    }

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(AiKitchenEvent.DismissMessage)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 智能厨房", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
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
            val selectedIndex = AiKitchenTab.entries.indexOf(state.selectedTab)
            ScrollableTabRow(
                selectedTabIndex = selectedIndex,
                containerColor = Color.White,
                contentColor = orangeColor,
                edgePadding = 12.dp,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedIndex]),
                        color = orangeColor,
                        height = 3.dp
                    )
                }
            ) {
                AiKitchenTab.entries.forEach { tab ->
                    Tab(
                        selected = state.selectedTab == tab,
                        onClick = { onEvent(AiKitchenEvent.TabSelected(tab)) },
                        text = {
                            Text(
                                text = tab.label,
                                fontSize = 13.sp,
                                fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                color = if (state.selectedTab == tab) orangeColor else Color.Gray
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (state.selectedTab) {
                    AiKitchenTab.SCAN_INGREDIENTS -> ScanIngredientsContent(
                        state = state,
                        orangeColor = orangeColor,
                        onPickPhoto = {
                            scanPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onEvent = onEvent
                    )
                    AiKitchenTab.ESTIMATE_MEAL -> EstimateMealContent(
                        state = state,
                        orangeColor = orangeColor,
                        onPickPhoto = {
                            mealPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    AiKitchenTab.GENERATE_RECIPE -> GenerateRecipeContent(
                        state = state,
                        orangeColor = orangeColor,
                        onEvent = onEvent,
                        onNavigateToRecipeDetail = onNavigateToRecipeDetail
                    )
                    AiKitchenTab.SUBSTITUTE -> SubstituteIngredientContent(
                        state = state,
                        orangeColor = orangeColor,
                        onEvent = onEvent
                    )
                    AiKitchenTab.USAGE -> AiUsageContent(
                        state = state,
                        orangeColor = orangeColor,
                        onRefresh = { onEvent(AiKitchenEvent.RefreshUsage) }
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ScanIngredientsContent(
    state: AiKitchenState,
    orangeColor: Color,
    onPickPhoto: () -> Unit,
    onEvent: (AiKitchenEvent) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("拍冰箱 / 买菜小票自动入库", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("上传冰箱内景或购物小票照片，Gemini AI 自动识别食材并匹配系统食材字典。", fontSize = 12.sp, color = Color.Gray)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF5F5F5))
                    .clickable(enabled = !state.isScanning) { onPickPhoto() },
                contentAlignment = Alignment.Center
            ) {
                if (state.scanImageUri != null) {
                    AsyncImage(
                        model = state.scanImageUri,
                        contentDescription = "识图照片",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = orangeColor, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("点击选择冰箱或小票照片", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }

            if (state.isScanning) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Gemini AI 正在识别图片中的食材...", fontSize = 13.sp, color = orangeColor)
                }
            } else {
                OutlinedButton(
                    onClick = onPickPhoto,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.scanImageUri == null) "选择图片开始识图" else "更换图片重新识图", color = orangeColor)
                }
            }
        }
    }

    if (state.scannedDrafts.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("识别结果 (${state.scannedDrafts.size} 项)", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                state.scannedDrafts.forEachIndexed { idx, draft ->
                    val matched = draft.item.matchedIngredientId != null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF9F9F9))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = draft.isSelected,
                            enabled = matched,
                            onCheckedChange = { onEvent(AiKitchenEvent.ToggleScannedItem(idx)) },
                            colors = CheckboxDefaults.colors(checkedColor = orangeColor)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(draft.item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(draft.quantity, fontSize = 12.sp, color = Color.DarkGray)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (draft.item.confidence == "HIGH") Color(0xFFE8F5E9) else Color(0xFFFFF3E0))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = draft.item.confidence,
                                        fontSize = 10.sp,
                                        color = if (draft.item.confidence == "HIGH") Color(0xFF2E7D32) else orangeColor
                                    )
                                }
                            }
                            Text(
                                text = if (matched) "已匹配字典：${draft.item.matchedIngredientName}" else "暂未匹配食材字典（不可自动入库）",
                                fontSize = 11.sp,
                                color = if (matched) Color(0xFF2E7D32) else Color.Gray
                            )
                            if (matched) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("FRIDGE" to "冷藏", "FREEZER" to "冷冻", "PANTRY" to "常温").forEach { (code, label) ->
                                        FilterChip(
                                            selected = draft.storageLocation == code,
                                            onClick = { onEvent(AiKitchenEvent.UpdateScannedLocation(idx, code)) },
                                            label = { Text(label, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFFFFF3E0),
                                                selectedLabelColor = orangeColor
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val selectedCount = state.scannedDrafts.count { it.isSelected && it.item.matchedIngredientId != null }
                Button(
                    onClick = { onEvent(AiKitchenEvent.BatchSaveToPantry) },
                    enabled = selectedCount > 0 && !state.isBatchSavingPantry,
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (state.isBatchSavingPantry) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Kitchen, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("一键批量入库冰箱 ($selectedCount 项)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EstimateMealContent(
    state: AiKitchenState,
    orangeColor: Color,
    onPickPhoto: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("拍餐盘估算餐食热量", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("上传一餐美食照片，AI 立即估算总热量、三大营养素、配料组成与饮食点评。", fontSize = 12.sp, color = Color.Gray)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF5F5F5))
                    .clickable(enabled = !state.isEstimatingMeal) { onPickPhoto() },
                contentAlignment = Alignment.Center
            ) {
                if (state.mealImageUri != null) {
                    AsyncImage(
                        model = state.mealImageUri,
                        contentDescription = "餐盘照片",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = orangeColor, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("点击上传餐盘照片", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }

            if (state.isEstimatingMeal) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("AI 正在估算本餐营养与热量...", fontSize = 13.sp, color = orangeColor)
                }
            } else {
                Button(
                    onClick = onPickPhoto,
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.mealImageUri == null) "选择照片估算热量" else "换一张重新估算", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    state.mealEstimate?.let { est ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(est.dishName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF3E0))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MacroColumn("${est.estimatedCalories}", "热量(kcal)", orangeColor)
                    MacroColumn(est.protein, "蛋白质", orangeColor)
                    MacroColumn(est.fat, "脂肪", orangeColor)
                    MacroColumn(est.carbs, "碳水", orangeColor)
                }
                if (est.ingredientsGuess.isNotEmpty()) {
                    Text("推测配料", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        est.ingredientsGuess.forEach { ing ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF3F3F3))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(ing, fontSize = 12.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
                if (est.portionAssessment.isNotBlank()) {
                    Text("份量评估：${est.portionAssessment}", fontSize = 13.sp, color = Color(0xFF424242))
                }
                if (est.healthComment.isNotBlank()) {
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Text("健康点评：${est.healthComment}", fontSize = 13.sp, color = Color(0xFF6D4C41), lineHeight = 20.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GenerateRecipeContent(
    state: AiKitchenState,
    orangeColor: Color,
    onEvent: (AiKitchenEvent) -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AI 清冰箱创意菜谱生成", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("自动读取冰箱未过期库存（优先消耗 3 天内临期食材）并严格规避个人健康档案过敏原。", fontSize = 12.sp, color = Color.Gray)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("读取冰箱库存（临期优先）", fontSize = 14.sp)
                Switch(checked = state.usePantry, onCheckedChange = { onEvent(AiKitchenEvent.ToggleUsePantry(it)) })
            }

            OutlinedTextField(
                value = state.extraIngredientsInput,
                onValueChange = { onEvent(AiKitchenEvent.ExtraIngredientsChanged(it)) },
                label = { Text("额外想用的食材（逗号分隔，可选）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.cuisine,
                    onValueChange = { onEvent(AiKitchenEvent.CuisineChanged(it)) },
                    label = { Text("菜系（如 川菜/粤菜）") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.tastePreference,
                    onValueChange = { onEvent(AiKitchenEvent.TastePreferenceChanged(it)) },
                    label = { Text("口味（如 减脂低卡）") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(15 to "≤15分", 30 to "≤30分", 45 to "≤45分", null to "不限时").forEach { (mins, label) ->
                    FilterChip(
                        selected = state.maxCookingTime == mins,
                        onClick = { onEvent(AiKitchenEvent.MaxCookingTimeSelected(mins)) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFF3E0),
                            selectedLabelColor = orangeColor
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("生成后自动保存为「我的菜谱」草稿", fontSize = 14.sp)
                Switch(checked = state.saveToRecipes, onCheckedChange = { onEvent(AiKitchenEvent.ToggleSaveToRecipes(it)) })
            }

            Button(
                onClick = { onEvent(AiKitchenEvent.GenerateRecipe) },
                enabled = !state.isGeneratingRecipe,
                colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isGeneratingRecipe) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gemini AI 正在构思创意菜谱...", color = Color.White)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("立即生成创意菜谱", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    state.generatedRecipe?.let { recipe ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(recipe.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(recipe.description, fontSize = 13.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${recipe.cookingTime}分钟", fontSize = 12.sp, color = orangeColor, fontWeight = FontWeight.Bold)
                    Text("难度：${recipe.difficulty}", fontSize = 12.sp, color = Color.Gray)
                    Text("约 ${recipe.estimatedCalories} kcal", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }

                if (recipe.usedPantryIngredients.isNotEmpty() || recipe.extraNeededIngredients.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        recipe.usedPantryIngredients.forEach { ing ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("已用冰箱：$ing", fontSize = 11.sp, color = Color(0xFF2E7D32))
                            }
                        }
                        recipe.extraNeededIngredients.forEach { ing ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFFF3E0))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("需备：$ing", fontSize = 11.sp, color = Color(0xFFE65100))
                            }
                        }
                    }
                }

                if (recipe.ingredients.isNotEmpty()) {
                    Text("配料清单", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    recipe.ingredients.forEach { ing ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ing.name, fontSize = 13.sp)
                            Text("${ing.amount} ${ing.note}".trim(), fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }

                if (recipe.steps.isNotEmpty()) {
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Text("制作步骤", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    recipe.steps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", fontSize = 13.sp, lineHeight = 20.sp, color = Color(0xFF333333))
                    }
                }

                if (recipe.tips.isNotBlank()) {
                    Text("小贴士：${recipe.tips}", fontSize = 12.sp, color = Color(0xFF8D6E63))
                }

                recipe.savedRecipeId?.let { savedId ->
                    OutlinedButton(
                        onClick = { onNavigateToRecipeDetail(savedId) },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("已保存为我的菜谱草稿 · 点击查看详情 →", color = orangeColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubstituteIngredientContent(
    state: AiKitchenState,
    orangeColor: Color,
    onEvent: (AiKitchenEvent) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AI 食材替换助手", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("缺少某样配料或需要忌口替代？输入食材获取精准换算比例与风味对比。", fontSize = 12.sp, color = Color.Gray)

            OutlinedTextField(
                value = state.subIngredientName,
                onValueChange = { onEvent(AiKitchenEvent.SubIngredientChanged(it)) },
                label = { Text("待替换食材（如 淡奶油、料酒）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.subRecipeTitle,
                onValueChange = { onEvent(AiKitchenEvent.SubRecipeTitleChanged(it)) },
                label = { Text("目标菜谱名（可选，如 奶油意面）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("家里没有", "乳糖不耐受", "减脂低卡", "过敏忌口").forEach { reason ->
                    FilterChip(
                        selected = state.subReason == reason,
                        onClick = { onEvent(AiKitchenEvent.SubReasonChanged(reason)) },
                        label = { Text(reason, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFF3E0),
                            selectedLabelColor = orangeColor
                        )
                    )
                }
            }
            Button(
                onClick = { onEvent(AiKitchenEvent.RequestSubstitute) },
                enabled = !state.isSubstituting,
                colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                if (state.isSubstituting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("获取 AI 替代方案", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    state.substituteResult?.let { res ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("「${res.originalIngredient}」推荐替代方案", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = orangeColor)
                res.substitutes.forEachIndexed { idx, opt ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF9F9F9))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("${idx + 1}. ${opt.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        if (opt.ratio.isNotBlank()) Text("换算比例：${opt.ratio}", fontSize = 12.sp, color = Color(0xFF2E7D32))
                        if (opt.flavorImpact.isNotBlank()) Text("风味影响：${opt.flavorImpact}", fontSize = 12.sp, color = Color.DarkGray)
                        if (opt.notes.isNotBlank()) Text("注意事项：${opt.notes}", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiUsageContent(
    state: AiKitchenState,
    orangeColor: Color,
    onRefresh: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("累计 AI Token 消耗", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${state.usageSummary?.totalTokensUsed ?: 0}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = orangeColor
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = "刷新", tint = orangeColor)
            }
        }
    }

    if (state.isLoadingUsage) {
        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = orangeColor)
        }
    } else {
        val logs = state.usageSummary?.recentLogs ?: emptyList()
        if (logs.isEmpty()) {
            Text("暂无 AI 调用记录", color = Color.Gray, fontSize = 13.sp)
        } else {
            logs.forEach { log ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(featureLabel(log.featureType), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = log.status,
                                fontSize = 11.sp,
                                color = if (log.status == "SUCCESS") Color(0xFF2E7D32) else Color(0xFFD32F2F),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "模型：${log.modelName} · 耗时 ${log.latencyMs}ms · Tokens: ${log.totalTokens}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(log.createdAt, fontSize = 11.sp, color = Color(0xFF9E9E9E))
                    }
                }
            }
        }
    }
}

private fun featureLabel(type: String): String = when (type) {
    "NUTRITION_ANALYZE" -> "菜谱营养分析"
    "VISION_SCAN_INGREDIENTS" -> "拍冰箱识图入库"
    "VISION_ESTIMATE_MEAL" -> "拍餐盘估热量"
    "GENERATE_RECIPE" -> "清冰箱创意菜谱"
    "SUBSTITUTE_INGREDIENT" -> "食材替换助手"
    else -> type
}

@Composable
private fun MacroColumn(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, color = Color(0xFF8D6E63))
    }
}
