package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = FoundationSchema.INSTALLMENT_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = RdAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["accountId", "installmentNumber"], unique = true),
        Index(value = ["accountId"]),
        Index(value = ["dueEpochDay"]),
    ],
)
data class InstallmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val status: String,
)
