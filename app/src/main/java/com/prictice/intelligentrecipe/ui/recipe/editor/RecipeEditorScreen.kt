package com.prictice.intelligentrecipe.ui.recipe.editor

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prictice.intelligentrecipe.domain.model.Ingredient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeEditorScreen(
    state: RecipeEditorState,
    onEvent: (RecipeEditorEvent) -> Unit,
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    var pickingStepIndex by remember { mutableIntStateOf(-1) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onEvent(RecipeEditorEvent.CoverSelected(uri))
    }

    val stepImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && pickingStepIndex >= 0) {
            onEvent(RecipeEditorEvent.StepImageSelected(pickingStepIndex, uri))
        }
        pickingStepIndex = -1
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            Toast.makeText(context, state.savedMessage ?: "保存成功", Toast.LENGTH_SHORT).show()
            onSaveSuccess()
        }
    }

    LaunchedEffect(state.error) {
        if (state.error != null) {
            Toast.makeText(context, state.error, Toast.LENGTH_SHORT).show()
            onEvent(RecipeEditorEvent.DismissError)
        }
    }

    if (state.showIngredientPicker) {
        AddRecipeIngredientDialog(
            suggestions = state.ingredientSuggestions,
            orangeColor = orangeColor,
            onSearch = { onEvent(RecipeEditorEvent.SearchIngredient(it)) },
            onDismiss = { onEvent(RecipeEditorEvent.DismissIngredientPicker) },
            onConfirm = { ing, amount, note ->
                onEvent(RecipeEditorEvent.AddIngredient(ing, amount, note))
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditMode) "编辑菜谱" else "创作原创菜谱",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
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
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = orangeColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.isRejectedForNonAdmin) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFEBEE))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "该菜谱已被管理员审核驳回/下架，普通用户无法直接重新发布。您可以修改内容并保存为草稿后联系管理员重新审核。",
                            fontSize = 12.sp,
                            color = Color(0xFFC62828),
                            lineHeight = 18.sp
                        )
                    }
                }

                // 封面图选择
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFEEEEEE))
                        .clickable {
                            coverPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val coverModel: Any? = state.localCoverUri ?: state.coverImageUrl.ifBlank { null }
                    if (coverModel != null) {
                        AsyncImage(
                            model = coverModel,
                            contentDescription = "菜谱封面",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("点击上传菜谱封面图", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }

                // 基础信息卡片
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { onEvent(RecipeEditorEvent.TitleChanged(it)) },
                        label = { Text("菜谱标题（必填）") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = { onEvent(RecipeEditorEvent.DescriptionChanged(it)) },
                        label = { Text("菜谱简介 / 亮点") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.category,
                            onValueChange = { onEvent(RecipeEditorEvent.CategoryChanged(it)) },
                            label = { Text("分类（如 家常菜）") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = state.area,
                            onValueChange = { onEvent(RecipeEditorEvent.AreaChanged(it)) },
                            label = { Text("地区（如 四川）") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.cookingTime,
                            onValueChange = { onEvent(RecipeEditorEvent.CookingTimeChanged(it)) },
                            label = { Text("耗时（分钟）") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = state.servings,
                            onValueChange = { onEvent(RecipeEditorEvent.ServingsChanged(it)) },
                            label = { Text("份量（人份）") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("烹饪难度", fontSize = 12.sp, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Easy" to "简单", "Medium" to "中等", "Hard" to "困难").forEach { (code, label) ->
                            FilterChip(
                                selected = state.difficulty == code,
                                onClick = { onEvent(RecipeEditorEvent.DifficultyChanged(code)) },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFFFF3E0),
                                    selectedLabelColor = orangeColor
                                )
                            )
                        }
                    }
                }

                // 食材清单卡片
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("所需食材 (${state.ingredients.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        TextButton(onClick = { onEvent(RecipeEditorEvent.OpenIngredientPicker) }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = orangeColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("添加食材", color = orangeColor, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (state.ingredients.isEmpty()) {
                        Text("点击右上角从食材字典添加配料", fontSize = 12.sp, color = Color.Gray)
                    } else {
                        state.ingredients.forEachIndexed { idx, ing ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF9F9F9))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ing.name, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                Text(ing.amount, color = Color.DarkGray, fontSize = 13.sp)
                                if (ing.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("(${ing.note})", color = Color.Gray, fontSize = 12.sp)
                                }
                                IconButton(
                                    onClick = { onEvent(RecipeEditorEvent.RemoveIngredient(idx)) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "移除", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                // 图文步骤卡片
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("烹饪步骤 (${state.steps.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        TextButton(onClick = { onEvent(RecipeEditorEvent.AddStep) }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = orangeColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("增加一步", color = orangeColor, fontWeight = FontWeight.Bold)
                        }
                    }

                    state.steps.forEachIndexed { idx, step ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF9F9F9))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("步骤 ${idx + 1}", fontWeight = FontWeight.Bold, color = orangeColor, fontSize = 13.sp)
                                Row {
                                    TextButton(
                                        onClick = {
                                            pickingStepIndex = idx
                                            stepImagePicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = orangeColor, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("配图", color = orangeColor, fontSize = 12.sp)
                                    }
                                    if (state.steps.size > 1) {
                                        IconButton(
                                            onClick = { onEvent(RecipeEditorEvent.RemoveStep(idx)) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "删除步骤", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = step.content,
                                onValueChange = { onEvent(RecipeEditorEvent.StepContentChanged(idx, it)) },
                                placeholder = { Text("输入该步骤详细操作说明...") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            val previewModel: Any? = step.localImageUri ?: step.imageUrl
                            if (previewModel != null) {
                                AsyncImage(
                                    model = previewModel,
                                    contentDescription = "步骤配图",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    }
                }

                // 底部操作按钮：存草稿 / 立即发布（被驳回菜谱非管理员仅可保存为草稿）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEvent(RecipeEditorEvent.Submit("DRAFT")) },
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("存为草稿", color = orangeColor, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onEvent(RecipeEditorEvent.Submit("PUBLISHED")) },
                        enabled = !state.isSubmitting && !state.isRejectedForNonAdmin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = orangeColor,
                            disabledContainerColor = Color(0xFFBDBDBD)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = when {
                                    state.isRejectedForNonAdmin -> "需管理员审核上架"
                                    state.isEditMode -> "保存并发布"
                                    else -> "发布菜谱"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AddRecipeIngredientDialog(
    suggestions: List<Ingredient>,
    orangeColor: Color,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (Ingredient, amount: String, note: String) -> Unit
) {
    var keyword by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Ingredient?>(null) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("添加菜谱食材", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = keyword,
                    onValueChange = {
                        keyword = it
                        selected = null
                        onSearch(it)
                    },
                    label = { Text("搜索食材字典") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (selected != null) {
                    Text("已选食材：${selected!!.name}", color = orangeColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                } else {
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
                                    .background(Color(0xFFF6F6F6))
                                    .clickable {
                                        selected = ing
                                        keyword = ing.name
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ing.name, fontSize = 13.sp)
                                Text(ing.category, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("用量（如 2个、200g）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("处理备注（可选，如 切块）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selected?.let { onConfirm(it, amount, note) } },
                enabled = selected != null
            ) {
                Text("添加", color = orangeColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color.Gray)
            }
        }
    )
}
