package com.prictice.intelligentrecipe.ui.profile.password

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 修改密码页面
 *
 * 三段式结构：旧密码 / 新密码 / 确认新密码
 * 每个输入框右侧都有一个"睁眼/闭眼"图标用于切换明文密文。
 * 提交按钮放在 TopAppBar 右上角，与"编辑资料"页保持一致的视觉位置。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(
    state: ChangePasswordState,
    onEvent: (ChangePasswordEvent) -> Unit,
    onBackClick: () -> Unit,
    onChangeSuccess: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    //提交成功 -> 弹 Toast + 回退上一页（Token 不变，无需重登）
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, "密码修改成功", Toast.LENGTH_SHORT).show()
            onChangeSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("修改密码", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = Color.Black
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onEvent(ChangePasswordEvent.Submit) },
                        enabled = !state.isLoading
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                color = orangeColor,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("提交", color = orangeColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {

            //旧密码
            PasswordField(
                label = "旧密码",
                value = state.oldPassword,
                onValueChange = { onEvent(ChangePasswordEvent.OldPasswordChanged(it)) },
                isVisible = state.isOldVisible,
                onToggleVisible = { onEvent(ChangePasswordEvent.ToggleOldVisible) },
                placeholder = "请输入当前登录密码",
                orangeColor = orangeColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            //新密码
            PasswordField(
                label = "新密码",
                value = state.newPassword,
                onValueChange = { onEvent(ChangePasswordEvent.NewPasswordChanged(it)) },
                isVisible = state.isNewVisible,
                onToggleVisible = { onEvent(ChangePasswordEvent.ToggleNewVisible) },
                placeholder = "请输入新密码（至少 6 位）",
                orangeColor = orangeColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            //确认新密码
            PasswordField(
                label = "确认新密码",
                value = state.confirmPassword,
                onValueChange = { onEvent(ChangePasswordEvent.ConfirmPasswordChanged(it)) },
                isVisible = state.isConfirmVisible,
                onToggleVisible = { onEvent(ChangePasswordEvent.ToggleConfirmVisible) },
                placeholder = "请再次输入新密码",
                orangeColor = orangeColor
            )

            //错误提示
            if (state.error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(text = state.error, color = Color(0xFFD32F2F), fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            //安全小贴士
            Text(
                text = "为了你的账号安全，建议密码包含字母与数字，并定期更换。",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

/**
 * 密码字段统一组件：标签 + 带"睁眼/闭眼"图标的输入框
 */
@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isVisible: Boolean,
    onToggleVisible: () -> Unit,
    placeholder: String,
    orangeColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color(0xFF666666),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
            trailingIcon = {
                IconButton(onClick = onToggleVisible) {
                    Icon(
                        imageVector = if (isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (isVisible) "隐藏密码" else "显示密码",
                        tint = Color.Gray
                    )
                }
            },
            visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = orangeColor,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                cursorColor = orangeColor
            )
        )
    }
}