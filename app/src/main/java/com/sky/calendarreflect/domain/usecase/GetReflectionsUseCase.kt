package com.sky.calendarreflect.domain.usecase

import com.sky.calendarreflect.data.repository.ReflectionRepository
import com.sky.calendarreflect.domain.model.Reflection
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetReflectionsUseCase @Inject constructor(
    private val reflectionRepository: ReflectionRepository
) {
    operator fun invoke(period: String): Flow<List<Reflection>> =
        reflectionRepository.getReflections(period)
}
