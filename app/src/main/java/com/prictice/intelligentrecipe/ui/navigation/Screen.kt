package com.prictice.intelligentrecipe.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String? = null, val icon: ImageVector? = null) {
    // 独立页面
    object Login : Screen("login")
    object Register : Screen("register")

    // 详情页 (带参数)
    object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }

    // 底部导航栏的四个主页面
    object Home : Screen("home", "首页", Icons.Default.Home)
    object Community : Screen("community", "社区", Icons.Default.People)
    object Pantry : Screen("pantry", "冰箱", Icons.Default.Kitchen)
    object Profile : Screen("profile", "我的", Icons.Default.Person)

    //社区广场
    object CreatePost : Screen("create_post")

    object Comments : Screen("comments/{postId}") {
        fun createRoute(postId: String) = "comments/$postId"
    }

    object PostDetail : Screen("post_detail/{postId}") {
        fun createRoute(postId: String) = "post_detail/$postId"
    }

    //冰箱子页面
    object AddIngredient : Screen("add_ingredient")
    object SmartMatch : Screen("smart_match")

    //个人中心子页面
    object EditProfile : Screen("edit_profile")        //编辑资料（昵称、头像、签名）
    object ChangePassword : Screen("change_password")  //修改密码
}

// 提取底部导航栏的列表，方便遍历
val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Community,
    Screen.Pantry,
    Screen.Profile
)