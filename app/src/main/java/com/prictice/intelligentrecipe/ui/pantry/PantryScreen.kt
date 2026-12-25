package com.prictice.intelligentrecipe.ui.pantry

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prictice.intelligentrecipe.domain.model.UserPantry
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryScreen(
    state: PantryState,
    onEvent: (PantryEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToSmartMatch: () -> Unit,
    onNavigateToAddIngredient: () -> Unit,
    onNavigateToShoppingList: () -> Unit,
    onNavigateToAiKitchen: () -> Unit = {},
    onNavigateToMealPlan: () -> Unit = {}
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(PantryEvent.DismissMessage)
        }
    }

    state.editingItem?.let { item ->
        EditPantryItemDialog(
            item = item,
            orangeColor = orangeColor,
            isSaving = state.isOperating,
            onDismiss = { onEvent(PantryEvent.DismissEditDialog) },
            onSave = { quantity, unit, location, expiration ->
                onEvent(
                    PantryEvent.SaveItemEdit(
                        id = item.id,
                        quantity = quantity,
                        unit = unit,
                        storageLocation = location,
                        expiration = expiration
                    )
                )
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("虚拟冰箱", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToShoppingList) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "购物清单",
                            tint = orangeColor
                        )
                    }
                    IconButton(onClick = { onEvent(PantryEvent.ToggleSearchBar) }) {
                        Icon(
                            imageVector = if (state.isSearchBarVisible) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "搜索"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddIngredient,
                containerColor = orangeColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 80.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加食材")
            }
        },
        containerColor = Color(0xFFF9F9F9)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 搜索栏
                AnimatedVisibility(
                    visible = state.isSearchBarVisible,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { onEvent(PantryEvent.SearchQueryChanged(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        placeholder = { Text("搜索冰箱食材...", fontSize = 14.sp, color = Color.Gray) },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = orangeColor,
                            unfocusedContainerColor = Color(0xFFF5F5F5),
                            focusedContainerColor = Color(0xFFF5F5F5)
                        ),
                        singleLine = true
                    )
                }

                // 厨房快捷入口条：AI 智能厨房 / 周膳食计划 / 购物清单
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KitchenShortcutChip(
                        label = "AI 厨房",
                        bgColor = Color(0xFFFFF3E0),
                        textColor = orangeColor,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToAiKitchen
                    )
                    KitchenShortcutChip(
                        label = "周膳食计划",
                        bgColor = Color(0xFFE8F5E9),
                        textColor = Color(0xFF2E7D32),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToMealPlan
                    )
                    KitchenShortcutChip(
                        label = "购物清单",
                        bgColor = Color(0xFFE3F2FD),
                        textColor = Color(0xFF1565C0),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToShoppingList
                    )
                }

                // 存放区域分区筛选（全部 / 冷藏 / 冷冻 / 常温）
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    items(StorageLocationFilter.entries) { filter ->
                        val isSelected = state.selectedLocation == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) orangeColor else Color(0xFFFFF3E0))
                                .clickable { onEvent(PantryEvent.LocationSelected(filter)) }
                                .padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = filter.label,
                                color = if (isSelected) Color.White else orangeColor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // 临期/过期预警横幅
                if (state.expiringItems.isNotEmpty()) {
                    val bannerBg = if (state.expiredCount > 0) Color(0xFFFFEBEE) else Color(0xFFFFF3E0)
                    val bannerAccent = if (state.expiredCount > 0) Color(0xFFD32F2F) else Color(0xFFE65100)
                    val summary = buildString {
                        if (state.expiredCount > 0) append("${state.expiredCount} 项已过期")
                        if (state.expiredCount > 0 && state.expiringSoonCount > 0) append("，")
                        if (state.expiringSoonCount > 0) append("${state.expiringSoonCount} 项3天内临期")
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bannerBg)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = bannerAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = summary,
                            color = bannerAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.expiredCount > 0) {
                            TextButton(
                                onClick = { onEvent(PantryEvent.ClearExpired) },
                                enabled = !state.isOperating,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteSweep,
                                    contentDescription = null,
                                    tint = bannerAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("清过期", color = bannerAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 食材列表
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = orangeColor)
                    }
                } else if (state.items.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("当前分区还没有食材，点击右下角 + 添加吧~", color = Color.Gray)
                    }
                } else {
                    val filteredItems = state.items.filter {
                        state.searchQuery.isBlank() ||
                            it.name.contains(state.searchQuery, ignoreCase = true)
                    }

                    if (filteredItems.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("没有找到匹配的食材", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredItems, key = { it.id }) { item ->
                                PantryItemRow(
                                    item = item,
                                    onEditClick = { onEvent(PantryEvent.OpenEditDialog(item)) },
                                    onDeleteClick = { onEvent(PantryEvent.DeleteItem(item.id)) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(100.dp)) }
                        }
                    }
                }
            }

            // 底部核心行动栏：智能推荐 2.0 + 购物清单
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToShoppingList,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(25.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = orangeColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("购物清单", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = orangeColor)
                }

                Button(
                    onClick = onNavigateToSmartMatch,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(25.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("智能推荐 2.0", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditPantryItemDialog(
    item: UserPantry,
    orangeColor: Color,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (quantity: String, unit: String, location: String, expiration: String) -> Unit
) {
    var quantity by remember(item.id) { mutableStateOf(item.quantity) }
    var unit by remember(item.id) { mutableStateOf(item.unit) }
    var location by remember(item.id) { mutableStateOf(item.storageLocation.uppercase()) }
    var expiration by remember(item.id) {
        mutableStateOf(if (item.expireDate == "未设置过期时间") "" else item.expireDate)
    }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("Asia/Shanghai"))
                            .toLocalDate()
                        expiration = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    }
                    showDatePicker = false
                }) {
                    Text("确定", color = orangeColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消", color = Color.Gray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("编辑「${item.name}」", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("数量") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("单位") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("存放区域", fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("FRIDGE" to "冷藏", "FREEZER" to "冷冻", "PANTRY" to "常温").forEach { (code, label) ->
                        FilterChip(
                            selected = location == code,
                            onClick = { location = code },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = orangeColor
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = expiration,
                    onValueChange = {},
                    label = { Text("过期日期 (yyyy-MM-dd)") },
                    readOnly = true,
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "选日期", tint = orangeColor)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(quantity, unit, location, expiration) },
                enabled = !isSaving
            ) {
                Text("保存", color = orangeColor, fontWeight = FontWeight.Bold)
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
private fun KitchenShortcutChip(
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}
