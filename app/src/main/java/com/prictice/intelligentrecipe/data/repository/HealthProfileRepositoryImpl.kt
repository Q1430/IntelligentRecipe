package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.remote.api.HealthProfileApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.dto.HealthProfileDto
import com.prictice.intelligentrecipe.data.remote.dto.HealthProfileUpsertRequestDto
import com.prictice.intelligentrecipe.domain.model.HealthProfile
import com.prictice.intelligentrecipe.domain.model.HealthProfileUpsertParam
import com.prictice.intelligentrecipe.domain.repository.HealthProfileRepository
import javax.inject.Inject

class HealthProfileRepositoryImpl @Inject constructor(
    private val healthProfileApi: HealthProfileApi
) : HealthProfileRepository {

    override suspend fun getMyHealthProfile(): Result<HealthProfile> {
        return safeApiCall { healthProfileApi.getMyHealthProfile() }.map { it.toDomain() }
    }

    override suspend fun saveHealthProfile(param: HealthProfileUpsertParam): Result<HealthProfile> {
        return safeApiCall {
            healthProfileApi.upsertHealthProfile(
                HealthProfileUpsertRequestDto(
                    gender = param.gender?.ifBlank { null },
                    age = param.age,
                    heightCm = param.heightCm,
                    weightKg = param.weightKg,
                    goal = param.goal,
                    dietPreference = param.dietPreference?.trim()?.ifBlank { null },
                    allergies = param.allergies?.trim()?.ifBlank { null },
                    dailyCalorieTarget = param.dailyCalorieTarget,
                    dailyProteinTarget = param.dailyProteinTarget,
                    dailyFatTarget = param.dailyFatTarget,
                    dailyCarbsTarget = param.dailyCarbsTarget
                )
            )
        }.map { it.toDomain() }
    }

    private fun HealthProfileDto.toDomain(): HealthProfile {
        return HealthProfile(
            userId = userId,
            gender = gender,
            age = age,
            heightCm = heightCm,
            weightKg = weightKg,
            bmi = bmi,
            bmiCategory = bmiCategory,
            goal = goal ?: "MAINTAIN",
            dietPreference = dietPreference ?: "",
            allergies = allergies ?: "",
            allergyList = allergyList,
            dailyCalorieTarget = dailyCalorieTarget,
            dailyProteinTarget = dailyProteinTarget,
            dailyFatTarget = dailyFatTarget,
            dailyCarbsTarget = dailyCarbsTarget
        )
    }
}
