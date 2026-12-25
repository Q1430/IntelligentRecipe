package com.prictice.intelligentrecipe.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.prictice.intelligentrecipe.data.local.SessionEvent
import com.prictice.intelligentrecipe.ui.auth.LoginScreen
import com.prictice.intelligentrecipe.ui.auth.LoginViewModel
import com.prictice.intelligentrecipe.ui.auth.RegisterScreen
import com.prictice.intelligentrecipe.ui.auth.RegisterViewModel
import com.prictice.intelligentrecipe.ui.detail.RecipeDetailScreen
import com.prictice.intelligentrecipe.ui.detail.RecipeDetailViewModel
import com.prictice.intelligentrecipe.ui.home.HomeScreen
import com.prictice.intelligentrecipe.ui.home.HomeViewModel
import com.prictice.intelligentrecipe.ui.pantry.PantryScreen
import com.prictice.intelligentrecipe.ui.pantry.PantryViewModel
import com.prictice.intelligentrecipe.ui.pantry.add.AddIngredientScreen
import com.prictice.intelligentrecipe.ui.pantry.add.AddIngredientViewModel
import com.prictice.intelligentrecipe.ui.pantry.smart.SmartMatchScreen
import com.prictice.intelligentrecipe.ui.pantry.smart.SmartMatchViewModel
import com.prictice.intelligentrecipe.ui.post.CommunityScreen
import com.prictice.intelligentrecipe.ui.post.CommunityViewModel
import com.prictice.intelligentrecipe.ui.post.comment.CommentScreen
import com.prictice.intelligentrecipe.ui.post.comment.CommentViewModel
import com.prictice.intelligentrecipe.ui.post.createpost.CreatePostScreen
import com.prictice.intelligentrecipe.ui.post.createpost.CreatePostViewModel
import com.prictice.intelligentrecipe.ui.post.postdetail.PostDetailScreen
import com.prictice.intelligentrecipe.ui.post.postdetail.PostDetailViewModel
import com.prictice.intelligentrecipe.ui.profile.ProfileEvent
import com.prictice.intelligentrecipe.ui.profile.ProfileScreen
import com.prictice.intelligentrecipe.ui.profile.ProfileViewModel
import com.prictice.intelligentrecipe.ui.profile.edit.EditProfileScreen
import com.prictice.intelligentrecipe.ui.profile.edit.EditProfileViewModel
import com.prictice.intelligentrecipe.ui.profile.password.ChangePasswordScreen
import com.prictice.intelligentrecipe.ui.profile.password.ChangePasswordViewModel
import com.prictice.intelligentrecipe.ui.ai.AiKitchenScreen
import com.prictice.intelligentrecipe.ui.ai.AiKitchenViewModel
import com.prictice.intelligentrecipe.ui.health.HealthProfileScreen
import com.prictice.intelligentrecipe.ui.health.HealthProfileViewModel
import com.prictice.intelligentrecipe.ui.mealplan.MealPlanScreen
import com.prictice.intelligentrecipe.ui.mealplan.MealPlanViewModel
import com.prictice.intelligentrecipe.ui.recipe.editor.RecipeEditorScreen
import com.prictice.intelligentrecipe.ui.recipe.editor.RecipeEditorViewModel
import com.prictice.intelligentrecipe.ui.shopping.ShoppingListScreen
import com.prictice.intelligentrecipe.ui.shopping.ShoppingListViewModel
import com.prictice.intelligentrecipe.ui.admin.AdminWorkbenchScreen
import com.prictice.intelligentrecipe.ui.admin.AdminWorkbenchViewModel
import com.prictice.intelligentrecipe.ui.social.follow.FollowListScreen
import com.prictice.intelligentrecipe.ui.social.follow.FollowListViewModel
import com.prictice.intelligentrecipe.ui.social.notification.NotificationScreen
import com.prictice.intelligentrecipe.ui.social.notification.NotificationViewModel
import com.prictice.intelligentrecipe.ui.social.userspace.UserSpaceScreen
import com.prictice.intelligentrecipe.ui.social.userspace.UserSpaceViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val sessionViewModel: AppSessionViewModel = hiltViewModel()
    val context = LocalContext.current

    val startDestination = remember {
        if (sessionViewModel.hasSavedSession()) Screen.Home.route else Screen.Login.route
    }

    LaunchedEffect(Unit) {
        sessionViewModel.sessionEvents.collect { event ->
            if (event is SessionEvent.SessionExpired) {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = bottomNavScreens.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = Color(0xFFF28E2B)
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
                                indicatorColor = Color(0xFFFFF3E0)
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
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
                    onNavigateToLogin = { navController.popBackStack() }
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
                    },
                    onNavigateToCreateRecipe = {
                        navController.navigate(Screen.RecipeEditor.createRoute())
                    }
                )
            }

            // 3. 菜谱详情页
            composable(
                route = Screen.RecipeDetail.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) {
                val viewModel: RecipeDetailViewModel = hiltViewModel()
                RecipeDetailScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId.toString()))
                    },
                    onNavigateToCreateHomeworkPost = { recipeId, recipeTitle ->
                        navController.navigate(Screen.CreatePost.createRoute(recipeId, recipeTitle))
                    },
                    onNavigateToUserSpace = { userId ->
                        navController.navigate(Screen.UserSpace.createRoute(userId))
                    }
                )
            }

            // 3.1 原创 UGC 菜谱创作/编辑页
            composable(
                route = Screen.RecipeEditor.route,
                arguments = listOf(
                    navArgument("recipeId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                val viewModel: RecipeEditorViewModel = hiltViewModel()
                RecipeEditorScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onSaveSuccess = { navController.popBackStack() }
                )
            }

            // 4. 社区广场（广场/关注双 Tab + 通知入口）
            composable(Screen.Community.route) {
                val viewModel: CommunityViewModel = hiltViewModel()
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refreshUnreadCount()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }
                CommunityScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onNavigateToCreatePost = {
                        navController.navigate(Screen.CreatePost.createRoute())
                    },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId))
                    },
                    onNavigateToUserSpace = { userId ->
                        navController.navigate(Screen.UserSpace.createRoute(userId))
                    },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    }
                )
            }

            // 4.1 发帖 / 编辑动态页（支持关联菜谱交作业 + 编辑已有动态）
            composable(
                route = Screen.CreatePost.route,
                arguments = listOf(
                    navArgument("recipeId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("recipeTitle") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("editPostId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                val viewModel: CreatePostViewModel = hiltViewModel()
                CreatePostScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onPostSuccess = {
                        navController.popBackStack()
                    }
                )
            }

            // 4.2 评论页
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

            // 4.3 帖子详情页（支持关注作者、编辑/删除动态、二级楼中楼评论、举报）
            composable(
                route = Screen.PostDetail.route,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) {
                val viewModel: PostDetailViewModel = hiltViewModel()
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refresh()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }
                PostDetailScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    },
                    onNavigateToUserSpace = { userId ->
                        navController.navigate(Screen.UserSpace.createRoute(userId))
                    },
                    onNavigateToEditPost = { postId ->
                        navController.navigate(Screen.CreatePost.createEditRoute(postId))
                    }
                )
            }

            // 4.4 他人公开主页
            composable(
                route = Screen.UserSpace.route,
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) {
                val viewModel: UserSpaceViewModel = hiltViewModel()
                UserSpaceScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId.toString()))
                    },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    },
                    onNavigateToFollowList = { userId, tab ->
                        navController.navigate(Screen.FollowList.createRoute(userId, tab))
                    }
                )
            }

            // 4.5 关注/粉丝列表页
            composable(
                route = Screen.FollowList.route,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("tab") {
                        type = NavType.StringType
                        defaultValue = "followers"
                    }
                )
            ) {
                val viewModel: FollowListViewModel = hiltViewModel()
                FollowListScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToUserSpace = { userId ->
                        navController.navigate(Screen.UserSpace.createRoute(userId))
                    }
                )
            }

            // 4.6 站内通知中心
            composable(Screen.Notifications.route) {
                val viewModel: NotificationViewModel = hiltViewModel()
                NotificationScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId.toString()))
                    },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    },
                    onNavigateToUserSpace = { userId ->
                        navController.navigate(Screen.UserSpace.createRoute(userId))
                    },
                    onNavigateToPantry = {
                        navController.navigate(Screen.Pantry.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            // 5. 虚拟冰箱 2.0
            composable(Screen.Pantry.route) {
                val viewModel: PantryViewModel = hiltViewModel()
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
                    onNavigateToAddIngredient = { navController.navigate(Screen.AddIngredient.route) },
                    onNavigateToShoppingList = { navController.navigate(Screen.ShoppingList.route) },
                    onNavigateToAiKitchen = { navController.navigate(Screen.AiKitchen.route) },
                    onNavigateToMealPlan = { navController.navigate(Screen.MealPlan.route) }
                )
            }

            // 5.1 添加食材
            composable(Screen.AddIngredient.route) {
                val viewModel: AddIngredientViewModel = hiltViewModel()
                AddIngredientScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onAddSuccess = { navController.popBackStack() }
                )
            }

            // 5.2 智能厨房 2.0 推荐
            composable(Screen.SmartMatch.route) {
                val viewModel: SmartMatchViewModel = hiltViewModel()
                SmartMatchScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    },
                    onNavigateToShoppingList = {
                        navController.navigate(Screen.ShoppingList.route)
                    }
                )
            }

            // 5.3 智能购物清单
            composable(Screen.ShoppingList.route) {
                val viewModel: ShoppingListViewModel = hiltViewModel()
                ShoppingListScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // 5.4 AI 智能厨房中心
            composable(Screen.AiKitchen.route) {
                val viewModel: AiKitchenViewModel = hiltViewModel()
                AiKitchenScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    }
                )
            }

            // 5.5 周膳食计划与营养报表
            composable(Screen.MealPlan.route) {
                val viewModel: MealPlanViewModel = hiltViewModel()
                MealPlanScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    },
                    onNavigateToHealthProfile = {
                        navController.navigate(Screen.HealthProfile.route)
                    }
                )
            }

            // 6. 个人中心
            composable(Screen.Profile.route) {
                val viewModel: ProfileViewModel = hiltViewModel()
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.onEvent(ProfileEvent.RefreshProfile)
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
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId))
                    },
                    onNavigateToCreateRecipe = {
                        navController.navigate(Screen.RecipeEditor.createRoute())
                    },
                    onNavigateToEditRecipe = { recipeId ->
                        navController.navigate(Screen.RecipeEditor.createRoute(recipeId))
                    },
                    onNavigateToHealthProfile = {
                        navController.navigate(Screen.HealthProfile.route)
                    },
                    onNavigateToAiKitchen = {
                        navController.navigate(Screen.AiKitchen.route)
                    },
                    onNavigateToMealPlan = {
                        navController.navigate(Screen.MealPlan.route)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    onNavigateToFollowList = { userId, tab ->
                        navController.navigate(Screen.FollowList.createRoute(userId, tab))
                    },
                    onNavigateToAdminWorkbench = {
                        navController.navigate(Screen.AdminWorkbench.route)
                    }
                )
            }

            // 6.4 管理员工作台（仅管理员可见与可访问，页面内部带权限守卫）
            composable(Screen.AdminWorkbench.route) {
                val viewModel: AdminWorkbenchViewModel = hiltViewModel()
                AdminWorkbenchScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToRecipeDetail = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId.toString()))
                    },
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId.toString()))
                    },
                    onNavigateToUserSpace = { userId ->
                        navController.navigate(Screen.UserSpace.createRoute(userId))
                    }
                )
            }

            // 6.3 个人健康档案
            composable(Screen.HealthProfile.route) {
                val viewModel: HealthProfileViewModel = hiltViewModel()
                HealthProfileScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // 6.1 编辑资料
            composable(Screen.EditProfile.route) {
                val viewModel: EditProfileViewModel = hiltViewModel()
                EditProfileScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onSaveSuccess = { navController.popBackStack() }
                )
            }

            // 6.2 修改密码
            composable(Screen.ChangePassword.route) {
                val viewModel: ChangePasswordViewModel = hiltViewModel()
                ChangePasswordScreen(
                    state = viewModel.state.collectAsStateWithLifecycle().value,
                    onEvent = viewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onChangeSuccess = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
