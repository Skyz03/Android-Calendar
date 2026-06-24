package com.sky.calendarreflect.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sky.calendarreflect.data.local.dao.EventDao
import com.sky.calendarreflect.data.local.dao.ReflectionDao
import com.sky.calendarreflect.data.local.entities.EventEntity
import com.sky.calendarreflect.data.local.entities.ReflectionEntity

@Database(
    entities = [ReflectionEntity::class, EventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reflectionDao(): ReflectionDao
    abstract fun eventDao(): EventDao
}
