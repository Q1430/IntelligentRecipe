package com.prictice.intelligentrecipe

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.prictice.intelligentrecipe.data.remote.dto.RegisterRequest
import com.prictice.intelligentrecipe.domain.use_case.GetMyPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.LoginUseCase
import com.prictice.intelligentrecipe.domain.use_case.RegisterUseCase
import com.prictice.intelligentrecipe.ui.theme.IntelligentRecipeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var getRecipesUseCase: GetRecipesUseCase
    @Inject
    lateinit var loginUseCase: LoginUseCase
    @Inject
    lateinit var registerUseCase: RegisterUseCase
    @Inject
    lateinit var getMyPantryUseCase: GetMyPantryUseCase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        lifecycleScope.launch {
//            Log.d("连接测试","开始请求后端数据")
//
//            getRecipesUseCase(page = 2,size = 10).collect(){result ->
//                result.onSuccess { recipes ->
//                    Log.d("连接测试","请求成功，共获取到${recipes.size}条")
//                    recipes.forEach{ recipe ->
//                        Log.d("连接测试","name: ${recipe.title}," +
//                                "difficulty: ${recipe.difficulty}," +
//                                "description: ${recipe.description}")
//                    }
//                }.onFailure { e ->
//                    Log.e("连接测试","请求失败：${e.message}",e)
//                }
//            }
//        }
//        lifecycleScope.launch {
//            Log.d("登录", "开始处理登录请求")
//            try {
//                val result = loginUseCase("baobaobao", "baobaobao")
//
//                Log.d("登录", "UseCase 执行完成，准备处理 Result") // 新增：验证是否执行到这
//
//                result.onSuccess { loginData ->
//                    Log.d("登录成功", "状态：成功，返回数据：$loginData")
//                }.onFailure { e ->
//                    Log.e("登录失败", "状态：失败，错误原因：${e.message}", e)
//                }
//            } catch (e: Exception) { // 捕获 UseCase 执行时的所有异常
//                Log.e("登录全局异常", "UseCase 执行抛异常：${e.message}", e)
//            }
//        }
//        lifecycleScope.launch {
//            Log.d("注册", "开始处理注册请求")
//            try {
//                val result = registerUseCase("qqqqqqqq", "qqqqqqqq","qq@qq.com")
//
//                Log.d("注册", "UseCase 执行完成，准备处理 Result") // 新增：验证是否执行到这
//
//                result.onSuccess { loginData ->
//                    Log.d("注册成功", "状态：成功，返回数据：$loginData")
//                }.onFailure { e ->
//                    Log.e("注册失败", "状态：失败，错误原因：${e.message}", e)
//                }
//            } catch (e: Exception) { // 捕获 UseCase 执行时的所有异常
//                Log.e("注册全局异常", "UseCase 执行抛异常：${e.message}", e)
//            }
//        }
//     临时测试协程
    lifecycleScope.launch {
        Log.d("PantryTest", "1. 尝试执行登录获取 Token...")
        val loginResult = loginUseCase("baobaobao", "baobaobao")
//        Log.d("PantryTest", "1. 登陆成功 Token...")

        if (loginResult.isSuccess) {
            Log.d("PantryTest", "✅ 登录成功！Token 已保存。开始拉取冰箱数据...")

            // 登录成功后，立即去拉取冰箱列表
            getMyPantryUseCase().collect { pantryResult ->
                pantryResult.onSuccess { items ->
                    Log.d("PantryTest", "🎉 冰箱拉取成功！共 ${items.size} 种食材。")
                    items.forEach { item ->
                        Log.d("PantryTest", "👉 食材: ${item.name}, 分类: ${item.category}, 数量: ${item.quantity}, 过期日: ${item.expireDate}")
                    }
                }.onFailure { e ->
                    Log.e("PantryTest", "❌ 冰箱拉取失败: ${e.message}", e)
                }
            }
        } else {
            Log.e("PantryTest", "❌ 登录失败，请检查账号密码或后端报错")
        }
    }

        enableEdgeToEdge()
        setContent {
            IntelligentRecipeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    IntelligentRecipeTheme {
        Greeting("Android")
    }
}