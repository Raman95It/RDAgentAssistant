package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = FoundationSchema.MARKER_TABLE)
data class FoundationMarker(
    @PrimaryKey val id: Int = 1,
    val openedAtEpochMillis: Long,
)
