package com.prictice.intelligentrecipe.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prictice.intelligentrecipe.domain.model.RecipeAdvancedFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToCreateRecipe: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)

    if (state.showFilterSheet) {
        AdvancedFilterDialog(
            initialFilter = state.advancedFilter,
            categories = state.categories.toList(),
            orangeColor = orangeColor,
            onDismiss = { onEvent(HomeEvent.DismissFilterSheet) },
            onReset = { onEvent(HomeEvent.ResetAdvancedFilter) },
            onApply = { onEvent(HomeEvent.ApplyAdvancedFilter(it)) }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "发现美味",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToCreateRecipe) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "发布原创菜谱",
                            tint = orangeColor
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // 搜索栏 + 高级筛选入口
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { onEvent(HomeEvent.SearchQueryChanged(it)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    placeholder = { Text("搜索菜谱、食材...", color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "搜索", tint = Color.Gray)
                    },
                    shape = RoundedCornerShape(25.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = orangeColor,
                        unfocusedContainerColor = Color(0xFFF5F5F5),
                        focusedContainerColor = Color(0xFFF5F5F5)
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (state.advancedFilter.isActive) orangeColor else Color(0xFFF5F5F5))
                        .clickable { onEvent(HomeEvent.OpenFilterSheet) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "高级筛选",
                        tint = if (state.advancedFilter.isActive) Color.White else Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 发现模式条：推荐 / 热门榜 / 随便吃点(随机)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HomeFeedMode.entries.forEach { mode ->
                    val isSelected = !state.advancedFilter.isActive &&
                        state.selectedCategory.isEmpty() &&
                        state.searchQuery.isBlank() &&
                        state.feedMode == mode
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isSelected) Color(0xFFFFF3E0) else Color(0xFFF5F5F5))
                            .clickable { onEvent(HomeEvent.FeedModeSelected(mode)) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (mode == HomeFeedMode.RANDOM) {
                            Icon(
                                Icons.Default.Casino,
                                contentDescription = null,
                                tint = if (isSelected) orangeColor else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = mode.label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) orangeColor else Color.DarkGray
                        )
                    }
                }
                if (state.advancedFilter.isActive) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { onEvent(HomeEvent.ResetAdvancedFilter) }) {
                        Text("清除筛选", color = orangeColor, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 横向分类滚动条
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(state.categories.toList()) { category ->
                    val isSelected = state.selectedCategory.contains(category)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) orangeColor else Color.Transparent)
                            .clickable { onEvent(HomeEvent.CategorySelected(category)) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) Color.White else Color.Gray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 菜谱列表区
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = orangeColor)
                }
            } else if (state.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.error, color = MaterialTheme.colorScheme.error)
                }
            } else if (state.recipes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("没有找到符合条件的菜谱", color = Color.Gray)
                }
            } else {
                val gridState = rememberLazyGridState()
                val shouldLoadMore by remember {
                    derivedStateOf {
                        val lastVisibleItem = gridState.layoutInfo.visibleItemsInfo.lastOrNull()
                        val totalItems = gridState.layoutInfo.totalItemsCount
                        lastVisibleItem != null && lastVisibleItem.index >= totalItems - 4
                    }
                }

                LaunchedEffect(shouldLoadMore) {
                    if (shouldLoadMore && !state.isLoadingMore && state.hasMoreData) {
                        onEvent(HomeEvent.LoadMoreRecipes)
                    }
                }

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.recipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            onClick = { onNavigateToRecipeDetail(recipe.id) },
                            favoriteIds = state.favoriteRecipeIds,
                            onFavoriteClick = {
                                onEvent(HomeEvent.ToggleFavorite(recipeId = recipe.id))
                            }
                        )
                    }

                    if (state.isLoadingMore) {
                        item(span = { GridItemSpan(2) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = orangeColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvancedFilterDialog(
    initialFilter: RecipeAdvancedFilter,
    categories: List<String>,
    orangeColor: Color,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onApply: (RecipeAdvancedFilter) -> Unit
) {
    var category by remember { mutableStateOf(initialFilter.category) }
    var area by remember { mutableStateOf(initialFilter.area ?: "") }
    var difficulty by remember { mutableStateOf(initialFilter.difficulty) }
    var maxTime by remember { mutableStateOf(initialFilter.maxCookingTime) }
    var minCal by remember { mutableStateOf(initialFilter.minCalories?.toString() ?: "") }
    var maxCal by remember { mutableStateOf(initialFilter.maxCalories?.toString() ?: "") }
    var sortBy by remember { mutableStateOf(initialFilter.sortBy) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("多维高级筛选", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("排序方式", fontSize = 12.sp, color = Color.Gray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(
                        listOf(
                            "popular" to "最热门",
                            "newest" to "最新",
                            "fastest" to "耗时最短",
                            "low_calorie" to "热量最低"
                        )
                    ) { (code, label) ->
                        FilterChip(
                            selected = sortBy == code,
                            onClick = { sortBy = code },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = orangeColor
                            )
                        )
                    }
                }

                Text("难度", fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(null to "不限", "Easy" to "简单", "Medium" to "中等", "Hard" to "困难").forEach { (code, label) ->
                        FilterChip(
                            selected = difficulty == code,
                            onClick = { difficulty = code },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = orangeColor
                            )
                        )
                    }
                }

                Text("最大烹饪耗时", fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(null to "不限", 15 to "≤15分", 30 to "≤30分", 60 to "≤60分").forEach { (mins, label) ->
                        FilterChip(
                            selected = maxTime == mins,
                            onClick = { maxTime = mins },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = orangeColor
                            )
                        )
                    }
                }

                if (categories.isNotEmpty()) {
                    Text("菜系分类", fontSize = 12.sp, color = Color.Gray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = category == null,
                                onClick = { category = null },
                                label = { Text("全部", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFFFF3E0),
                                    selectedLabelColor = orangeColor
                                )
                            )
                        }
                        items(categories) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFFFF3E0),
                                    selectedLabelColor = orangeColor
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("地区标签（如 四川、广东）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minCal,
                        onValueChange = { v -> minCal = v.filter { it.isDigit() } },
                        label = { Text("最低热量 kcal") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxCal,
                        onValueChange = { v -> maxCal = v.filter { it.isDigit() } },
                        label = { Text("最高热量 kcal") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApply(
                        RecipeAdvancedFilter(
                            category = category,
                            area = area.trim().ifBlank { null },
                            difficulty = difficulty,
                            maxCookingTime = maxTime,
                            minCalories = minCal.toIntOrNull(),
                            maxCalories = maxCal.toIntOrNull(),
                            sortBy = sortBy
                        )
                    )
                }
            ) {
                Text("应用筛选", color = orangeColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onReset) {
                    Text("重置", color = Color.Gray)
                }
                TextButton(onClick = onDismiss) {
                    Text("取消", color = Color.Gray)
                }
            }
        }
    )
}
