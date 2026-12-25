package com.prictice.intelligentrecipe.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prictice.intelligentrecipe.domain.model.AdminReportItem
import com.prictice.intelligentrecipe.domain.model.Ingredient

@Composable
internal fun HandleReportDialog(
    report: AdminReportItem,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (status: String, handleNote: String, removeTarget: Boolean) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    var selectedStatus by remember(report) { mutableStateOf("RESOLVED") }
    var handleNote by remember(report) { mutableStateOf(report.handleNote) }
    var removeTarget by remember(report) { mutableStateOf(false) }

    val cascadeDesc = when (report.targetType.uppercase()) {
        "POST" -> "自动删除该社区动态"
        "COMMENT" -> "自动删除该评论及其楼中楼回复"
        "RECIPE" -> "自动将该菜谱状态置为驳回下架"
        "USER" -> "自动封禁该用户并吊销全部令牌"
        else -> "自动联动处置目标内容"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("处理举报工单 #${report.id}", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "目标：${report.targetType} #${report.targetId} · 原因：${report.reason}",
                    fontSize = 13.sp,
                    color = Color(0xFF424242)
                )
                if (report.description.isNotBlank()) {
                    Text(
                        text = "补充说明：${report.description}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedStatus == "RESOLVED",
                        onClick = { selectedStatus = "RESOLVED" },
                        label = { Text("核实通过 (RESOLVED)", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFE8F5E9),
                            selectedLabelColor = Color(0xFF2E7D32)
                        )
                    )
                    FilterChip(
                        selected = selectedStatus == "REJECTED",
                        onClick = {
                            selectedStatus = "REJECTED"
                            removeTarget = false
                        },
                        label = { Text("驳回 (REJECTED)", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFEBEE),
                            selectedLabelColor = Color(0xFFD32F2F)
                        )
                    )
                }

                if (selectedStatus == "RESOLVED") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("联动处置目标", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(cascadeDesc, fontSize = 11.sp, color = Color(0xFFD32F2F))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = removeTarget, onCheckedChange = { removeTarget = it })
                    }
                }

                OutlinedTextField(
                    value = handleNote,
                    onValueChange = { if (it.length <= 255) handleNote = it },
                    label = { Text("处理备注（选填）") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSubmit(selectedStatus, handleNote, removeTarget) },
                enabled = !isSubmitting
            ) {
                Text(
                    text = if (isSubmitting) "提交中..." else "确认处理",
                    color = orangeColor,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = Color.Gray) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddSensitiveWordDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (word: String, category: String) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    var word by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("GENERAL") }
    val categories = listOf("GENERAL", "SPAM", "ABUSE", "ILLEGAL")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("新增敏感词", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = word,
                    onValueChange = { if (it.length <= 100) word = it },
                    label = { Text("敏感词内容（必填）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("分类", fontSize = 12.sp, color = Color.Gray)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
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
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(word, category) },
                enabled = word.isNotBlank() && !isSubmitting
            ) {
                Text("添加并热更新", color = orangeColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = Color.Gray) }
        }
    )
}

@Composable
internal fun AdminIngredientUpsertDialog(
    editing: Ingredient?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, imageUrl: String) -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var category by remember(editing) { mutableStateOf(editing?.category ?: "") }
    var imageUrl by remember(editing) { mutableStateOf(editing?.imageUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = if (editing == null) "新增食材字典条目" else "编辑食材 #${editing.id}",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 100) name = it },
                    label = { Text("食材名称（必填）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { if (it.length <= 50) category = it },
                    label = { Text("分类（如 蔬菜/肉蛋/调料）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { if (it.length <= 512) imageUrl = it },
                    label = { Text("图片 URL（选填，http/https）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, category, imageUrl) },
                enabled = name.isNotBlank() && !isSubmitting
            ) {
                Text(if (isSubmitting) "保存中..." else "保存", color = orangeColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = Color.Gray) }
        }
    )
}
