package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = FoundationSchema.INSTALLMENT_CORRECTION_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = InstallmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["installmentId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["installmentId"]),
    ],
)
data class InstallmentCorrectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val installmentId: Long,
    val changedAtEpochMillis: Long,
    val previousNumber: Int,
    val newNumber: Int,
    val previousDueEpochDay: Long,
    val newDueEpochDay: Long,
    val previousAmountPaise: Long,
    val newAmountPaise: Long,
)
