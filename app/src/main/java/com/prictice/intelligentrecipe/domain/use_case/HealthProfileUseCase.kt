package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.HealthProfile
import com.prictice.intelligentrecipe.domain.model.HealthProfileUpsertParam
import com.prictice.intelligentrecipe.domain.repository.HealthProfileRepository
import javax.inject.Inject

class GetMyHealthProfileUseCase @Inject constructor(
    private val repository: HealthProfileRepository
) {
    suspend operator fun invoke(): Result<HealthProfile> = repository.getMyHealthProfile()
}

class SaveHealthProfileUseCase @Inject constructor(
    private val repository: HealthProfileRepository
) {
    suspend operator fun invoke(param: HealthProfileUpsertParam): Result<HealthProfile> =
        repository.saveHealthProfile(param)
}
