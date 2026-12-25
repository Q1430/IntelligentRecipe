package com.prictice.intelligentrecipe.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.RecipeAdvancedFilter
import com.prictice.intelligentrecipe.domain.use_case.AdvancedSearchRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetAllCategoriesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetFavoritesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPopularRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRandomRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesByCategoriesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class HomeQueryCriteria(
    val query: String,
    val categories: List<String>,
    val feedMode: HomeFeedMode,
    val filter: RecipeAdvancedFilter
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase,
    private val getPopularRecipesUseCase: GetPopularRecipesUseCase,
    private val getRandomRecipesUseCase: GetRandomRecipesUseCase,
    private val advancedSearchRecipesUseCase: AdvancedSearchRecipesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val searchRecipesUseCase: SearchRecipesUseCase,
    private val getAllCategoriesUseCase: GetAllCategoriesUseCase,
    private val getRecipesByCategoriesUseCase: GetRecipesByCategoriesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val refreshTrigger = MutableStateFlow(0)

    init {
        loadAllCategories()
        loadUserFavorites()
        setupSearchPipeline()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.CategorySelected -> {
                _state.update {
                    val updated = if (it.selectedCategory.contains(event.category)) {
                        it.selectedCategory - event.category
                    } else {
                        it.selectedCategory + event.category
                    }
                    it.copy(
                        selectedCategory = updated,
                        searchQuery = "",
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
            }
            is HomeEvent.SearchQueryChanged -> {
                _state.update {
                    it.copy(
                        searchQuery = event.query,
                        selectedCategory = emptyList(),
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
            }
            is HomeEvent.FeedModeSelected -> {
                _state.update {
                    it.copy(
                        feedMode = event.mode,
                        selectedCategory = emptyList(),
                        searchQuery = "",
                        advancedFilter = RecipeAdvancedFilter(),
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
                if (event.mode == HomeFeedMode.RANDOM) {
                    refreshTrigger.update { it + 1 }
                }
            }
            is HomeEvent.OpenFilterSheet -> _state.update { it.copy(showFilterSheet = true) }
            is HomeEvent.DismissFilterSheet -> _state.update { it.copy(showFilterSheet = false) }
            is HomeEvent.ApplyAdvancedFilter -> {
                _state.update {
                    it.copy(
                        advancedFilter = event.filter,
                        showFilterSheet = false,
                        selectedCategory = emptyList(),
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
            }
            is HomeEvent.ResetAdvancedFilter -> {
                _state.update {
                    it.copy(
                        advancedFilter = RecipeAdvancedFilter(),
                        showFilterSheet = false,
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
            }
            is HomeEvent.RefreshRecipes -> {
                _state.update { it.copy(currentPage = 1, hasMoreData = true) }
                refreshTrigger.update { it + 1 }
                loadUserFavorites()
            }
            is HomeEvent.ToggleFavorite -> toggleFavorite(event.recipeId)
            is HomeEvent.LoadMoreRecipes -> loadMoreRecipes()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun setupSearchPipeline() {
        combine(
            _state.map {
                HomeQueryCriteria(
                    query = it.searchQuery,
                    categories = it.selectedCategory,
                    feedMode = it.feedMode,
                    filter = it.advancedFilter
                )
            }.distinctUntilChanged(),
            refreshTrigger
        ) { criteria, _ -> criteria }
            .debounce { criteria -> if (criteria.query.isNotEmpty()) 300L else 0L }
            .flatMapLatest { criteria ->
                _state.update {
                    it.copy(
                        isLoading = true,
                        error = null,
                        recipes = emptyList(),
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
                fetchPage(criteria, page = 1)
            }
            .onEach { result ->
                result.onSuccess { paged ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            recipes = paged.items,
                            currentPage = paged.pageNum,
                            hasMoreData = paged.hasMore
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "网络繁忙，请稍后再试")
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun fetchPage(criteria: HomeQueryCriteria, page: Int) = when {
        criteria.filter.isActive -> advancedSearchRecipesUseCase(
            filter = criteria.filter.copy(keyword = criteria.query.ifBlank { criteria.filter.keyword }),
            page = page,
            size = 10
        )
        criteria.query.isNotEmpty() -> searchRecipesUseCase(criteria.query, page = page, size = 10)
        criteria.categories.isNotEmpty() -> getRecipesByCategoriesUseCase(criteria.categories, page = page, size = 10)
        criteria.feedMode == HomeFeedMode.POPULAR -> getPopularRecipesUseCase(page = page, size = 10)
        criteria.feedMode == HomeFeedMode.RANDOM -> getRandomRecipesUseCase(page = page, size = 10)
        else -> getRecipesUseCase(page = page, size = 10)
    }

    private fun loadMoreRecipes() {
        if (_state.value.isLoadingMore || !_state.value.hasMoreData || _state.value.isLoading) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            val s = _state.value
            val nextPage = s.currentPage + 1
            val criteria = HomeQueryCriteria(
                query = s.searchQuery,
                categories = s.selectedCategory,
                feedMode = s.feedMode,
                filter = s.advancedFilter
            )

            fetchPage(criteria, page = nextPage).collect { res ->
                res.onSuccess { paged ->
                    _state.update {
                        it.copy(
                            recipes = it.recipes + paged.items,
                            currentPage = paged.pageNum,
                            isLoadingMore = false,
                            hasMoreData = paged.hasMore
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
            getAllCategoriesUseCase().collect { result ->
                result.onSuccess { categories ->
                    _state.update { it.copy(categories = categories.toSet()) }
                }
            }
        }
    }

    private fun loadUserFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase(page = 1, size = 50).collect { result ->
                result.onSuccess { paged ->
                    val favoriteIds = paged.items.map { it.id }.toSet()
                    _state.update { it.copy(favoriteRecipeIds = favoriteIds) }
                }
            }
        }
    }

    private fun toggleFavorite(recipeId: Long) {
        val currentFavorites = _state.value.favoriteRecipeIds.toMutableSet()
        val isAdding = !currentFavorites.contains(recipeId)

        if (isAdding) currentFavorites.add(recipeId) else currentFavorites.remove(recipeId)
        _state.update { it.copy(favoriteRecipeIds = currentFavorites) }

        viewModelScope.launch {
            toggleFavoriteUseCase(recipeId).collect { res ->
                res.onFailure { exception ->
                    _state.update { currentState ->
                        val rolledBack = currentState.favoriteRecipeIds.toMutableSet()
                        if (isAdding) rolledBack.remove(recipeId) else rolledBack.add(recipeId)
                        currentState.copy(
                            favoriteRecipeIds = rolledBack,
                            error = exception.message ?: "收藏失败，请检查网络"
                        )
                    }
                }
            }
        }
    }
}
