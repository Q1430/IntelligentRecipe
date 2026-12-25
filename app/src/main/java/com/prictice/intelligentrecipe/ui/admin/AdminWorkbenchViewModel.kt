package com.prictice.intelligentrecipe.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.data.remote.common.ApiException
import com.prictice.intelligentrecipe.domain.use_case.AdminCreateIngredientUseCase
import com.prictice.intelligentrecipe.domain.use_case.AdminDeleteIngredientUseCase
import com.prictice.intelligentrecipe.domain.use_case.AdminUpdateIngredientUseCase
import com.prictice.intelligentrecipe.domain.use_case.CheckIsAdminUseCase
import com.prictice.intelligentrecipe.domain.use_case.CreateSensitiveWordUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeleteSensitiveWordUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetAdminOverviewStatsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetAdminReportsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetAdminUsersUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetAllIngredientsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetSensitiveWordsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.HandleAdminReportUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdateAdminRecipeStatusUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdateAdminUserStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminWorkbenchViewModel @Inject constructor(
    private val checkIsAdminUseCase: CheckIsAdminUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getOverviewStatsUseCase: GetAdminOverviewStatsUseCase,
    private val getAdminReportsUseCase: GetAdminReportsUseCase,
    private val handleAdminReportUseCase: HandleAdminReportUseCase,
    private val getAdminUsersUseCase: GetAdminUsersUseCase,
    private val updateAdminUserStatusUseCase: UpdateAdminUserStatusUseCase,
    private val updateAdminRecipeStatusUseCase: UpdateAdminRecipeStatusUseCase,
    private val getRecipesUseCase: GetRecipesUseCase,
    private val searchRecipesUseCase: SearchRecipesUseCase,
    private val getSensitiveWordsUseCase: GetSensitiveWordsUseCase,
    private val createSensitiveWordUseCase: CreateSensitiveWordUseCase,
    private val deleteSensitiveWordUseCase: DeleteSensitiveWordUseCase,
    private val getAllIngredientsUseCase: GetAllIngredientsUseCase,
    private val adminCreateIngredientUseCase: AdminCreateIngredientUseCase,
    private val adminUpdateIngredientUseCase: AdminUpdateIngredientUseCase,
    private val adminDeleteIngredientUseCase: AdminDeleteIngredientUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AdminWorkbenchState())
    val state: StateFlow<AdminWorkbenchState> = _state.asStateFlow()

    init {
        verifyAdminAndBootstrap()
    }

    private fun verifyAdminAndBootstrap() {
        viewModelScope.launch {
            _state.update { it.copy(isCheckingAuth = true) }
            val isAdmin = checkIsAdminUseCase()
            if (!isAdmin) {
                _state.update {
                    it.copy(
                        isCheckingAuth = false,
                        isAuthorized = false,
                        accessDenied = true
                    )
                }
                return@launch
            }
            _state.update { it.copy(isCheckingAuth = false, isAuthorized = true, accessDenied = false) }
            loadCurrentAdminId()
            loadOverviewStats()
        }
    }

    private fun loadCurrentAdminId() {
        viewModelScope.launch {
            getUserProfileUseCase().collect { res ->
                res.onSuccess { me ->
                    _state.update { it.copy(currentAdminUserId = me.id) }
                }
            }
        }
    }

    fun onEvent(event: AdminWorkbenchEvent) {
        if (!_state.value.isAuthorized && event !is AdminWorkbenchEvent.DismissMessage) return

        when (event) {
            is AdminWorkbenchEvent.SelectTab -> {
                _state.update { it.copy(selectedTab = event.tab) }
                loadTabIfNeeded(event.tab, force = false)
            }
            is AdminWorkbenchEvent.RefreshCurrentTab -> {
                loadTabIfNeeded(_state.value.selectedTab, force = true)
            }
            is AdminWorkbenchEvent.SetReportStatusFilter -> {
                _state.update { it.copy(reportStatusFilter = event.status) }
                loadReports(page = 1)
            }
            is AdminWorkbenchEvent.LoadMoreReports -> {
                val cur = _state.value
                if (!cur.isLoadingReports && cur.hasMoreReports) loadReports(cur.reportsPage + 1)
            }
            is AdminWorkbenchEvent.OpenHandleReportDialog -> _state.update { it.copy(handlingReport = event.report) }
            is AdminWorkbenchEvent.DismissHandleReportDialog -> _state.update { it.copy(handlingReport = null) }
            is AdminWorkbenchEvent.SubmitHandleReport -> handleReport(event)

            is AdminWorkbenchEvent.UserSearchChanged -> _state.update { it.copy(userSearchQuery = event.query) }
            is AdminWorkbenchEvent.SetUserStatusFilter -> {
                _state.update { it.copy(userStatusFilter = event.status) }
                loadUsers(page = 1)
            }
            is AdminWorkbenchEvent.SearchUsers -> loadUsers(page = 1)
            is AdminWorkbenchEvent.LoadMoreUsers -> {
                val cur = _state.value
                if (!cur.isLoadingUsers && cur.hasMoreUsers) loadUsers(cur.usersPage + 1)
            }
            is AdminWorkbenchEvent.RequestToggleUserStatus -> _state.update { it.copy(togglingUser = event.user) }
            is AdminWorkbenchEvent.DismissToggleUserDialog -> _state.update { it.copy(togglingUser = null) }
            is AdminWorkbenchEvent.ConfirmToggleUserStatus -> confirmToggleUserStatus()

            is AdminWorkbenchEvent.RecipeSearchChanged -> _state.update { it.copy(recipeSearchQuery = event.query) }
            is AdminWorkbenchEvent.SearchRecipes -> loadRecipes()
            is AdminWorkbenchEvent.ManualRecipeIdChanged -> _state.update { it.copy(manualRecipeIdInput = event.idText.filter { ch -> ch.isDigit() }) }
            is AdminWorkbenchEvent.UpdateRecipeStatus -> updateRecipeStatus(event.recipeId, event.status)

            is AdminWorkbenchEvent.SelectDictionarySubTab -> {
                _state.update { it.copy(dictionarySubTab = event.subTab) }
                when (event.subTab) {
                    DictionarySubTab.SENSITIVE_WORDS -> if (_state.value.sensitiveWords.isEmpty()) loadSensitiveWords()
                    DictionarySubTab.INGREDIENTS -> if (_state.value.ingredients.isEmpty()) loadIngredients()
                }
            }
            is AdminWorkbenchEvent.OpenAddSensitiveWordDialog -> _state.update { it.copy(showAddSensitiveWordDialog = true) }
            is AdminWorkbenchEvent.DismissAddSensitiveWordDialog -> _state.update { it.copy(showAddSensitiveWordDialog = false) }
            is AdminWorkbenchEvent.AddSensitiveWord -> addSensitiveWord(event.word, event.category)
            is AdminWorkbenchEvent.DeleteSensitiveWord -> deleteSensitiveWord(event.wordId)

            is AdminWorkbenchEvent.IngredientSearchChanged -> _state.update { it.copy(ingredientSearchQuery = event.query) }
            is AdminWorkbenchEvent.OpenCreateIngredientDialog -> _state.update {
                it.copy(showIngredientDialog = true, editingIngredient = null)
            }
            is AdminWorkbenchEvent.OpenEditIngredientDialog -> _state.update {
                it.copy(showIngredientDialog = true, editingIngredient = event.ingredient)
            }
            is AdminWorkbenchEvent.DismissIngredientDialog -> _state.update {
                it.copy(showIngredientDialog = false, editingIngredient = null)
            }
            is AdminWorkbenchEvent.SaveIngredient -> saveIngredient(event.name, event.category, event.imageUrl)
            is AdminWorkbenchEvent.DeleteIngredient -> deleteIngredient(event.ingredientId)

            is AdminWorkbenchEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun loadTabIfNeeded(tab: AdminTab, force: Boolean) {
        when (tab) {
            AdminTab.OVERVIEW -> if (force || _state.value.stats == null) loadOverviewStats()
            AdminTab.REPORTS -> if (force || _state.value.reports.isEmpty()) loadReports(page = 1)
            AdminTab.USERS -> if (force || _state.value.users.isEmpty()) loadUsers(page = 1)
            AdminTab.RECIPES -> if (force || _state.value.recipes.isEmpty()) loadRecipes()
            AdminTab.DICTIONARY -> when (_state.value.dictionarySubTab) {
                DictionarySubTab.SENSITIVE_WORDS -> if (force || _state.value.sensitiveWords.isEmpty()) loadSensitiveWords()
                DictionarySubTab.INGREDIENTS -> if (force || _state.value.ingredients.isEmpty()) loadIngredients()
            }
        }
    }

    private fun handleFailure(e: Throwable, fallback: String) {
        if (e is ApiException && e.code == 403) {
            _state.update { it.copy(isAuthorized = false, accessDenied = true, isSubmitting = false) }
        } else {
            _state.update { it.copy(isSubmitting = false, error = e.message ?: fallback) }
        }
    }

    private fun loadOverviewStats() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingStats = true) }
            getOverviewStatsUseCase()
                .onSuccess { stats -> _state.update { it.copy(stats = stats, isLoadingStats = false) } }
                .onFailure { e ->
                    _state.update { it.copy(isLoadingStats = false) }
                    handleFailure(e, "加载看板数据失败")
                }
        }
    }

    private fun loadReports(page: Int) {
        val statusFilter = _state.value.reportStatusFilter.ifBlank { null }
        viewModelScope.launch {
            _state.update { it.copy(isLoadingReports = true) }
            getAdminReportsUseCase(status = statusFilter, page = page, size = 20)
                .onSuccess { paged ->
                    _state.update { cur ->
                        val merged = if (page == 1) paged.items
                        else (cur.reports + paged.items).distinctBy { it.id }
                        cur.copy(
                            reports = merged,
                            reportsPage = paged.pageNum,
                            hasMoreReports = paged.hasMore,
                            isLoadingReports = false
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoadingReports = false) }
                    handleFailure(e, "加载举报工单失败")
                }
        }
    }

    private fun handleReport(event: AdminWorkbenchEvent.SubmitHandleReport) {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            handleAdminReportUseCase(
                reportId = event.reportId,
                status = event.status,
                handleNote = event.handleNote,
                removeTarget = event.removeTarget
            ).onSuccess {
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        handlingReport = null,
                        message = "举报工单 #${event.reportId} 处理完成"
                    )
                }
                loadReports(page = 1)
                loadOverviewStats()
            }.onFailure { e -> handleFailure(e, "处理工单失败") }
        }
    }

    private fun loadUsers(page: Int) {
        val keyword = _state.value.userSearchQuery.trim().ifBlank { null }
        val status = _state.value.userStatusFilter.ifBlank { null }
        viewModelScope.launch {
            _state.update { it.copy(isLoadingUsers = true) }
            getAdminUsersUseCase(keyword = keyword, status = status, page = page, size = 20)
                .onSuccess { paged ->
                    _state.update { cur ->
                        val merged = if (page == 1) paged.items
                        else (cur.users + paged.items).distinctBy { it.id }
                        cur.copy(
                            users = merged,
                            usersPage = paged.pageNum,
                            hasMoreUsers = paged.hasMore,
                            isLoadingUsers = false
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoadingUsers = false) }
                    handleFailure(e, "加载用户列表失败")
                }
        }
    }

    private fun confirmToggleUserStatus() {
        val target = _state.value.togglingUser ?: return
        val newStatus = if (target.isBanned) "ACTIVE" else "BANNED"
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, togglingUser = null) }
            updateAdminUserStatusUseCase(target.id, newStatus)
                .onSuccess {
                    _state.update { cur ->
                        cur.copy(
                            isSubmitting = false,
                            users = cur.users.map { u -> if (u.id == target.id) u.copy(status = newStatus) else u },
                            message = if (newStatus == "BANNED") "已封禁用户「${target.displayName}」" else "已解封用户「${target.displayName}」"
                        )
                    }
                }
                .onFailure { e -> handleFailure(e, "更新用户状态失败") }
        }
    }

    private fun loadRecipes() {
        val keyword = _state.value.recipeSearchQuery.trim()
        viewModelScope.launch {
            _state.update { it.copy(isLoadingRecipes = true) }
            val flow = if (keyword.isBlank()) {
                getRecipesUseCase(page = 1, size = 20)
            } else {
                searchRecipesUseCase(keyword = keyword, page = 1, size = 20)
            }
            flow.collect { res ->
                res.onSuccess { paged ->
                    _state.update { it.copy(recipes = paged.items, isLoadingRecipes = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoadingRecipes = false, error = e.message ?: "加载菜谱失败") }
                }
            }
        }
    }

    private fun updateRecipeStatus(recipeId: Long, status: String) {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            updateAdminRecipeStatusUseCase(recipeId, status)
                .onSuccess {
                    val label = when (status) {
                        "PUBLISHED" -> "已发布"
                        "REJECTED" -> "已驳回下架"
                        else -> "已退回草稿"
                    }
                    _state.update { cur ->
                        cur.copy(
                            isSubmitting = false,
                            recipes = cur.recipes.map { r -> if (r.id == recipeId) r.copy(status = status) else r },
                            message = "菜谱 #$recipeId 状态已更新为「$label」"
                        )
                    }
                }
                .onFailure { e -> handleFailure(e, "更新菜谱状态失败") }
        }
    }

    private fun loadSensitiveWords() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingSensitiveWords = true) }
            getSensitiveWordsUseCase()
                .onSuccess { list -> _state.update { it.copy(sensitiveWords = list, isLoadingSensitiveWords = false) } }
                .onFailure { e ->
                    _state.update { it.copy(isLoadingSensitiveWords = false) }
                    handleFailure(e, "加载敏感词失败")
                }
        }
    }

    private fun addSensitiveWord(word: String, category: String) {
        if (word.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            createSensitiveWordUseCase(word, category)
                .onSuccess { created ->
                    _state.update { cur ->
                        cur.copy(
                            isSubmitting = false,
                            showAddSensitiveWordDialog = false,
                            sensitiveWords = listOf(created) + cur.sensitiveWords.filterNot { it.id == created.id },
                            message = "敏感词「${created.word}」已生效"
                        )
                    }
                }
                .onFailure { e -> handleFailure(e, "新增敏感词失败") }
        }
    }

    private fun deleteSensitiveWord(wordId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            deleteSensitiveWordUseCase(wordId)
                .onSuccess {
                    _state.update { cur ->
                        cur.copy(
                            isSubmitting = false,
                            sensitiveWords = cur.sensitiveWords.filterNot { it.id == wordId },
                            message = "敏感词已删除"
                        )
                    }
                }
                .onFailure { e -> handleFailure(e, "删除敏感词失败") }
        }
    }

    private fun loadIngredients() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingIngredients = true) }
            getAllIngredientsUseCase().collect { res ->
                res.onSuccess { list ->
                    _state.update { it.copy(ingredients = list, isLoadingIngredients = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoadingIngredients = false, error = e.message ?: "加载食材字典失败") }
                }
            }
        }
    }

    private fun saveIngredient(name: String, category: String, imageUrl: String) {
        if (name.isBlank()) return
        val editing = _state.value.editingIngredient
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            val result = if (editing == null) {
                adminCreateIngredientUseCase(name, category, imageUrl).map { }
            } else {
                adminUpdateIngredientUseCase(editing.id, name, category, imageUrl)
            }
            result.onSuccess {
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        showIngredientDialog = false,
                        editingIngredient = null,
                        message = if (editing == null) "食材「$name」已新增" else "食材「$name」已更新"
                    )
                }
                loadIngredients()
            }.onFailure { e -> handleFailure(e, "保存食材失败") }
        }
    }

    private fun deleteIngredient(ingredientId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            adminDeleteIngredientUseCase(ingredientId)
                .onSuccess {
                    _state.update { cur ->
                        cur.copy(
                            isSubmitting = false,
                            ingredients = cur.ingredients.filterNot { it.id == ingredientId },
                            message = "食材字典条目已删除"
                        )
                    }
                }
                .onFailure { e -> handleFailure(e, "删除食材失败") }
        }
    }
}
