package com.rdagent.assistant.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `installment` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `accountId` INTEGER NOT NULL,
            `installmentNumber` INTEGER NOT NULL,
            `dueEpochDay` INTEGER NOT NULL,
            `amountPaise` INTEGER NOT NULL,
            `status` TEXT NOT NULL,
            FOREIGN KEY(`accountId`) REFERENCES `rd_account`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS `index_installment_accountId_installmentNumber`
            ON `installment` (`accountId`, `installmentNumber`)
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_installment_accountId` ON `installment` (`accountId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_installment_dueEpochDay` ON `installment` (`dueEpochDay`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `installment_correction` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `installmentId` INTEGER NOT NULL,
            `changedAtEpochMillis` INTEGER NOT NULL,
            `previousNumber` INTEGER NOT NULL,
            `newNumber` INTEGER NOT NULL,
            `previousDueEpochDay` INTEGER NOT NULL,
            `newDueEpochDay` INTEGER NOT NULL,
            `previousAmountPaise` INTEGER NOT NULL,
            `newAmountPaise` INTEGER NOT NULL,
            FOREIGN KEY(`installmentId`) REFERENCES `installment`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_installment_correction_installmentId`
            ON `installment_correction` (`installmentId`)
            """.trimIndent(),
        )
    }
}
