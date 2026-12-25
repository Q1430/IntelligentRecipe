package com.prictice.intelligentrecipe.domain.model

data class HealthProfile(
    val userId: Long? = null,
    val gender: String? = null,
    val age: Int? = null,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val bmi: Double? = null,
    val bmiCategory: String? = null,
    val goal: String = "MAINTAIN",
    val dietPreference: String = "",
    val allergies: String = "",
    val allergyList: List<String> = emptyList(),
    val dailyCalorieTarget: Int? = null,
    val dailyProteinTarget: Int? = null,
    val dailyFatTarget: Int? = null,
    val dailyCarbsTarget: Int? = null
)

data class HealthProfileUpsertParam(
    val gender: String? = null,
    val age: Int? = null,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val goal: String = "MAINTAIN",
    val dietPreference: String? = null,
    val allergies: String? = null,
    val dailyCalorieTarget: Int? = null,
    val dailyProteinTarget: Int? = null,
    val dailyFatTarget: Int? = null,
    val dailyCarbsTarget: Int? = null
)
