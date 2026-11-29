package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = FoundationSchema.RD_ACCOUNT_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["accountNumber"], unique = true),
        Index(value = ["customerId"]),
    ],
)
data class RdAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val accountNumber: String,
    val installmentPaise: Long,
    val openingEpochDay: Long?,
    val maturityEpochDay: Long?,
    val interestRate: String?,
    val status: String,
)
