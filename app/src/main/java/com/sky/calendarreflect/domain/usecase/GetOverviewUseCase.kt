package com.sky.calendarreflect.domain.usecase

import com.sky.calendarreflect.data.repository.ReflectionRepository
import com.sky.calendarreflect.domain.model.OverviewData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetOverviewUseCase @Inject constructor(
    private val reflectionRepository: ReflectionRepository
) {
    operator fun invoke(): Flow<OverviewData> = flow {
        emit(reflectionRepository.getOverview())
    }
}
