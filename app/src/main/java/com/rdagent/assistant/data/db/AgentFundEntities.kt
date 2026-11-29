package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = FoundationSchema.AGENT_FUNDING_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["fundedOnEpochDay"]),
    ],
)
data class AgentFundingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val fundedOnEpochDay: Long,
    val createdAtEpochMillis: Long,
    val reversedOnEpochDay: Long?,
)

@Entity(
    tableName = FoundationSchema.AGENT_FUNDING_ALLOCATION_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = AgentFundingEntity::class,
            parentColumns = ["id"],
            childColumns = ["fundingId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = InstallmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["installmentId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["fundingId"]),
        Index(value = ["installmentId"]),
    ],
)
data class AgentFundingAllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fundingId: Long,
    val installmentId: Long,
    val amountPaise: Long,
    val reversedOnEpochDay: Long?,
)

@Entity(
    tableName = FoundationSchema.AGENT_RECOVERY_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["recoveredOnEpochDay"]),
    ],
)
data class AgentRecoveryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val recoveredOnEpochDay: Long,
    val createdAtEpochMillis: Long,
    val reversedOnEpochDay: Long?,
)

@Entity(
    tableName = FoundationSchema.AGENT_RECOVERY_ALLOCATION_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = AgentRecoveryEntity::class,
            parentColumns = ["id"],
            childColumns = ["recoveryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = AgentFundingAllocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["fundingAllocationId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["recoveryId"]),
        Index(value = ["fundingAllocationId"]),
    ],
)
data class AgentRecoveryAllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recoveryId: Long,
    val fundingAllocationId: Long,
    val amountPaise: Long,
    val reversedOnEpochDay: Long?,
)

@Entity(
    tableName = FoundationSchema.AGENT_FUND_AUDIT_TABLE,
    indices = [Index(value = ["subjectId"])],
)
data class AgentFundAuditEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectType: String,
    val subjectId: Long,
    val changeType: String,
    val previousAmountPaise: Long,
    val newAmountPaise: Long,
    val previousEpochDay: Long,
    val newEpochDay: Long,
    val changedAtEpochMillis: Long,
)
