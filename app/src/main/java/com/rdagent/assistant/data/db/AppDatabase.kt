package com.rdagent.assistant.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FoundationMarker::class,
        CustomerEntity::class,
        RdAccountEntity::class,
        InstallmentEntity::class,
        InstallmentCorrectionEntity::class,
        BulkInstallmentRunEntity::class,
        PaymentModeEntity::class,
        CustomerCollectionEntity::class,
        CustomerCollectionAllocationEntity::class,
        CustomerCollectionAuditEntity::class,
        AgentFundingEntity::class,
        AgentFundingAllocationEntity::class,
        AgentRecoveryEntity::class,
        AgentRecoveryAllocationEntity::class,
        AgentFundAuditEntity::class,
    ],
    version = 7,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun foundationMarkerDao(): FoundationMarkerDao

    abstract fun customerDao(): CustomerDao

    abstract fun rdAccountDao(): RdAccountDao

    abstract fun installmentDao(): InstallmentDao

    abstract fun bulkInstallmentRunDao(): BulkInstallmentRunDao

    abstract fun customerCollectionDao(): CustomerCollectionDao

    abstract fun agentFundDao(): AgentFundDao

    companion object {
        val seedModes: RoomDatabase.Callback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                seedPaymentModes(db)
            }
        }
    }
}
