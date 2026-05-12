package com.prictice.intelligentrecipe.ui.profile.edit

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/**
 * 编辑资料页面
 *
 * 布局自上而下：
 *  1. TopAppBar：返回 + 标题 + 保存按钮
 *  2. 头像区：圆形头像 + 右下相机角标，点击调起系统图片选择器
 *  3. 表单区：昵称、个性签名（多行）
 *  4. 错误提示区
 *
 * 提交成功后通过 LaunchedEffect 监听 isSuccess，弹 Toast 并回退上一页。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    state: EditProfileState,
    onEvent: (EditProfileEvent) -> Unit,
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val orangeColor = Color(0xFFF28E2B)
    val context = LocalContext.current

    //系统图片选择器（一次只选一张作为头像）
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onEvent(EditProfileEvent.AvatarSelected(uri))
        }
    }

    //保存成功 -> 弹 Toast + 回退上一页
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, "资料已更新", Toast.LENGTH_SHORT).show()
            onSaveSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("编辑资料", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
                    //保存按钮：提交中显示 loading；空闲时显示文字"保存"
                    TextButton(
                        onClick = { onEvent(EditProfileEvent.Submit) },
                        enabled = !state.isLoading
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                color = orangeColor,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("保存", color = orangeColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // === 1. 头像区 ===
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clickable {
                        //调起系统相册（仅图片）
                        avatarPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                //优先展示用户刚选的本地图，否则展示后端返回的旧头像
                val avatarModel: Any? = state.localAvatarUri ?: state.avatarUrl.takeIf { it.isNotBlank() }
                AsyncImage(
                    model = avatarModel,
                    contentDescription = "头像",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEEEEE))
                )
                //右下相机角标，提示用户可以点击换头像
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(orangeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "更换头像",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = "点击头像更换",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // === 2. 昵称输入 ===
            FormField(label = "昵称") {
                OutlinedTextField(
                    value = state.nickname,
                    onValueChange = { onEvent(EditProfileEvent.NicknameChanged(it)) },
                    placeholder = { Text("请输入昵称", color = Color.Gray, fontSize = 14.sp) },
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

            Spacer(modifier = Modifier.height(20.dp))

            // === 3. 个性签名输入（多行） ===
            FormField(label = "个性签名") {
                OutlinedTextField(
                    value = state.bio,
                    onValueChange = { onEvent(EditProfileEvent.BioChanged(it)) },
                    placeholder = { Text("写点什么介绍一下自己吧～", color = Color.Gray, fontSize = 14.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = orangeColor,
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        cursorColor = orangeColor
                    )
                )
                //字数提示，限制在 60 字内（仅 UI 提示，不强制截断）
                Text(
                    text = "${state.bio.length} / 60",
                    fontSize = 12.sp,
                    color = if (state.bio.length > 60) Color.Red else Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }

            // === 4. 错误提示 ===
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
        }
    }
}

/**
 * 表单字段统一外观：标签 + 内容
 */
@Composable
private fun FormField(label: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color(0xFF666666),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        content()
    }
}