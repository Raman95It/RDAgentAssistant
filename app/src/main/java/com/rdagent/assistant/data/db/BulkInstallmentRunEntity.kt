package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = FoundationSchema.BULK_INSTALLMENT_RUN_TABLE,
    indices = [
        Index(value = ["year", "month"], unique = true),
    ],
)
data class BulkInstallmentRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val year: Int,
    val month: Int,
    val createdAtEpochMillis: Long,
)
