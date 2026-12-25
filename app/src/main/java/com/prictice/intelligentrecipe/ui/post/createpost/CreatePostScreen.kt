package com.prictice.intelligentrecipe.ui.post.createpost

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    state: CreatePostState,
    onEvent: (CreatePostEvent) -> Unit,
    onBackClick: () -> Unit,
    onPostSuccess: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current
    // 正文 + 图片合并容器
    val contentInteraction = remember { MutableInteractionSource() }
    val contentFocused by contentInteraction.collectIsFocusedAsState()

    //系统图片选择器，最多一次选9张
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 9)
    ) { uris ->
        if (uris.isNotEmpty()){
            onEvent(CreatePostEvent.ImagesSelected (uris))
        }

    }
    // 发布成功后弹 Toast 并跳转社区广场
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, state.successMessage ?: "发布成功！", Toast.LENGTH_SHORT).show()
            onPostSuccess()
        }
    }

    //食谱选择弹窗
    if(state.showRecipePickerDialog){
        AlertDialog(
            onDismissRequest = {onEvent(CreatePostEvent.DismissRecipePicker)},
            title = { Text("选择关联食谱", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = state.recipeSearchQuery,
                        onValueChange = {
                            onEvent(CreatePostEvent.RecipeSearchQueryChanged(it))
                        },
                        placeholder = {Text("搜索食谱…", fontSize = 14.sp)},
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = orangeColor,
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            cursorColor = orangeColor
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // 加载中
                    if (state.isLoadingRecipes) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = orangeColor
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 食谱列表
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(state.availableRecipes, key = { it.id }) { recipe ->
                            RecipePickerItem(
                                recipe = recipe,
                                orangeColor = orangeColor,
                                onClick = {
                                    onEvent(CreatePostEvent.RecipeSelected(recipe.id, recipe.title))
                                }
                            )
                        }

                        if (!state.isLoadingRecipes && state.availableRecipes.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("没有找到食谱", color = Color.Gray, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { onEvent(CreatePostEvent.DismissRecipePicker) }) {
                    Text("取消", color = Color.Gray)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                TopAppBar(
                    title = {
                        Text(
                            text = if (state.isEditMode) "编辑动态" else "发动态",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.Black)
                        }
                    },
                    actions = {
                        // 发布/保存按钮
                        TextButton(
                            onClick = { onEvent(CreatePostEvent.Submit) },
                            enabled = !state.isLoading
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    color = orangeColor,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (state.isEditMode) "保存" else "发布",
                                    color = orangeColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
                HorizontalDivider(color = Color(0xFFF0F0F0))
            }
        },
        containerColor = Color.White
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // 标题输入框
            OutlinedTextField(
                value = state.title,
                onValueChange = { onEvent(CreatePostEvent.TitleChanged(it)) },
                placeholder = { Text("添加标题（必填）", fontSize = 15.sp, color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = orangeColor,
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    cursorColor = orangeColor
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

//            // 正文输入框
//            OutlinedTextField(
//                value = state.content,
//                onValueChange = { onEvent(CreatePostEvent.ContentChanged(it)) },
//                placeholder = { Text("分享你的美食心得…", fontSize = 15.sp, color = Color.Gray) },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(240.dp),
//                shape = RoundedCornerShape(12.dp),
//                colors = OutlinedTextFieldDefaults.colors(
//                    focusedBorderColor = orangeColor,
//                    unfocusedBorderColor = Color(0xFFE0E0E0),
//                    cursorColor = orangeColor
//                )
//            )

//            //图片选择栏
//            LazyRow(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(top = 4.dp),
//                horizontalArrangement = Arrangement.spacedBy(8.dp),
//                contentPadding = PaddingValues(horizontal =  16.dp)
//            ) {
//                items(state.selectedImageUris, key = {it.toString()}){uri ->
//                    ImageThumbnailItem(
//                        uri = uri,
//                        onRemove = {onEvent(CreatePostEvent.ImageRemoved(uri))}
//                    )
//                }
//                if (state.selectedImageUris.size<9){
//                    item{
//                        AddImageButton(
//                            onClick = {
//                                imageLauncher.launch(
//                                    PickVisualMediaRequest(
//                                        ActivityResultContracts.PickVisualMedia.ImageOnly
//                                    )
//                                )
//                            }
//                        )
//                    }
//                }
//            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (contentFocused) orangeColor else Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Column {
                    // 正文输入
                    BasicTextField(
                        value = state.content,
                        onValueChange = { onEvent(CreatePostEvent.ContentChanged(it)) },
                        interactionSource = contentInteraction,
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 15.sp,
                            color = Color(0xFF333333)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 160.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        decorationBox = { innerTextField ->
                            Box {
                                if (state.content.isEmpty()) {
                                    Text("分享你的美食心得…", fontSize = 15.sp, color = Color.Gray)
                                }
                                innerTextField()
                            }
                        }
                    )

                    HorizontalDivider(color = Color(0xFFEEEEEE))

                    // 图片缩略图（已有网络图 + 新选本地图） + 加号
                    val totalImageCount = state.existingImageUrls.size + state.selectedImageUris.size
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.existingImageUrls, key = { "remote_$it" }) { url ->
                            ImageModelThumbnailItem(
                                model = url,
                                onRemove = { onEvent(CreatePostEvent.ExistingImageRemoved(url)) }
                            )
                        }
                        items(state.selectedImageUris, key = { it.toString() }) { uri ->
                            ImageThumbnailItem(
                                uri = uri,
                                onRemove = { onEvent(CreatePostEvent.ImageRemoved(uri)) }
                            )
                        }
                        if (totalImageCount < 9) {
                            item {
                                AddImageButton(
                                    onClick = {
                                        imageLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 关联食谱行
            if (state.relatedRecipeId == null) {
                // 未选择：点击打开弹窗
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                        .clickable { onEvent(CreatePostEvent.ShowRecipePicker) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "关联食谱",
                        tint = Color(0xFFAAAAAA),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "关联食谱（可选）",
                        fontSize = 15.sp,
                        color = Color(0xFFAAAAAA),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,  // 需要 import material.icons.filled.ChevronRight
                        contentDescription = null,
                        tint = Color(0xFFCCCCCC),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                // 已选择：显示食谱名 + 清除按钮
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF3E0))
                        .border(1.dp, orangeColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "已关联食谱",
                        tint = orangeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = state.relatedRecipeName ?: "已关联食谱",
                        fontSize = 15.sp,
                        color = orangeColor,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = { onEvent(CreatePostEvent.ClearRelatedRecipe) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "清除",
                            tint = orangeColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 错误提示
            if (state.error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = state.error,
                        color = Color(0xFFD32F2F),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 字数提示
            Text(
                text = "${state.content.length} 字",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}
