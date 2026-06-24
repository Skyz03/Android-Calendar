package com.sky.calendarreflect.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sky.calendarreflect.data.local.entities.ReflectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflections WHERE period = :period ORDER BY periodStart DESC")
    fun getReflectionsByPeriod(period: String): Flow<List<ReflectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reflections: List<ReflectionEntity>)

    @Query("DELETE FROM reflections WHERE period = :period")
    suspend fun deleteByPeriod(period: String)

    @Query("DELETE FROM reflections")
    suspend fun deleteAll()

    @Query("SELECT * FROM reflections ORDER BY periodStart DESC LIMIT 1")
    suspend fun getLatest(): ReflectionEntity?
}
