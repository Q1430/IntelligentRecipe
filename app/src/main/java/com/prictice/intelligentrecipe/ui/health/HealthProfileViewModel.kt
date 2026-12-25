package com.prictice.intelligentrecipe.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.HealthProfile
import com.prictice.intelligentrecipe.domain.model.HealthProfileUpsertParam
import com.prictice.intelligentrecipe.domain.use_case.GetMyHealthProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.SaveHealthProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HealthProfileViewModel @Inject constructor(
    private val getMyHealthProfileUseCase: GetMyHealthProfileUseCase,
    private val saveHealthProfileUseCase: SaveHealthProfileUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HealthProfileState())
    val state: StateFlow<HealthProfileState> = _state.asStateFlow()

    init {
        loadProfile()
    }

    fun onEvent(event: HealthProfileEvent) {
        when (event) {
            is HealthProfileEvent.GenderChanged -> _state.update { it.copy(gender = event.value) }
            is HealthProfileEvent.AgeChanged -> _state.update { it.copy(age = event.value.filter { c -> c.isDigit() }) }
            is HealthProfileEvent.HeightChanged -> _state.update { it.copy(heightCm = event.value.filter { c -> c.isDigit() || c == '.' }) }
            is HealthProfileEvent.WeightChanged -> _state.update { it.copy(weightKg = event.value.filter { c -> c.isDigit() || c == '.' }) }
            is HealthProfileEvent.GoalChanged -> _state.update { it.copy(goal = event.value) }
            is HealthProfileEvent.DietPreferenceChanged -> _state.update { it.copy(dietPreference = event.value) }
            is HealthProfileEvent.AllergiesChanged -> _state.update { it.copy(allergies = event.value) }
            is HealthProfileEvent.CalorieTargetChanged -> _state.update { it.copy(dailyCalorieTarget = event.value.filter { c -> c.isDigit() }) }
            is HealthProfileEvent.ProteinTargetChanged -> _state.update { it.copy(dailyProteinTarget = event.value.filter { c -> c.isDigit() }) }
            is HealthProfileEvent.FatTargetChanged -> _state.update { it.copy(dailyFatTarget = event.value.filter { c -> c.isDigit() }) }
            is HealthProfileEvent.CarbsTargetChanged -> _state.update { it.copy(dailyCarbsTarget = event.value.filter { c -> c.isDigit() }) }
            is HealthProfileEvent.ClearManualTargetsForAutoCalc -> {
                _state.update {
                    it.copy(
                        dailyCalorieTarget = "",
                        dailyProteinTarget = "",
                        dailyFatTarget = "",
                        dailyCarbsTarget = "",
                        message = "已清空手动目标，点击保存将由系统按 Mifflin-St Jeor 公式自动估算"
                    )
                }
            }
            is HealthProfileEvent.Save -> saveProfile()
            is HealthProfileEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getMyHealthProfileUseCase().onSuccess { profile ->
                applyLoadedProfile(profile)
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "加载健康档案失败") }
            }
        }
    }

    private fun saveProfile() {
        val s = _state.value
        val age = s.age.toIntOrNull()
        val height = s.heightCm.toDoubleOrNull()
        val weight = s.weightKg.toDoubleOrNull()

        if (age != null && age !in 1..120) {
            _state.update { it.copy(error = "年龄范围需在 1~120 岁") }
            return
        }
        if (height != null && (height < 50.0 || height > 250.0)) {
            _state.update { it.copy(error = "身高范围需在 50~250 cm") }
            return
        }
        if (weight != null && (weight < 20.0 || weight > 300.0)) {
            _state.update { it.copy(error = "体重范围需在 20~300 kg") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            val result = saveHealthProfileUseCase(
                HealthProfileUpsertParam(
                    gender = s.gender.ifBlank { null },
                    age = age,
                    heightCm = height,
                    weightKg = weight,
                    goal = s.goal,
                    dietPreference = s.dietPreference.ifBlank { null },
                    allergies = s.allergies.ifBlank { null },
                    dailyCalorieTarget = s.dailyCalorieTarget.toIntOrNull(),
                    dailyProteinTarget = s.dailyProteinTarget.toIntOrNull(),
                    dailyFatTarget = s.dailyFatTarget.toIntOrNull(),
                    dailyCarbsTarget = s.dailyCarbsTarget.toIntOrNull()
                )
            )
            result.onSuccess { saved ->
                applyLoadedProfile(saved)
                _state.update { it.copy(isSaving = false, message = "健康档案已保存并更新推荐策略") }
            }.onFailure { e ->
                _state.update { it.copy(isSaving = false, error = e.message ?: "保存健康档案失败") }
            }
        }
    }

    private fun applyLoadedProfile(profile: HealthProfile) {
        _state.update {
            it.copy(
                isLoading = false,
                savedProfile = profile,
                gender = profile.gender ?: "",
                age = profile.age?.toString() ?: "",
                heightCm = profile.heightCm?.toString() ?: "",
                weightKg = profile.weightKg?.toString() ?: "",
                goal = profile.goal,
                dietPreference = profile.dietPreference,
                allergies = profile.allergies,
                dailyCalorieTarget = profile.dailyCalorieTarget?.toString() ?: "",
                dailyProteinTarget = profile.dailyProteinTarget?.toString() ?: "",
                dailyFatTarget = profile.dailyFatTarget?.toString() ?: "",
                dailyCarbsTarget = profile.dailyCarbsTarget?.toString() ?: ""
            )
        }
    }
}
