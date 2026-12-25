package com.prictice.intelligentrecipe.ui.health

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HealthProfileScreen(
    state: HealthProfileState,
    onEvent: (HealthProfileEvent) -> Unit,
    onBackClick: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    LaunchedEffect(state.message, state.error) {
        val tip = state.message ?: state.error
        if (tip != null) {
            Toast.makeText(context, tip, Toast.LENGTH_SHORT).show()
            onEvent(HealthProfileEvent.DismissMessage)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个人健康档案", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
                // BMI 与每日目标概览卡片
                state.savedProfile?.let { profile ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("身体质量指数 (BMI)", fontSize = 12.sp, color = Color(0xFF8D6E63))
                                    Text(
                                        text = profile.bmi?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: "未计算",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = orangeColor
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = profile.bmiCategory ?: "完善身高体重后自动计算",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = orangeColor
                                    )
                                }
                            }
                            if (profile.dailyCalorieTarget != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TargetBadge("热量目标", "${profile.dailyCalorieTarget} kcal")
                                    TargetBadge("蛋白", "${profile.dailyProteinTarget ?: "-"}g")
                                    TargetBadge("脂肪", "${profile.dailyFatTarget ?: "-"}g")
                                    TargetBadge("碳水", "${profile.dailyCarbsTarget ?: "-"}g")
                                }
                            }
                        }
                    }
                }

                // 基础体征卡片
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("基础体征", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("MALE" to "男", "FEMALE" to "女", "OTHER" to "其他").forEach { (code, label) ->
                                FilterChip(
                                    selected = state.gender == code,
                                    onClick = { onEvent(HealthProfileEvent.GenderChanged(code)) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFFFF3E0),
                                        selectedLabelColor = orangeColor
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.age,
                                onValueChange = { onEvent(HealthProfileEvent.AgeChanged(it)) },
                                label = { Text("年龄") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state.heightCm,
                                onValueChange = { onEvent(HealthProfileEvent.HeightChanged(it)) },
                                label = { Text("身高(cm)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state.weightKg,
                                onValueChange = { onEvent(HealthProfileEvent.WeightChanged(it)) },
                                label = { Text("体重(kg)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 健康目标与过敏原卡片
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("健康目标与饮食忌口", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "LOSE_FAT" to "减脂",
                                "GAIN_MUSCLE" to "增肌",
                                "MAINTAIN" to "维持",
                                "LOW_SUGAR" to "控糖"
                            ).forEach { (code, label) ->
                                FilterChip(
                                    selected = state.goal == code,
                                    onClick = { onEvent(HealthProfileEvent.GoalChanged(code)) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFFFF3E0),
                                        selectedLabelColor = orangeColor
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = state.dietPreference,
                            onValueChange = { onEvent(HealthProfileEvent.DietPreferenceChanged(it)) },
                            label = { Text("饮食偏好（如 高蛋白少油、素食、清淡）") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = state.allergies,
                            onValueChange = { onEvent(HealthProfileEvent.AllergiesChanged(it)) },
                            label = { Text("过敏原/忌口（逗号分隔，如 花生,海鲜）") },
                            supportingText = { Text("智能厨房 2.0 与 AI 创意菜谱将自动为您规避上述过敏原") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 每日营养目标卡片
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("每日营养目标（选填）", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            TextButton(onClick = { onEvent(HealthProfileEvent.ClearManualTargetsForAutoCalc) }) {
                                Text("自动估算", color = orangeColor, fontSize = 12.sp)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.dailyCalorieTarget,
                                onValueChange = { onEvent(HealthProfileEvent.CalorieTargetChanged(it)) },
                                label = { Text("热量(kcal)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state.dailyProteinTarget,
                                onValueChange = { onEvent(HealthProfileEvent.ProteinTargetChanged(it)) },
                                label = { Text("蛋白(g)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.dailyFatTarget,
                                onValueChange = { onEvent(HealthProfileEvent.FatTargetChanged(it)) },
                                label = { Text("脂肪(g)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state.dailyCarbsTarget,
                                onValueChange = { onEvent(HealthProfileEvent.CarbsTargetChanged(it)) },
                                label = { Text("碳水(g)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Button(
                    onClick = { onEvent(HealthProfileEvent.Save) },
                    enabled = !state.isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("保存健康档案", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TargetBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF4E342E))
        Text(label, fontSize = 11.sp, color = Color(0xFF8D6E63))
    }
}
