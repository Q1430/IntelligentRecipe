package com.prictice.intelligentrecipe.ui.pantry.add

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.Ingredient
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIngredientScreen(
    state: AddIngredientState,
    onEvent: (AddIngredientEvent) -> Unit,
    onBackClick: () -> Unit,
    onAddSuccess: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)

    //提交成功后通知导航层返回
    LaunchedEffect(state.submitSuccess) {
        if (state.submitSuccess) onAddSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("添加食材", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            //搜索栏
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { onEvent(AddIngredientEvent.SearchQueryChanged(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                placeholder = { Text("搜索食材名称…", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(25.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = orangeColor,
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedContainerColor = Color(0xFFF5F5F5)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            //已选食材卡片：选中后显示数量、过期日期输入
            if (state.selectedIngredient != null) {
                SelectedIngredientCard(
                    ingredient = state.selectedIngredient,
                    quantity = state.quantity,
                    unit = state.unit,
                    storageLocation = state.storageLocation,
                    expireDate = state.expireDate,
                    orangeColor = orangeColor,
                    onQuantityChange = { onEvent(AddIngredientEvent.QuantityChanged(it)) },
                    onUnitChange = { onEvent(AddIngredientEvent.UnitChanged(it)) },
                    onLocationChange = { onEvent(AddIngredientEvent.StorageLocationChanged(it)) },
                    onExpireDateChange = { onEvent(AddIngredientEvent.ExpireDateChanged(it)) },
                    onClear = { onEvent(AddIngredientEvent.ClearSelection) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            //错误提示
            state.error?.let { msg ->
                Text(text = msg, color = Color(0xFFE53935), fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
            }

            //食材搜索结果
            Box(modifier = Modifier.weight(1f)) {
                if (state.isLoading && state.ingredients.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = orangeColor)
                    }
                } else if (state.ingredients.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("没有找到匹配的食材", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.ingredients, key = { it.id }) { ingredient ->
                            IngredientPickerRow(
                                ingredient = ingredient,
                                isSelected = state.selectedIngredient?.id == ingredient.id,
                                orangeColor = orangeColor,
                                onClick = { onEvent(AddIngredientEvent.IngredientSelected(ingredient)) }
                            )
                        }
                    }
                }
            }

            //提交按钮
            Button(
                onClick = { onEvent(AddIngredientEvent.Submit) },
                enabled = !state.isSubmitting && state.selectedIngredient != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = orangeColor,
                    disabledContainerColor = orangeColor.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(27.dp)
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("加入冰箱", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun IngredientPickerRow(
    ingredient: Ingredient,
    isSelected: Boolean,
    orangeColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0xFFFFF3E0) else Color.White)
            .border(
                width = 1.dp,
                color = if (isSelected) orangeColor else Color(0xFFEEEEEE),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ingredient.imageUrl?.ifEmpty { " " },
                contentDescription = ingredient.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(28.dp).clip(CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = ingredient.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = ingredient.category, fontSize = 12.sp, color = Color.Gray)
        }
        if (isSelected) {
            Text("已选", color = orangeColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectedIngredientCard(
    ingredient: Ingredient,
    quantity: String,
    unit: String,
    storageLocation: String,
    expireDate: String,
    orangeColor: Color,
    onQuantityChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onExpireDateChange: (String) -> Unit,
    onClear: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneId.of("Asia/Shanghai"))
                            .toLocalDate()
                        onExpireDateChange(date.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE))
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFF3E0))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ingredient.imageUrl?.ifEmpty { " " },
                    contentDescription = ingredient.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(30.dp).clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(ingredient.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(ingredient.category, fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onClear) {
                Icon(Icons.Default.Close, contentDescription = "取消选择", tint = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = quantity,
                onValueChange = onQuantityChange,
                label = { Text("数量（如 500）") },
                singleLine = true,
                modifier = Modifier.weight(1.3f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = orangeColor,
                    focusedLabelColor = orangeColor
                )
            )
            OutlinedTextField(
                value = unit,
                onValueChange = onUnitChange,
                label = { Text("单位（g/个）") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = orangeColor,
                    focusedLabelColor = orangeColor
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("存放区：", fontSize = 12.sp, color = Color(0xFF6D4C41))
            listOf("FRIDGE" to "冷藏", "FREEZER" to "冷冻", "PANTRY" to "常温").forEach { (code, label) ->
                val selected = storageLocation == code
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) orangeColor else Color.White)
                        .clickable { onLocationChange(code) }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        color = if (selected) Color.White else Color.DarkGray,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = expireDate,
            onValueChange = {},
            label = { Text("过期日期（可选）") },
            singleLine = true,
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "选择日期", tint = orangeColor)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = orangeColor,
                focusedLabelColor = orangeColor
            )
        )
    }
}