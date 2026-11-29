package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = FoundationSchema.PAYMENT_MODE_TABLE,
    indices = [Index(value = ["name"], unique = true)],
)
data class PaymentModeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val builtIn: Boolean,
)

@Entity(
    tableName = FoundationSchema.CUSTOMER_COLLECTION_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = PaymentModeEntity::class,
            parentColumns = ["id"],
            childColumns = ["modeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["modeId"]),
        Index(value = ["collectedOnEpochDay"]),
        Index(value = ["referenceNumber"], unique = true),
    ],
)
data class CustomerCollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val collectedOnEpochDay: Long,
    val modeId: Long,
    val referenceNumber: String?,
    val createdAtEpochMillis: Long,
    val reversedOnEpochDay: Long?,
)

@Entity(
    tableName = FoundationSchema.CUSTOMER_COLLECTION_ALLOCATION_TABLE,
    foreignKeys = [
        ForeignKey(
            entity = CustomerCollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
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
        Index(value = ["collectionId"]),
        Index(value = ["installmentId"]),
    ],
)
data class CustomerCollectionAllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val collectionId: Long,
    val installmentId: Long,
    val amountPaise: Long,
    val reversedOnEpochDay: Long?,
)

@Entity(
    tableName = FoundationSchema.CUSTOMER_COLLECTION_AUDIT_TABLE,
    indices = [Index(value = ["collectionId"])],
)
data class CustomerCollectionAuditEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val collectionId: Long,
    val subjectType: String,
    val subjectId: Long,
    val changeType: String,
    val previousAmountPaise: Long,
    val newAmountPaise: Long,
    val previousEpochDay: Long,
    val newEpochDay: Long,
    val previousModeId: Long,
    val newModeId: Long,
    val previousReference: String?,
    val newReference: String?,
    val changedAtEpochMillis: Long,
)
