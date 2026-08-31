package com.prictice.intelligentrecipe.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.window.Popup
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.prictice.intelligentrecipe.ui.detail.RecipeDetailScreen
import com.prictice.intelligentrecipe.ui.detail.RecipeDetailViewModel
import com.prictice.intelligentrecipe.ui.home.HomeScreen
import com.prictice.intelligentrecipe.ui.home.HomeViewModel
import com.prictice.intelligentrecipe.ui.post.CommunityScreen
import com.prictice.intelligentrecipe.ui.post.CommunityViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prictice.intelligentrecipe.ui.auth.LoginScreen
import com.prictice.intelligentrecipe.ui.auth.LoginViewModel
import com.prictice.intelligentrecipe.ui.auth.RegisterScreen
import com.prictice.intelligentrecipe.ui.auth.RegisterViewModel
import com.prictice.intelligentrecipe.ui.pantry.PantryScreen
import com.prictice.intelligentrecipe.ui.pantry.PantryViewModel
import com.prictice.intelligentrecipe.ui.pantry.add.AddIngredientScreen
import com.prictice.intelligentrecipe.ui.pantry.add.AddIngredientViewModel
import com.prictice.intelligentrecipe.ui.pantry.smart.SmartMatchScreen
import com.prictice.intelligentrecipe.ui.pantry.smart.SmartMatchViewModel
import com.prictice.intelligentrecipe.ui.post.comment.CommentScreen
import com.prictice.intelligentrecipe.ui.post.comment.CommentViewModel
import com.prictice.intelligentrecipe.ui.post.createpost.CreatePostScreen
import com.prictice.intelligentrecipe.ui.post.createpost.CreatePostViewModel
import com.prictice.intelligentrecipe.ui.post.postdetail.PostDetailScreen
import com.prictice.intelligentrecipe.ui.post.postdetail.PostDetailViewModel
import com.prictice.intelligentrecipe.ui.profile.ProfileScreen
import com.prictice.intelligentrecipe.ui.profile.ProfileViewModel
import com.prictice.intelligentrecipe.ui.profile.edit.EditProfileScreen
import com.prictice.intelligentrecipe.ui.profile.edit.EditProfileViewModel
import com.prictice.intelligentrecipe.ui.profile.password.ChangePasswordScreen
import com.prictice.intelligentrecipe.ui.profile.password.ChangePasswordViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // 监听当前的路由状态
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 判断是否需要显示底部导航栏 (只有在四大主页才显示)
    val showBottomBar = bottomNavScreens.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = Color(0xFFF28E2B) // 你的主题橙色
                ) {
                    bottomNavScreens.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title!!) },
                            selected = isSelected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFFF28E2B),
                                selectedTextColor = Color(0xFFF28E2B),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFFFFF3E0) // 选中时的胶囊背景色
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    // 弹出到导航图的起始目标，避免回退栈无限增长
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    // 避免点击同一个 Tab 多次时创建多个实例
                                    launchSingleTop = true
                                    // 恢复之前的状态
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // 核心路由图
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route, // App 启动先进入登录页
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. 登录页
            composable(Screen.Login.route) {
                val viewModel: LoginViewModel = hiltViewModel()
                LoginScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            // 1.1 注册页
            composable(Screen.Register.route) {
                val viewModel: RegisterViewModel = hiltViewModel()
                RegisterScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // 2. 首页 (发现)
            composable(Screen.Home.route) {
                val viewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    }
                )
            }

            // 3. 菜谱详情页 (接收 recipeId 参数)
            composable(
                route = Screen.RecipeDetail.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) {
                val viewModel: RecipeDetailViewModel = hiltViewModel()
                RecipeDetailScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() } // 返回上一页
                )
            }

            // 4. 社区广场
            composable(Screen.Community.route) {
                val viewModel: CommunityViewModel = hiltViewModel()
                CommunityScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onNavigateToCreatePost = { navController.navigate(Screen.CreatePost.route) },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId))
                    }
                )
            }
            // 发帖页
            composable(Screen.CreatePost.route) {
                val viewModel: CreatePostViewModel = hiltViewModel()
                CreatePostScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onPostSuccess = {
                        navController.navigate(Screen.Community.route) {
                            popUpTo(Screen.CreatePost.route) { inclusive = true }
                        }
                    }
                )
            }
            // 评论页（保留独立路由，供其他入口使用）
            composable(
                route = Screen.Comments.route,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) {
                val viewModel: CommentViewModel = hiltViewModel()
                CommentScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }
            // 帖子详情页
            composable(
                route = Screen.PostDetail.route,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) {
                val viewModel: PostDetailViewModel = hiltViewModel()
                PostDetailScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    }
                )
            }
            // 5. 冰箱
            composable(Screen.Pantry.route) {
                val viewModel: PantryViewModel = hiltViewModel()
                //从添加食材页返回时，重新拉取冰箱列表
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }
                PantryScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToSmartMatch = { navController.navigate(Screen.SmartMatch.route) },
                    onNavigateToAddIngredient = { navController.navigate(Screen.AddIngredient.route) }
                )
            }

            // 5.1 添加食材
            composable(Screen.AddIngredient.route) {
                val viewModel: AddIngredientViewModel = hiltViewModel()
                AddIngredientScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onAddSuccess = {
                        //提交成功后回到冰箱页，PantryViewModel 在 onResume/重组时会重新订阅
                        navController.popBackStack()
                    }
                )
            }

            // 5.2 智能匹配
            composable(Screen.SmartMatch.route) {
                val viewModel: SmartMatchViewModel = hiltViewModel()
                SmartMatchScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    }
                )
            }

            // 6. 个人中心
            composable(Screen.Profile.route) {
                val viewModel: ProfileViewModel = hiltViewModel()
                //从编辑资料/修改密码页返回时，自动重新拉取资料 + 当前 Tab 内容
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.onEvent(com.prictice.intelligentrecipe.ui.profile.ProfileEvent.RefreshProfile)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }
                ProfileScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onEditClick = { navController.navigate(Screen.EditProfile.route) },
                    onChangePasswordClick = { navController.navigate(Screen.ChangePassword.route) },
                    onLoggedOut = {
                        //登出后清空回退栈，回到登录页，按返回键无法回到主流程
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId))
                    }
                )
            }

            // 6.1 编辑资料
            composable(Screen.EditProfile.route) {
                val viewModel: EditProfileViewModel = hiltViewModel()
                EditProfileScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onSaveSuccess = {
                        //保存成功 -> 直接回退；个人中心页 onResume 时会重新拉资料
                        navController.popBackStack()
                    }
                )
            }

            // 6.2 修改密码
            composable(Screen.ChangePassword.route) {
                val viewModel: ChangePasswordViewModel = hiltViewModel()
                ChangePasswordScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onChangeSuccess = { navController.popBackStack() }
                )
            }
        }
    }
}