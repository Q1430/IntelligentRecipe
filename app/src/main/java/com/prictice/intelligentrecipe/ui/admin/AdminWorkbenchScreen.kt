package com.prictice.intelligentrecipe.ui.admin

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prictice.intelligentrecipe.domain.model.AdminReportItem
import com.prictice.intelligentrecipe.domain.model.AdminUserItem
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.SensitiveWordItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWorkbenchScreen(
    state: AdminWorkbenchState,
    onEvent: (AdminWorkbenchEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToUserSpace: (Long) -> Unit
) {
    val adminPurple = Color(0xFF4A148C)
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    // 严格权限守卫：非管理员立即拦截并退出页面
    LaunchedEffect(state.accessDenied) {
        if (state.accessDenied) {
            Toast.makeText(context, "仅管理员账号可访问管理工作台", Toast.LENGTH_SHORT).show()
            onBackClick()
        }
    }

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(AdminWorkbenchEvent.DismissMessage)
        }
    }

    // 弹窗区
    state.handlingReport?.let { report ->
        HandleReportDialog(
            report = report,
            isSubmitting = state.isSubmitting,
            onDismiss = { onEvent(AdminWorkbenchEvent.DismissHandleReportDialog) },
            onSubmit = { status, note, removeTarget ->
                onEvent(AdminWorkbenchEvent.SubmitHandleReport(report.id, status, note, removeTarget))
            }
        )
    }

    state.togglingUser?.let { user ->
        val actionText = if (user.isBanned) "解封" else "封禁"
        AlertDialog(
            onDismissRequest = { onEvent(AdminWorkbenchEvent.DismissToggleUserDialog) },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = { Text("确认${actionText}该用户？", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (user.isBanned) {
                        "解封后用户「${user.displayName}」将恢复正常登录和使用。"
                    } else {
                        "封禁用户「${user.displayName}」后，服务端将立即吊销其全部登录令牌。"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { onEvent(AdminWorkbenchEvent.ConfirmToggleUserStatus) }) {
                    Text(
                        text = "确认$actionText",
                        color = if (user.isBanned) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(AdminWorkbenchEvent.DismissToggleUserDialog) }) {
                    Text("取消", color = Color.Gray)
                }
            }
        )
    }

    if (state.showAddSensitiveWordDialog) {
        AddSensitiveWordDialog(
            isSubmitting = state.isSubmitting,
            onDismiss = { onEvent(AdminWorkbenchEvent.DismissAddSensitiveWordDialog) },
            onConfirm = { word, cat -> onEvent(AdminWorkbenchEvent.AddSensitiveWord(word, cat)) }
        )
    }

    if (state.showIngredientDialog) {
        AdminIngredientUpsertDialog(
            editing = state.editingIngredient,
            isSubmitting = state.isSubmitting,
            onDismiss = { onEvent(AdminWorkbenchEvent.DismissIngredientDialog) },
            onConfirm = { name, cat, img -> onEvent(AdminWorkbenchEvent.SaveIngredient(name, cat, img)) }
        )
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = adminPurple,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("管理员工作台", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.Black)
                        }
                    },
                    actions = {
                        if (state.isAuthorized) {
                            IconButton(onClick = { onEvent(AdminWorkbenchEvent.RefreshCurrentTab) }) {
                                Icon(Icons.Default.Refresh, contentDescription = "刷新", tint = adminPurple)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )

                if (state.isAuthorized) {
                    val tabs = AdminTab.entries
                    val selectedIdx = tabs.indexOf(state.selectedTab).coerceAtLeast(0)
                    ScrollableTabRow(
                        selectedTabIndex = selectedIdx,
                        containerColor = Color.White,
                        contentColor = adminPurple,
                        edgePadding = 12.dp,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIdx]),
                                color = adminPurple,
                                height = 3.dp
                            )
                        },
                        divider = { HorizontalDivider(color = Color(0xFFF0F0F0)) }
                    ) {
                        tabs.forEach { tab ->
                            Tab(
                                selected = state.selectedTab == tab,
                                onClick = { onEvent(AdminWorkbenchEvent.SelectTab(tab)) },
                                text = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 14.sp,
                                        fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                        color = if (state.selectedTab == tab) adminPurple else Color.Gray
                                    )
                                }
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF6F6FA)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isCheckingAuth -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = adminPurple)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("正在校验管理员权限...", fontSize = 13.sp, color = Color.Gray)
                    }
                }
                !state.isAuthorized -> {
                    Text(
                        text = "无权访问管理工作台",
                        color = Color(0xFFD32F2F),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    when (state.selectedTab) {
                        AdminTab.OVERVIEW -> OverviewTabContent(state, adminPurple, orangeColor, onEvent)
                        AdminTab.REPORTS -> ReportsTabContent(
                            state = state,
                            accentColor = adminPurple,
                            onEvent = onEvent,
                            onNavigateToPostDetail = onNavigateToPostDetail,
                            onNavigateToRecipeDetail = onNavigateToRecipeDetail,
                            onNavigateToUserSpace = onNavigateToUserSpace
                        )
                        AdminTab.USERS -> UsersTabContent(state, adminPurple, onEvent, onNavigateToUserSpace)
                        AdminTab.RECIPES -> RecipesTabContent(state, adminPurple, onEvent, onNavigateToRecipeDetail)
                        AdminTab.DICTIONARY -> DictionaryTabContent(state, adminPurple, onEvent)
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewTabContent(
    state: AdminWorkbenchState,
    adminPurple: Color,
    orangeColor: Color,
    onEvent: (AdminWorkbenchEvent) -> Unit
) {
    if (state.isLoadingStats && state.stats == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = adminPurple)
        }
        return
    }
    val stats = state.stats
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("平台运营与 AI 消耗总览", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard("注册用户", "${stats?.totalUsers ?: 0}", Color(0xFF1565C0), Modifier.weight(1f)) {
                    onEvent(AdminWorkbenchEvent.SelectTab(AdminTab.USERS))
                }
                AdminMetricCard("菜谱总数", "${stats?.totalRecipes ?: 0}", Color(0xFF2E7D32), Modifier.weight(1f)) {
                    onEvent(AdminWorkbenchEvent.SelectTab(AdminTab.RECIPES))
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard("社区动态", "${stats?.totalPosts ?: 0}", orangeColor, Modifier.weight(1f)) {}
                AdminMetricCard(
                    title = "待处理举报",
                    value = "${stats?.pendingReports ?: 0}",
                    accent = if ((stats?.pendingReports ?: 0) > 0) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                ) {
                    onEvent(AdminWorkbenchEvent.SelectTab(AdminTab.REPORTS))
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard("AI 总调用", "${stats?.totalAiCalls ?: 0}", adminPurple, Modifier.weight(1f)) {}
                AdminMetricCard("AI Token 消耗", "${stats?.totalAiTokens ?: 0}", Color(0xFF00695C), Modifier.weight(1f)) {}
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("快捷治理入口", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onEvent(AdminWorkbenchEvent.SelectTab(AdminTab.REPORTS)) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("审核举报", fontSize = 12.sp, color = adminPurple) }
                        OutlinedButton(
                            onClick = { onEvent(AdminWorkbenchEvent.SelectTab(AdminTab.DICTIONARY)) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("敏感词/字典", fontSize = 12.sp, color = adminPurple) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun ReportsTabContent(
    state: AdminWorkbenchState,
    accentColor: Color,
    onEvent: (AdminWorkbenchEvent) -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit,
    onNavigateToUserSpace: (Long) -> Unit
) {
    val filters = listOf("PENDING" to "待处理", "RESOLVED" to "已核实", "REJECTED" to "已驳回", "" to "全部")
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { (key, label) ->
                FilterChip(
                    selected = state.reportStatusFilter == key,
                    onClick = { onEvent(AdminWorkbenchEvent.SetReportStatusFilter(key)) },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFEDE7F6),
                        selectedLabelColor = accentColor
                    )
                )
            }
        }

        if (state.isLoadingReports && state.reports.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor)
            }
        } else if (state.reports.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂无符合条件的举报工单", color = Color.Gray, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.reports, key = { it.id }) { report ->
                    AdminReportCard(
                        report = report,
                        accentColor = accentColor,
                        onInspectTarget = {
                            when (report.targetType.uppercase()) {
                                "POST" -> onNavigateToPostDetail(report.targetId)
                                "RECIPE" -> onNavigateToRecipeDetail(report.targetId)
                                "USER" -> onNavigateToUserSpace(report.targetId)
                            }
                        },
                        onHandleClick = { onEvent(AdminWorkbenchEvent.OpenHandleReportDialog(report)) }
                    )
                }
                if (state.hasMoreReports) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TextButton(onClick = { onEvent(AdminWorkbenchEvent.LoadMoreReports) }) {
                                Text("加载更多工单", color = accentColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReportCard(
    report: AdminReportItem,
    accentColor: Color,
    onInspectTarget: () -> Unit,
    onHandleClick: () -> Unit
) {
    val (statusLabel, statusBg, statusColor) = when (report.status.uppercase()) {
        "RESOLVED" -> Triple("已处理", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        "REJECTED" -> Triple("已驳回", Color(0xFFEEEEEE), Color.Gray)
        else -> Triple("待处理", Color(0xFFFFEBEE), Color(0xFFD32F2F))
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("工单 #${report.id} · ${report.targetType} #${report.targetId}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(statusLabel, fontSize = 11.sp, color = statusColor, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("原因：${report.reason}", fontSize = 13.sp, color = Color(0xFF333333))
            if (report.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("说明：${report.description}", fontSize = 12.sp, color = Color.Gray)
            }
            if (report.handleNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("处理备注：${report.handleNote}", fontSize = 12.sp, color = Color(0xFF2E7D32))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(report.createdAt, fontSize = 11.sp, color = Color(0xFF9E9E9E))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (report.targetType.uppercase() in listOf("POST", "RECIPE", "USER")) {
                        TextButton(onClick = onInspectTarget) {
                            Text("查看目标", fontSize = 12.sp, color = Color(0xFF1565C0))
                        }
                    }
                    if (report.status.equals("PENDING", ignoreCase = true)) {
                        Button(
                            onClick = onHandleClick,
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text("审核处理", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsersTabContent(
    state: AdminWorkbenchState,
    accentColor: Color,
    onEvent: (AdminWorkbenchEvent) -> Unit,
    onNavigateToUserSpace: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.userSearchQuery,
                    onValueChange = { onEvent(AdminWorkbenchEvent.UserSearchChanged(it)) },
                    placeholder = { Text("搜索用户名/昵称/邮箱", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { onEvent(AdminWorkbenchEvent.SearchUsers) }) {
                    Icon(Icons.Default.Search, contentDescription = "搜索", tint = accentColor)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("" to "全部", "ACTIVE" to "正常", "BANNED" to "已封禁").forEach { (key, label) ->
                    FilterChip(
                        selected = state.userStatusFilter == key,
                        onClick = { onEvent(AdminWorkbenchEvent.SetUserStatusFilter(key)) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFEDE7F6),
                            selectedLabelColor = accentColor
                        )
                    )
                }
            }
        }

        if (state.isLoadingUsers && state.users.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.users, key = { it.id }) { user ->
                    AdminUserCard(
                        user = user,
                        isSelf = state.currentAdminUserId == user.id,
                        onUserClick = { onNavigateToUserSpace(user.id) },
                        onToggleStatus = { onEvent(AdminWorkbenchEvent.RequestToggleUserStatus(user)) }
                    )
                }
                if (state.hasMoreUsers) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TextButton(onClick = { onEvent(AdminWorkbenchEvent.LoadMoreUsers) }) {
                                Text("加载更多用户", color = accentColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUserCard(
    user: AdminUserItem,
    isSelf: Boolean,
    onUserClick: () -> Unit,
    onToggleStatus: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onUserClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(user.displayName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (user.isAdmin) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFEDE7F6))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text("ADMIN", fontSize = 10.sp, color = Color(0xFF4A148C), fontWeight = FontWeight.Bold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (user.isBanned) Color(0xFFFFEBEE) else Color(0xFFE8F5E9))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (user.isBanned) "已封禁" else "正常",
                            fontSize = 10.sp,
                            color = if (user.isBanned) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "#${user.id} · @${user.username}" + if (user.email.isNotBlank()) " · ${user.email}" else "",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!isSelf) {
                TextButton(onClick = onToggleStatus) {
                    Text(
                        text = if (user.isBanned) "解封" else "封禁",
                        color = if (user.isBanned) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            } else {
                Text("当前账号", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
private fun RecipesTabContent(
    state: AdminWorkbenchState,
    accentColor: Color,
    onEvent: (AdminWorkbenchEvent) -> Unit,
    onNavigateToRecipeDetail: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.recipeSearchQuery,
                    onValueChange = { onEvent(AdminWorkbenchEvent.RecipeSearchChanged(it)) },
                    placeholder = { Text("按关键词搜索菜谱", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { onEvent(AdminWorkbenchEvent.SearchRecipes) }) {
                    Icon(Icons.Default.Search, contentDescription = "搜索", tint = accentColor)
                }
            }

            // 按菜谱 ID 直接审核（支持草稿/驳回菜谱）
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = state.manualRecipeIdInput,
                    onValueChange = { onEvent(AdminWorkbenchEvent.ManualRecipeIdChanged(it)) },
                    placeholder = { Text("输入菜谱 ID 快捷审核", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
                val targetId = state.manualRecipeIdInput.toLongOrNull()
                TextButton(
                    enabled = targetId != null,
                    onClick = { targetId?.let { onEvent(AdminWorkbenchEvent.UpdateRecipeStatus(it, "PUBLISHED")) } }
                ) { Text("通过", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold) }
                TextButton(
                    enabled = targetId != null,
                    onClick = { targetId?.let { onEvent(AdminWorkbenchEvent.UpdateRecipeStatus(it, "REJECTED")) } }
                ) { Text("下架", fontSize = 12.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold) }
            }
        }

        if (state.isLoadingRecipes && state.recipes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.recipes, key = { it.id }) { recipe ->
                    AdminRecipeRowCard(
                        recipe = recipe,
                        onOpenDetail = { onNavigateToRecipeDetail(recipe.id) },
                        onChangeStatus = { newStatus ->
                            onEvent(AdminWorkbenchEvent.UpdateRecipeStatus(recipe.id, newStatus))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminRecipeRowCard(
    recipe: Recipe,
    onOpenDetail: () -> Unit,
    onChangeStatus: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "#${recipe.id} ${recipe.title}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = recipe.status,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (recipe.status) {
                        "REJECTED" -> Color(0xFFD32F2F)
                        "DRAFT" -> Color(0xFFEF6C00)
                        else -> Color(0xFF2E7D32)
                    }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onChangeStatus("PUBLISHED") }) {
                    Text("设为已发布", fontSize = 12.sp, color = Color(0xFF2E7D32))
                }
                TextButton(onClick = { onChangeStatus("REJECTED") }) {
                    Text("驳回下架", fontSize = 12.sp, color = Color(0xFFD32F2F))
                }
                TextButton(onClick = { onChangeStatus("DRAFT") }) {
                    Text("退回草稿", fontSize = 12.sp, color = Color(0xFFEF6C00))
                }
            }
        }
    }
}

@Composable
private fun DictionaryTabContent(
    state: AdminWorkbenchState,
    accentColor: Color,
    onEvent: (AdminWorkbenchEvent) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DictionarySubTab.entries.forEach { sub ->
                    FilterChip(
                        selected = state.dictionarySubTab == sub,
                        onClick = { onEvent(AdminWorkbenchEvent.SelectDictionarySubTab(sub)) },
                        label = { Text(sub.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFEDE7F6),
                            selectedLabelColor = accentColor
                        )
                    )
                }
            }
            Button(
                onClick = {
                    when (state.dictionarySubTab) {
                        DictionarySubTab.SENSITIVE_WORDS -> onEvent(AdminWorkbenchEvent.OpenAddSensitiveWordDialog)
                        DictionarySubTab.INGREDIENTS -> onEvent(AdminWorkbenchEvent.OpenCreateIngredientDialog)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text("新增", fontSize = 12.sp, color = Color.White)
            }
        }

        when (state.dictionarySubTab) {
            DictionarySubTab.SENSITIVE_WORDS -> {
                if (state.isLoadingSensitiveWords && state.sensitiveWords.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = accentColor)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.sensitiveWords, key = { it.id }) { wordItem ->
                            SensitiveWordRow(
                                item = wordItem,
                                onDelete = { onEvent(AdminWorkbenchEvent.DeleteSensitiveWord(wordItem.id)) }
                            )
                        }
                    }
                }
            }
            DictionarySubTab.INGREDIENTS -> {
                OutlinedTextField(
                    value = state.ingredientSearchQuery,
                    onValueChange = { onEvent(AdminWorkbenchEvent.IngredientSearchChanged(it)) },
                    placeholder = { Text("过滤食材名称或分类...", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
                val filtered = if (state.ingredientSearchQuery.isBlank()) {
                    state.ingredients
                } else {
                    val q = state.ingredientSearchQuery.trim()
                    state.ingredients.filter {
                        it.name.contains(q, ignoreCase = true) || it.category.contains(q, ignoreCase = true)
                    }
                }
                if (state.isLoadingIngredients && state.ingredients.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = accentColor)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.id }) { ing ->
                            AdminIngredientRow(
                                ingredient = ing,
                                onEdit = { onEvent(AdminWorkbenchEvent.OpenEditIngredientDialog(ing)) },
                                onDelete = { onEvent(AdminWorkbenchEvent.DeleteIngredient(ing.id)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SensitiveWordRow(
    item: SensitiveWordItem,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.word, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${item.category} · ${item.createdAt}", fontSize = 11.sp, color = Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "删除敏感词", tint = Color(0xFFD32F2F))
            }
        }
    }
}

@Composable
private fun AdminIngredientRow(
    ingredient: Ingredient,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("#${ingredient.id} ${ingredient.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(ingredient.category.ifBlank { "未分类" }, fontSize = 11.sp, color = Color.Gray)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "编辑", tint = Color(0xFF4A148C))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "删除", tint = Color(0xFFD32F2F))
            }
        }
    }
}
