package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.HealthProfile
import com.prictice.intelligentrecipe.domain.model.HealthProfileUpsertParam

interface HealthProfileRepository {
    suspend fun getMyHealthProfile(): Result<HealthProfile>

    suspend fun saveHealthProfile(param: HealthProfileUpsertParam): Result<HealthProfile>
}
