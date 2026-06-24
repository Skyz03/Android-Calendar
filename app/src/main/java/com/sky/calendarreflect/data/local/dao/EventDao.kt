package com.sky.calendarreflect.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sky.calendarreflect.data.local.entities.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY startAt DESC")
    fun getAllEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<EventEntity>)

    @Query("DELETE FROM events")
    suspend fun deleteAll()

    @Query("SELECT * FROM events WHERE startAt >= :from AND startAt < :to AND isAllDay = 0 ORDER BY startAt ASC")
    suspend fun getEventsBetween(from: Long, to: Long): List<EventEntity>

    @Query("SELECT COUNT(*) FROM events")
    suspend fun getCount(): Int
}
