package com.prictice.intelligentrecipe.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    state: LoginState,
    onEvent: (LoginEvent) -> Unit,
    onNavigateToHome:() -> Unit,
    onNavigateToRegister:() ->Unit
) {
    //监听登录成功状态，成功则跳转
    LaunchedEffect(state.isLoginSuccessful) {
        if(state.isLoginSuccessful){
            onNavigateToHome()
        }
    }
    //页面主容器
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 1. Logo 这里暂用一个色块/Icon替代
            Surface(
                modifier = Modifier.size(64.dp),
                color = Color(0xFF4CAF50), // 设计图上的主色调绿色
                shape = MaterialTheme.shapes.medium
            ){
                // 如果有本地 logo 图片，可以用 Image() 替换这里
            }

            Spacer(modifier = Modifier.height(24.dp))

            //标题
            Text(
                text = "欢迎使用智能食谱",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(48.dp))

//            OutlinedTextField(
//                value = text,
//                onValueChange = { text = it },
//                label = { Text("邮箱") }, // 悬浮提示文字
//                placeholder = { Text("例如：123@qq.com") }, // 未输入时的灰色提示
//                leadingIcon = { Icon(Icons.Default.Email, null) }, // 左侧图标
//                trailingIcon = { Icon(Icons.Default.Clear, null) }, // 右侧图标
//                singleLine = true, // 单行输入（回车不换行）
//                maxLines = 1,
//                isError = false, // 是否显示错误样式
//                enabled = true, // 是否可输入
//                readOnly = false, // 只读不可编辑
//                keyboardOptions = KeyboardOptions(
//                    keyboardType = KeyboardType.Email // 键盘类型：数字、密码、邮箱等
//                ),
//                visualTransformation = VisualTransformation.None // 密码隐藏：PasswordVisualTransformation()
//            )

            //账号输入框
            OutlinedTextField(
                value = state.username,
                onValueChange = {onEvent(LoginEvent.UsernameChanged(it))},
                label = { Text("请输入用户名")},
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = state.error != null
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = {onEvent(LoginEvent.PasswordChanged(it))},
                label = { Text("请输入密码")},
                leadingIcon = {Icon(Icons.Default.Lock,contentDescription = null)},
                trailingIcon = {
                    val icon = if (state.isPasswordVisible) {
                        Icons.Filled.Visibility // 睁眼
                    } else {
                        Icons.Filled.VisibilityOff // 闭眼
                    }
                    IconButton(onClick = { onEvent(LoginEvent.TogglePasswordVisibility) }) {
                        Icon(icon,contentDescription = "切换密码可见性")
                    }
                },
                visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = state.error != null
            )
            //显示错误信息
            if(state.error != null){
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 5. 登录按钮
            Button(
                onClick = { onEvent(LoginEvent.LoginClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text("登录", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. 注册跳转按钮
            TextButton(onClick = onNavigateToRegister) {
                Text("没有账号？点击注册", color = Color(0xFF4CAF50))
            }

            // 7. 游客模式入口（后端已开放菜谱与社区公开接口）
            TextButton(onClick = onNavigateToHome) {
                Text("暂不登录，先逛逛", color = Color.Gray, fontSize = 13.sp)
            }

        }
    }
}
@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        state = LoginState(),
        onEvent = {},
        onNavigateToHome = {},
        onNavigateToRegister = {}
    )
}