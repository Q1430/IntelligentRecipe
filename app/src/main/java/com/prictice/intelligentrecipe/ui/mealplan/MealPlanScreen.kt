package com.prictice.intelligentrecipe.ui.mealplan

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.MealPlanShoppingList
import com.prictice.intelligentrecipe.domain.model.NutritionSummary
import com.prictice.intelligentrecipe.domain.model.Recipe
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlanScreen(
    state: MealPlanState,
    onEvent: (MealPlanEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToHealthProfile: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(MealPlanEvent.DismissMessage)
        }
    }

    state.addingMealType?.let { mealType ->
        AddMealPlanDialog(
            dateStr = state.selectedDateStr,
            mealType = mealType,
            candidates = state.recipeCandidates,
            orangeColor = orangeColor,
            isSubmitting = state.isOperating,
            onSearch = { onEvent(MealPlanEvent.SearchRecipesForPlan(it)) },
            onDismiss = { onEvent(MealPlanEvent.DismissAddMealDialog) },
            onConfirm = { recipeId, servings, note ->
                onEvent(MealPlanEvent.ConfirmAddMeal(recipeId, servings, note))
            }
        )
    }

    state.generatedShoppingList?.let { shoppingList ->
        WeeklyShoppingListDialog(
            list = shoppingList,
            orangeColor = orangeColor,
            isImporting = state.isImportingToShoppingList,
            onDismiss = { onEvent(MealPlanEvent.DismissShoppingListDialog) },
            onImportToBuy = { onEvent(MealPlanEvent.ImportWeeklyToBuyToShoppingList) }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("周膳食计划", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onEvent(MealPlanEvent.GenerateWeeklyShoppingList) },
                        enabled = !state.isGeneratingShoppingList
                    ) {
                        if (state.isGeneratingShoppingList) {
                            CircularProgressIndicator(color = orangeColor, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = orangeColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("周采购单", color = orangeColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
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
            // 周区间切换条
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onEvent(MealPlanEvent.PreviousWeek) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上一周")
                }
                Text(
                    text = "${state.startDateStr} ~ ${state.endDateStr}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                IconButton(onClick = { onEvent(MealPlanEvent.NextWeek) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下一周")
                }
            }

            // Tab 切换：本周排期 / 营养报表
            val tabIdx = MealPlanTab.entries.indexOf(state.selectedTab)
            TabRow(
                selectedTabIndex = tabIdx,
                containerColor = Color.White,
                contentColor = orangeColor,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[tabIdx]),
                        color = orangeColor,
                        height = 3.dp
                    )
                }
            ) {
                MealPlanTab.entries.forEach { tab ->
                    Tab(
                        selected = state.selectedTab == tab,
                        onClick = { onEvent(MealPlanEvent.TabSelected(tab)) },
                        text = {
                            Text(
                                text = tab.label,
                                fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                color = if (state.selectedTab == tab) orangeColor else Color.Gray
                            )
                        }
                    )
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = orangeColor)
                }
            } else {
                when (state.selectedTab) {
                    MealPlanTab.SCHEDULE -> ScheduleTabContent(
                        state = state,
                        orangeColor = orangeColor,
                        onEvent = onEvent,
                        onNavigateToRecipeDetail = onNavigateToRecipeDetail
                    )
                    MealPlanTab.NUTRITION -> NutritionSummaryTabContent(
                        summary = state.nutritionSummary,
                        orangeColor = orangeColor,
                        onNavigateToRecipeDetail = onNavigateToRecipeDetail,
                        onNavigateToHealthProfile = onNavigateToHealthProfile
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleTabContent(
    state: MealPlanState,
    orangeColor: Color,
    onEvent: (MealPlanEvent) -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit
) {
    val weekLabels = listOf("一", "二", "三", "四", "五", "六", "日")
    val datesWithMeals = state.items.map { it.planDate }.toSet()

    Column(modifier = Modifier.fillMaxSize()) {
        // 7 天日历条
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            items(state.weekDays.withIndex().toList(), key = { it.value.toString() }) { (idx, day) ->
                val dayStr = day.format(DateTimeFormatter.ISO_LOCAL_DATE)
                val isSelected = day == state.selectedDate
                val hasMeal = datesWithMeals.contains(dayStr)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) orangeColor else Color(0xFFF5F5F5))
                        .clickable { onEvent(MealPlanEvent.DateSelected(day)) }
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "周${weekLabels[idx]}",
                        fontSize = 11.sp,
                        color = if (isSelected) Color.White else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${day.dayOfMonth}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else Color.Black
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    !hasMeal -> Color.Transparent
                                    isSelected -> Color.White
                                    else -> orangeColor
                                }
                            )
                    )
                }
            }
        }

        // 四餐排期卡片
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(MealTypeOption.entries) { mealType ->
                val meals = state.itemsForSelectedDate(mealType)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(mealType.label, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            TextButton(onClick = { onEvent(MealPlanEvent.OpenAddMealDialog(mealType)) }) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = orangeColor, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("安排菜谱", color = orangeColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (meals.isEmpty()) {
                            Text("暂未安排菜谱", fontSize = 12.sp, color = Color(0xFF9E9E9E))
                        } else {
                            meals.forEach { meal ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF9F9F9))
                                        .clickable { onNavigateToRecipeDetail(meal.recipeId) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = meal.recipeCover.ifBlank { null },
                                        contentDescription = meal.recipeTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFEEEEEE))
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = meal.recipeTitle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        val calText = meal.calories?.let { "${it * meal.servings} kcal" } ?: "未分析热量"
                                        Text(
                                            text = "${meal.servings}人份 · $calText · ${meal.cookingTime}分钟",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                        if (meal.note.isNotBlank()) {
                                            Text("备注：${meal.note}", fontSize = 11.sp, color = orangeColor)
                                        }
                                    }
                                    IconButton(
                                        onClick = { onEvent(MealPlanEvent.DeleteMeal(meal.id)) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "删除", tint = Color.Gray, modifier = Modifier.size(18.dp))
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

@Composable
private fun NutritionSummaryTabContent(
    summary: NutritionSummary?,
    orangeColor: Color,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToHealthProfile: () -> Unit
) {
    if (summary == null || summary.totalMeals == 0) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("本周暂未安排餐次，先去「本周排期」添加菜谱吧~", color = Color.Gray, fontSize = 14.sp)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 汇总与达标率卡片
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "本周共规划 ${summary.plannedDays} 天 · ${summary.totalMeals} 餐",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF3E0))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    NutritionMetric("${summary.avgDailyCalories}", "日均热量(kcal)", orangeColor)
                    NutritionMetric(String.format(Locale.getDefault(), "%.1fg", summary.avgDailyProteinGrams), "日均蛋白", orangeColor)
                    NutritionMetric(String.format(Locale.getDefault(), "%.1fg", summary.avgDailyFatGrams), "日均脂肪", orangeColor)
                    NutritionMetric(String.format(Locale.getDefault(), "%.1fg", summary.avgDailyCarbsGrams), "日均碳水", orangeColor)
                }

                if (summary.dailyCalorieTarget != null && summary.calorieCompletionRate != null) {
                    val rate = summary.calorieCompletionRate
                    val progress = (rate / 100.0).toFloat().coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("健康热量目标：${summary.dailyCalorieTarget} kcal/天", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = String.format(Locale.getDefault(), "达标率 %.1f%%", rate),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = orangeColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = orangeColor,
                        trackColor = Color(0xFFFFE0B2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                } else {
                    TextButton(onClick = onNavigateToHealthProfile) {
                        Text("设置个人健康档案以开启热量目标达标率对比 →", color = orangeColor, fontSize = 12.sp)
                    }
                }
            }
        }

        // 每日营养明细
        if (summary.dailyBreakdown.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("每日摄入明细", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    val maxCal = summary.dailyBreakdown.maxOf { it.calories }.coerceAtLeast(1)
                    summary.dailyBreakdown.forEach { day ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${day.date} (${day.mealCount}餐)", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("${day.calories} kcal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = orangeColor)
                            }
                            LinearProgressIndicator(
                                progress = { (day.calories.toFloat() / maxCal.toFloat()).coerceIn(0f, 1f) },
                                color = orangeColor,
                                trackColor = Color(0xFFF2F2F2),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "蛋白 %.1fg · 脂肪 %.1fg · 碳水 %.1fg",
                                    day.proteinGrams,
                                    day.fatGrams,
                                    day.carbsGrams
                                ),
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // 未分析菜谱引导
        if (summary.recipesMissingAnalysis.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "有 ${summary.recipesMissingAnalysis.size} 道菜谱尚未做 AI 营养分析",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFFE65100)
                    )
                    Text("点击以下菜谱进入详情触发「立即分析」，即可补全精准热量报表：", fontSize = 12.sp, color = Color(0xFF6D4C41))
                    summary.recipesMissingAnalysis.forEach { missing ->
                        TextButton(
                            onClick = { onNavigateToRecipeDetail(missing.recipeId) },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("• ${missing.recipeTitle} →", color = orangeColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NutritionMetric(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = color)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 10.sp, color = Color(0xFF8D6E63))
    }
}

@Composable
private fun AddMealPlanDialog(
    dateStr: String,
    mealType: MealTypeOption,
    candidates: List<Recipe>,
    orangeColor: Color,
    isSubmitting: Boolean,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (recipeId: Long, servings: Int, note: String) -> Unit
) {
    var keyword by remember { mutableStateOf("") }
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }
    var servings by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("安排 $dateStr ${mealType.label}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = keyword,
                    onValueChange = {
                        keyword = it
                        selectedRecipe = null
                        onSearch(it)
                    },
                    label = { Text("搜索菜谱名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (selectedRecipe != null) {
                    Text(
                        text = "已选菜谱：${selectedRecipe!!.title}",
                        color = orangeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(candidates, key = { it.id }) { recipe ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF6F6F6))
                                    .clickable {
                                        selectedRecipe = recipe
                                        keyword = recipe.title
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(recipe.title, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text("${recipe.cookingTime}分", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = servings,
                        onValueChange = { v -> servings = v.filter { it.isDigit() } },
                        label = { Text("份数") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("备注（如 少油）") },
                        singleLine = true,
                        modifier = Modifier.weight(1.8f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    selectedRecipe?.let { recipe ->
                        onConfirm(recipe.id, servings.toIntOrNull() ?: 1, note)
                    }
                },
                enabled = !isSubmitting && selectedRecipe != null
            ) {
                Text("确认添加", color = orangeColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color.Gray)
            }
        }
    )
}

@Composable
private fun WeeklyShoppingListDialog(
    list: MealPlanShoppingList,
    orangeColor: Color,
    isImporting: Boolean,
    onDismiss: () -> Unit,
    onImportToBuy: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("本周采购清单（共 ${list.totalRecipeCount} 道菜）", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("需采购 (${list.toBuyItems.size} 项)", fontWeight = FontWeight.Bold, color = orangeColor, fontSize = 14.sp)
                if (list.toBuyItems.isEmpty()) {
                    Text("冰箱库存充足，无需额外采购！", fontSize = 12.sp, color = Color(0xFF2E7D32))
                } else {
                    list.toBuyItems.forEach { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF8F0))
                                .padding(8.dp)
                        ) {
                            Text("${item.ingredientName} · ${item.requiredAmounts.joinToString(" + ")}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("用于：${item.sourceRecipes.joinToString("、")}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }

                if (list.inPantryItems.isNotEmpty()) {
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Text("冰箱已有 (${list.inPantryItems.size} 项)", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), fontSize = 14.sp)
                    list.inPantryItems.forEach { item ->
                        Text(
                            text = "✓ ${item.ingredientName}（冰箱有 ${item.pantryQuantity ?: "库存"}）",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (list.toBuyItems.isNotEmpty()) {
                TextButton(
                    onClick = onImportToBuy,
                    enabled = !isImporting
                ) {
                    Text(
                        text = if (isImporting) "同步中..." else "一键加入购物清单",
                        color = orangeColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭", color = Color.Gray)
            }
        }
    )
}
