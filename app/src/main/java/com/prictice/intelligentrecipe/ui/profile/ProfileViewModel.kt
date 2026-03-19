package com.prictice.intelligentrecipe.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetFavoritesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyPostUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdateUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val updateProfileUseCase: UpdateUserProfileUseCase,
    private val getMyPostUseCase: GetMyPostUseCase
) :ViewModel(){
    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()


    init {
        loadProfileData()
        loadTabContent(state.value.selectedTab)
    }

    fun onEvent(event: ProfileEvent){
        when(event){
            is ProfileEvent.TabSelected ->{
                _state.update { it.copy(selectedTab = event.tab) }
                loadTabContent(event.tab)
            }
            is ProfileEvent.RefreshProfile ->{
                loadProfileData()
            }
        }
    }

//转换标签
    private fun loadTabContent(selectedTab: String) {

        viewModelScope.launch {
            if (selectedTab == "我的收藏") {
                getFavoritesUseCase().collect { result ->
                    result.onSuccess { favorites ->
                        _state.update { it.copy(myFavorites = favorites) }
                    }
                }
            } else if (selectedTab == "我的动态") {
                getMyPostUseCase().collect{ result ->
                    result.onSuccess{ posts ->
                        _state.update{it.copy(myPosts = posts, isLoading = false)}
                    }.onFailure{e ->
                        _state.update{it.copy(isLoading = false ,error = e.message)}
                    }
                }
            }
        }
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getUserProfileUseCase().collect { result ->
                result.onSuccess { profile ->
                    _state.update { it.copy(profile = profile, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }


}