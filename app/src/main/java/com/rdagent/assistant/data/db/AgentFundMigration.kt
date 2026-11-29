package com.rdagent.assistant.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_6_7: Migration = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `agent_funding` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `customerId` INTEGER NOT NULL,
            `fundedOnEpochDay` INTEGER NOT NULL,
            `createdAtEpochMillis` INTEGER NOT NULL,
            `reversedOnEpochDay` INTEGER,
            FOREIGN KEY(`customerId`) REFERENCES `customer`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_agent_funding_customerId` ON `agent_funding` (`customerId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_agent_funding_fundedOnEpochDay` ON `agent_funding` (`fundedOnEpochDay`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `agent_funding_allocation` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `fundingId` INTEGER NOT NULL,
            `installmentId` INTEGER NOT NULL,
            `amountPaise` INTEGER NOT NULL,
            `reversedOnEpochDay` INTEGER,
            FOREIGN KEY(`fundingId`) REFERENCES `agent_funding`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
            FOREIGN KEY(`installmentId`) REFERENCES `installment`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_agent_funding_allocation_fundingId`
            ON `agent_funding_allocation` (`fundingId`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_agent_funding_allocation_installmentId`
            ON `agent_funding_allocation` (`installmentId`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `agent_recovery` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `customerId` INTEGER NOT NULL,
            `recoveredOnEpochDay` INTEGER NOT NULL,
            `createdAtEpochMillis` INTEGER NOT NULL,
            `reversedOnEpochDay` INTEGER,
            FOREIGN KEY(`customerId`) REFERENCES `customer`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_agent_recovery_customerId` ON `agent_recovery` (`customerId`)",
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_agent_recovery_recoveredOnEpochDay`
            ON `agent_recovery` (`recoveredOnEpochDay`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `agent_recovery_allocation` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `recoveryId` INTEGER NOT NULL,
            `fundingAllocationId` INTEGER NOT NULL,
            `amountPaise` INTEGER NOT NULL,
            `reversedOnEpochDay` INTEGER,
            FOREIGN KEY(`recoveryId`) REFERENCES `agent_recovery`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
            FOREIGN KEY(`fundingAllocationId`) REFERENCES `agent_funding_allocation`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_agent_recovery_allocation_recoveryId`
            ON `agent_recovery_allocation` (`recoveryId`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_agent_recovery_allocation_fundingAllocationId`
            ON `agent_recovery_allocation` (`fundingAllocationId`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `agent_fund_audit` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `subjectType` TEXT NOT NULL,
            `subjectId` INTEGER NOT NULL,
            `changeType` TEXT NOT NULL,
            `previousAmountPaise` INTEGER NOT NULL,
            `newAmountPaise` INTEGER NOT NULL,
            `previousEpochDay` INTEGER NOT NULL,
            `newEpochDay` INTEGER NOT NULL,
            `changedAtEpochMillis` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_agent_fund_audit_subjectId` ON `agent_fund_audit` (`subjectId`)",
        )
    }
}
