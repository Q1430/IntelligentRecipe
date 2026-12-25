package com.prictice.intelligentrecipe.ui.shopping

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.ShoppingListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    state: ShoppingListState,
    onEvent: (ShoppingListEvent) -> Unit,
    onBackClick: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(ShoppingListEvent.DismissMessage)
        }
    }

    if (state.showAddDialog) {
        AddShoppingItemDialog(
            suggestions = state.ingredientSuggestions,
            orangeColor = orangeColor,
            isSubmitting = state.isOperating,
            onSearch = { onEvent(ShoppingListEvent.SearchIngredientSuggestions(it)) },
            onDismiss = { onEvent(ShoppingListEvent.DismissAddDialog) },
            onConfirm = { ingredientId, customName, quantity, unit ->
                onEvent(ShoppingListEvent.AddItem(ingredientId, customName, quantity, unit))
            }
        )
    }

    if (state.showCheckoutDialog) {
        val checkedCustomCount = state.checkedItems.count { it.ingredientId == null }
        CheckoutToPantryDialog(
            checkedCount = state.checkedItems.size,
            checkedCustomCount = checkedCustomCount,
            orangeColor = orangeColor,
            isSubmitting = state.isOperating,
            onDismiss = { onEvent(ShoppingListEvent.DismissCheckoutDialog) },
            onConfirm = { location, days, clearSkippedCustom ->
                onEvent(ShoppingListEvent.ConfirmCheckout(location, days, clearSkippedCustom))
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("智能购物清单", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (state.checkedItems.isNotEmpty()) {
                        TextButton(
                            onClick = { onEvent(ShoppingListEvent.ClearChecked) },
                            enabled = !state.isOperating
                        ) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("清空已购", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(ShoppingListEvent.OpenAddDialog) },
                containerColor = orangeColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = if (state.checkedItems.isNotEmpty()) 72.dp else 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加清单项")
            }
        },
        containerColor = Color(0xFFF9F9F9)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = orangeColor)
                    }
                }
                state.items.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("购物清单空空如也", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("可手动添加，或在菜谱详情/智能推荐中一键导入缺料", fontSize = 12.sp, color = Color(0xFF9E9E9E))
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (state.pendingItems.isNotEmpty()) {
                            item {
                                Text(
                                    text = "待采购 (${state.pendingItems.size})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF616161)
                                )
                            }
                            items(state.pendingItems, key = { it.id }) { item ->
                                ShoppingItemCard(
                                    item = item,
                                    orangeColor = orangeColor,
                                    onCheckedChange = { onEvent(ShoppingListEvent.ToggleChecked(item.id, it)) },
                                    onDelete = { onEvent(ShoppingListEvent.DeleteItem(item.id)) }
                                )
                            }
                        }

                        if (state.checkedItems.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "已买到 (${state.checkedItems.size})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9E9E9E)
                                )
                            }
                            items(state.checkedItems, key = { it.id }) { item ->
                                ShoppingItemCard(
                                    item = item,
                                    orangeColor = orangeColor,
                                    onCheckedChange = { onEvent(ShoppingListEvent.ToggleChecked(item.id, it)) },
                                    onDelete = { onEvent(ShoppingListEvent.DeleteItem(item.id)) }
                                )
                            }
                        }

                        item { Spacer(modifier = Modifier.height(90.dp)) }
                    }
                }
            }

            // 底部一键同步入库虚拟冰箱 CTA
            if (state.checkedItems.isNotEmpty()) {
                Button(
                    onClick = { onEvent(ShoppingListEvent.OpenCheckoutDialog) },
                    enabled = !state.isOperating,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(26.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(Icons.Default.Kitchen, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "采购完成 · 一键入库冰箱 (${state.checkedItems.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingListItem,
    orangeColor: Color,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val qtyText = if (item.unit.isNotBlank() && !item.quantity.endsWith(item.unit)) {
        "${item.quantity} ${item.unit}"
    } else {
        item.quantity
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable { onCheckedChange(!item.isChecked) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isChecked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = orangeColor)
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.displayName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.isChecked) Color.Gray else Color.Black,
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                )
                if (item.ingredientId == null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFF3E5F5))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("自定义", fontSize = 10.sp, color = Color(0xFF7B1FA2))
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = qtyText, fontSize = 12.sp, color = Color.Gray)
                if (!item.sourceRecipeTitle.isNullOrBlank()) {
                    Text(
                        text = "来自：${item.sourceRecipeTitle}",
                        fontSize = 11.sp,
                        color = orangeColor
                    )
                }
            }
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.DeleteOutline,
                contentDescription = "删除",
                tint = Color(0xFF9E9E9E),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AddShoppingItemDialog(
    suggestions: List<Ingredient>,
    orangeColor: Color,
    isSubmitting: Boolean,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (ingredientId: Long?, customName: String?, quantity: String, unit: String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var selectedIngredient by remember { mutableStateOf<Ingredient?>(null) }
    var quantity by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("添加购物清单项", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        selectedIngredient = null
                        onSearch(it)
                    },
                    label = { Text("搜索食材字典或输入自定义名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedIngredient != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF3E0))
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = orangeColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("已关联字典食材：${selectedIngredient!!.name}（结算可自动入库）", fontSize = 12.sp, color = orangeColor)
                    }
                } else if (suggestions.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 140.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(suggestions, key = { it.id }) { ing ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF7F7F7))
                                    .clickable {
                                        selectedIngredient = ing
                                        nameInput = ing.name
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ing.name, fontSize = 13.sp, color = Color.Black)
                                Text(ing.category, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }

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
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val ing = selectedIngredient
                    onConfirm(
                        ing?.id,
                        if (ing == null) nameInput else null,
                        quantity,
                        unit
                    )
                },
                enabled = !isSubmitting && (selectedIngredient != null || nameInput.isNotBlank())
            ) {
                Text("加入清单", color = orangeColor, fontWeight = FontWeight.Bold)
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
private fun CheckoutToPantryDialog(
    checkedCount: Int,
    checkedCustomCount: Int,
    orangeColor: Color,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (storageLocation: String, shelfLifeDays: Int?, clearSkippedCustom: Boolean) -> Unit
) {
    var location by remember { mutableStateOf("FRIDGE") }
    var daysText by remember { mutableStateOf("7") }
    var clearSkippedCustom by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("同步入库虚拟冰箱", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "将已勾选的 $checkedCount 项采购物品中关联食材字典的条目同步入库虚拟冰箱。",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Text("默认存放区域", fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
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
                    value = daysText,
                    onValueChange = { input -> daysText = input.filter { it.isDigit() } },
                    label = { Text("默认保质期天数（1~365，留空不设）") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (checkedCustomCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF8F8F8))
                            .clickable { clearSkippedCustom = !clearSkippedCustom }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Checkbox(
                            checked = clearSkippedCustom,
                            onCheckedChange = { clearSkippedCustom = it },
                            colors = CheckboxDefaults.colors(checkedColor = orangeColor)
                        )
                        Text(
                            text = "同时清空已勾选的 $checkedCustomCount 项自定义条目（默认保留以防误删）",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val days = daysText.toIntOrNull()?.coerceIn(1, 365)
                    onConfirm(location, days, clearSkippedCustom)
                },
                enabled = !isSubmitting
            ) {
                Text("确认入库", color = orangeColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color.Gray)
            }
        }
    )
}
