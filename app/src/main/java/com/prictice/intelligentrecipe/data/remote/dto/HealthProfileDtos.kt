package com.prictice.intelligentrecipe.data.remote.dto

data class HealthProfileDto(
    val userId: Long? = null,
    val gender: String? = null,
    val age: Int? = null,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val bmi: Double? = null,
    val bmiCategory: String? = null,
    val goal: String? = null,
    val dietPreference: String? = null,
    val allergies: String? = null,
    val allergyList: List<String> = emptyList(),
    val dailyCalorieTarget: Int? = null,
    val dailyProteinTarget: Int? = null,
    val dailyFatTarget: Int? = null,
    val dailyCarbsTarget: Int? = null
)

data class HealthProfileUpsertRequestDto(
    val gender: String? = null,
    val age: Int? = null,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val goal: String? = "MAINTAIN",
    val dietPreference: String? = null,
    val allergies: String? = null,
    val dailyCalorieTarget: Int? = null,
    val dailyProteinTarget: Int? = null,
    val dailyFatTarget: Int? = null,
    val dailyCarbsTarget: Int? = null
)
