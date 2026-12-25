package com.prictice.intelligentrecipe.ui.navigation

import android.net.Uri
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

    // 菜谱详情与 UGC 创作/编辑
    object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }

    object RecipeEditor : Screen("recipe_editor?recipeId={recipeId}") {
        fun createRoute(recipeId: Long? = null): String {
            return if (recipeId != null) "recipe_editor?recipeId=$recipeId" else "recipe_editor"
        }
    }

    // 底部导航栏的四个主页面
    object Home : Screen("home", "首页", Icons.Default.Home)
    object Community : Screen("community", "社区", Icons.Default.People)
    object Pantry : Screen("pantry", "厨房", Icons.Default.Kitchen)
    object Profile : Screen("profile", "我的", Icons.Default.Person)

    // 社区广场
    object CreatePost : Screen("create_post?recipeId={recipeId}&recipeTitle={recipeTitle}&editPostId={editPostId}") {
        fun createRoute(recipeId: Long? = null, recipeTitle: String? = null): String {
            return if (recipeId != null) {
                val encodedTitle = Uri.encode(recipeTitle ?: "")
                "create_post?recipeId=$recipeId&recipeTitle=$encodedTitle"
            } else {
                "create_post"
            }
        }

        fun createEditRoute(postId: Long): String = "create_post?editPostId=$postId"
    }

    object Comments : Screen("comments/{postId}") {
        fun createRoute(postId: String) = "comments/$postId"
    }

    object PostDetail : Screen("post_detail/{postId}") {
        fun createRoute(postId: String) = "post_detail/$postId"
    }

    // 社交与站内通知
    object UserSpace : Screen("user_space/{userId}") {
        fun createRoute(userId: Long) = "user_space/$userId"
    }

    object FollowList : Screen("follow_list/{userId}?tab={tab}") {
        fun createRoute(userId: Long, tab: String = "followers") = "follow_list/$userId?tab=$tab"
    }

    object Notifications : Screen("notifications")

    // 厨房/冰箱子页面
    object AddIngredient : Screen("add_ingredient")
    object SmartMatch : Screen("smart_match")
    object ShoppingList : Screen("shopping_list")
    object AiKitchen : Screen("ai_kitchen")
    object MealPlan : Screen("meal_plan")

    // 个人中心子页面
    object EditProfile : Screen("edit_profile")
    object ChangePassword : Screen("change_password")
    object HealthProfile : Screen("health_profile")

    // 仅管理员可访问的后台工作台
    object AdminWorkbench : Screen("admin_workbench")
}

val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Community,
    Screen.Pantry,
    Screen.Profile
)
