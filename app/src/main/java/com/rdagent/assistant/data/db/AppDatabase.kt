package com.rdagent.assistant.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FoundationMarker::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun foundationMarkerDao(): FoundationMarkerDao
}
