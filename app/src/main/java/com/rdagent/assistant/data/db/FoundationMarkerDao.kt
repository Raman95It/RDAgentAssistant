package com.rdagent.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FoundationMarkerDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(marker: FoundationMarker)

    @Query("SELECT COUNT(*) FROM foundation_marker")
    suspend fun count(): Int

    suspend fun ensureOpened(openedAtEpochMillis: Long) {
        if (count() == 0) {
            insert(FoundationMarker(openedAtEpochMillis = openedAtEpochMillis))
        }
    }
}
