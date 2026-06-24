package com.sky.calendarreflect.domain.usecase

import com.sky.calendarreflect.data.repository.SyncRepository
import javax.inject.Inject

class TriggerSyncUseCase @Inject constructor(
    private val syncRepository: SyncRepository
) {
    suspend operator fun invoke() = syncRepository.triggerSync()
}
