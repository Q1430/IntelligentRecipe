package com.prictice.intelligentrecipe.ui.pantry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryScreen(
    state: PantryState,
    onEvent: (PantryEvent) ->Unit,
    onBackClick:() -> Unit,
    onNavigateToSmartMatch:()->Unit, //跳转到匹配结果页
    onNavigateToAddIngredient:()->Unit//添加食材
){
    val orangeColor = Color(0xFFF28E2B)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("收纳冰箱", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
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
            //右下角的添加按钮
            FloatingActionButton(
                onClick = onNavigateToAddIngredient,
                containerColor = orangeColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 80.dp)
            ){
                Icon(Icons.Default.Add, contentDescription = "添加食材")
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                //搜索栏（点击 TopAppBar 搜索图标后展开）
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
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .height(48.dp),
                        placeholder = { Text("搜索冰箱食材…", color = Color.Gray, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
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

//                //横向分类筛选
//                LazyRow(
//                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
//                    horizontalArrangement = Arrangement.spacedBy(12.dp),
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    items(state.categories) { category ->
//                        val isSelected = category == state.selectedCategory
//
//                        Box(
//                            modifier = Modifier
//                                .clip(RoundedCornerShape(20.dp))
//                                .background(if (isSelected) orangeColor else Color(0xFFFFF3E0))
//                                .clickable { onEvent(PantryEvent.CategorySelected(category)) }
//                                .padding(horizontal = 16.dp, vertical = 6.dp)
//                        ) {
//                            Text(
//                                text = category,
//                                color = if (isSelected) Color.White else orangeColor,
//                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
//                                fontSize = 13.sp
//                            )
//                        }
//                    }
//                }
//
//                Spacer(modifier = Modifier.height(8.dp))

                //食材列表
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = orangeColor)
                    }
                } else if (state.items.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("冰箱空空如也，快去添加食材吧~", color = Color.Gray)
                    }
                } else {
                    //先按分类过滤，再按搜索关键词过滤
                    val filteredItems = state.items
                        .filter { state.selectedCategory == "全部" || it.category == state.selectedCategory }
                        .filter {
                            state.searchQuery.isBlank() ||
                                    it.name.contains(state.searchQuery, ignoreCase = true)
                        }

                    if (filteredItems.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("没有找到匹配的食材", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredItems, key = { it.id }) { item ->
                                PantryItemRow(
                                    item = item,
                                    //删除使用冰箱记录ID（PantryDto.id），与后端 DELETE /api/pantry/{id} 对齐
                                    onDeleteClick = { onEvent(PantryEvent.DeleteItem(item.id)) }
                                )
                            }

                            //底部留白，防止被按钮遮挡
                            item { Spacer(modifier = Modifier.height(100.dp)) }
                        }
                    }
                }
            }

            Button(
                onClick = onNavigateToSmartMatch,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                shape = RoundedCornerShape(27.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("智能据材找菜", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun PantryScreenPreview() {

}