package com.prictice.intelligentrecipe.ui.health

import com.prictice.intelligentrecipe.domain.model.HealthProfile

data class HealthProfileState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val savedProfile: HealthProfile? = null,
    // 表单字段
    val gender: String = "",
    val age: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val goal: String = "MAINTAIN",
    val dietPreference: String = "",
    val allergies: String = "",
    val dailyCalorieTarget: String = "",
    val dailyProteinTarget: String = "",
    val dailyFatTarget: String = "",
    val dailyCarbsTarget: String = "",
    val message: String? = null,
    val error: String? = null
)
