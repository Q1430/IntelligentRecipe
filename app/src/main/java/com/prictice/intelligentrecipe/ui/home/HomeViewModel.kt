package com.prictice.intelligentrecipe.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.util.query
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.use_case.GetAllCategoriesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetFavoritesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPopularRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesByCategoriesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val  searchRecipesUseCase: SearchRecipesUseCase,
    private val getAllCategoriesUseCase: GetAllCategoriesUseCase,
    private val getPopularRecipesUseCase: GetPopularRecipesUseCase,
    private val getRecipesByCategoriesUseCase: GetRecipesByCategoriesUseCase
):ViewModel(){

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()


    init {
        //页面一创建就拉取菜谱
        loadAllCategories()
        loadUserFavorites()
        // 开启搜索和分类过滤的响应式监听管道
        setupSearchPipeline()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.CategorySelected -> {
                if (_state.value.selectedCategory.contains(event.category)){
                    _state.update { it.copy(
                        selectedCategory = it.selectedCategory - event.category,
                        searchQuery = "",
                        currentPage = 1,
                        hasMoreData = true
                    ) }
                }else{
                    _state.update { it.copy(
                        selectedCategory = it.selectedCategory + event.category,
                        searchQuery = "",
                        currentPage = 1,
                        hasMoreData = true
                    ) }
                }
            }
            is HomeEvent.SearchQueryChanged -> {
                _state.update { it.copy(
                    searchQuery = event.query,
                    selectedCategory = emptyList(),
                    currentPage = 1,
                    hasMoreData = true
                ) }
            }
            is HomeEvent.RefreshRecipes -> {
                _state.update { it.copy(currentPage = 1, hasMoreData = true) }
                setupSearchPipeline()
            }
            is HomeEvent.ToggleFavorite -> {
                toggleFavorite(event.recipeId)
            }
            is HomeEvent.LoadMoreRecipes -> {
                loadMoreRecipes()
            }
        }
    }
    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun setupSearchPipeline() {
        //监听State中的 searchQuery和selectedCategory
        // 监听 State 中的 searchQuery 和 selectedCategory 变化
        _state.map { it.searchQuery to it.selectedCategory }
            .distinctUntilChanged()//当真实发生变化时往下走
            .debounce { (query, _) ->
                // 动态防抖：输入文字时防抖 300ms，点击分类时立即响应 (0ms)
                if (query.isNotEmpty()) 300L else 0L
            }
            .flatMapLatest {(query,categories) ->
                _state.update { it.copy(
                    isLoading = true,
                    error = null,
                    recipes = emptyList(),
                    currentPage = 1,
                    hasMoreData = true
                ) }

                //核心路由：决定调用哪个UseCase
                when {
                    query.isNotEmpty() -> searchRecipesUseCase(query, page = 1, size = 10)
                    categories.isNotEmpty() -> getRecipesByCategoriesUseCase(categories, page = 1, size = 10)
                    else -> getRecipesUseCase(page = 1, size = 10) // 默认拉取推荐/最新菜谱
                }
            }
            .onEach { result ->
                result.onSuccess { recipes  ->
                    _state.update { it.copy(
                        isLoading = false,
                        recipes = recipes,
                        hasMoreData = recipes.size >= 10
                    ) }
                }.onFailure { e->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "网络繁忙，请稍后再试")
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    // 加载更多数据
    private fun loadMoreRecipes() {
        // 防止重复加载
        if (_state.value.isLoadingMore || !_state.value.hasMoreData || _state.value.isLoading) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            val nextPage = _state.value.currentPage + 1
            val query = _state.value.searchQuery
            val categories = _state.value.selectedCategory

            // 根据当前状态选择对应的UseCase
            val result = when {
                query.isNotEmpty() -> searchRecipesUseCase(query, page = nextPage, size = 10)
                categories.isNotEmpty() -> getRecipesByCategoriesUseCase(categories, page = nextPage, size = 10)
                else -> getRecipesUseCase(page = nextPage, size = 10)
            }

            result.collect { res ->
                res.onSuccess { newRecipes ->
                    _state.update {
                        it.copy(
                            recipes = it.recipes + newRecipes, // 追加新数据
                            currentPage = nextPage,
                            isLoadingMore = false,
                            hasMoreData = newRecipes.size >= 10
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            error = e.message ?: "加载更多失败"
                        )
                    }
                }
            }
        }
    }

    private fun loadAllCategories() {
        viewModelScope.launch {
            getAllCategoriesUseCase().collect{result ->
                result.onSuccess { categories ->
                    _state.update { it.copy(categories = categories.toSet()) }
                }.onFailure { _state.update { it.copy(categories = listOf("beef","Chicken").toSet()) } }

            }
        }
    }



//    private fun searchRecipesByCategories() {
//        viewModelScope.launch {
//            _state.update { it.copy(isLoading = true, error = null) }
//            val result: Flow<Result<List<Recipe>>>
//            if(_state.value.selectedCategory.isEmpty()){
//                result = getPopularRecipesUseCase()
//            }else{
//                result = getRecipesByCategoriesUseCase(_state.value.selectedCategory)
//            }
//
//            result.collect{res ->
//                res.onSuccess { recipes ->
//                    _state.update { it.copy(isLoading = false, recipes = recipes) }
//                }.onFailure { e ->
//                    _state.update { it.copy(isLoading = false, error = e.message?:"网络繁忙，请稍后再试", searchQuery = "") }
//                }
//            }
//        }
//    }

    //初始加载收藏列表
    private fun loadUserFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase().collect{result ->
                result.onSuccess { favorites ->
                    // 从 List<UserFavorite> 中提取出所有的 recipeId，转成 Set
                    val favoriteIds = favorites.map { it.id }.toSet()
                    //更新到State里
                    _state.update { it.copy(favoriteRecipeIds = favoriteIds) }

                }.onFailure {
                    //初始化收藏状态失败可以静默处理，或者打印日志，不打断主列表的展示
                }
            }
        }
    }
//    private fun searchRecipes() {
//        viewModelScope.launch {
//            _state.update { it.copy(isLoading = true, error = null) }
//            val result: Flow<Result<List<Recipe>>>
//            if(_state.value.searchQuery == ""){
//                result = getPopularRecipesUseCase()
//            }else{
//                result = searchRecipesUseCase(_state.value.searchQuery)
//            }
//
//            result.collect{res ->
//                res.onSuccess { recipes ->
//                    _state.update { it.copy(isLoading = false, recipes = recipes) }
//                }.onFailure { e ->
//                    _state.update { it.copy(isLoading = false, error = e.message?:"网络繁忙，请稍后再试", selectedCategory = emptyList()) }
//                }
//            }
//        }
//    }


    private fun toggleFavorite(recipeId: Long) {
        val currentFavorites = _state.value.favoriteRecipeIds.toMutableSet()
        val isAdding = !currentFavorites.contains(recipeId)

        //乐观更新：瞬间修改本地状态
        if (isAdding){
            currentFavorites.add(recipeId)
        }else{
            currentFavorites.remove(recipeId)
        }
        _state.update { it.copy(favoriteRecipeIds = currentFavorites) }

        //发起真实的网络请求
        viewModelScope.launch {

            val result = toggleFavoriteUseCase(recipeId)

            result.collect{res ->
                res.onFailure { exception ->
                    //失败回滚
                    _state.update { currentState ->
                        val rolledBackFavorites = currentState.favoriteRecipeIds.toMutableSet()
                        if(isAdding){
                            rolledBackFavorites.remove(recipeId)
                        }else{
                            rolledBackFavorites.add(recipeId)
                        }

                        currentState.copy(favoriteRecipeIds = rolledBackFavorites,
                        error = exception.message?:"收藏失败，请检查网路"
                        )
                    }
                }
            }
        }


    }

    private fun loadRecipes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            //默认拉取第一页十条数据
            getRecipesUseCase(page = 1,size=10).collect{result ->
                result.onSuccess { recipes ->
                    _state.update {
                        it.copy(recipes=recipes, isLoading = false)
                    }
                }.onFailure { exception ->
                    _state.update {
                        it.copy(isLoading = false, error = exception.message ?: "获取菜谱失败")
                    }
                }
            }
        }
    }
}