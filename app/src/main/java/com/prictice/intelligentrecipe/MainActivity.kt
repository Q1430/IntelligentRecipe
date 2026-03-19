package com.prictice.intelligentrecipe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prictice.intelligentrecipe.ui.navigation.AppNavigation
import com.prictice.intelligentrecipe.ui.theme.IntelligentRecipeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint // ⭐️ 这一行极其重要！告诉 Hilt 这里是依赖注入的起点，否则 hiltViewModel() 会崩溃
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigation()
        }
    }
}