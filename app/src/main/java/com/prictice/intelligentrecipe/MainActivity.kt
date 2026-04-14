package com.prictice.intelligentrecipe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prictice.intelligentrecipe.ui.navigation.AppNavigation
import com.prictice.intelligentrecipe.ui.theme.IntelligentRecipeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntelligentRecipeTheme {
                AppNavigation()
            }
        }
    }
}