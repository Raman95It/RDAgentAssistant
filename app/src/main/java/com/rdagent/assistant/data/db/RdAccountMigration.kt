package com.rdagent.assistant.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `rd_account` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `customerId` INTEGER NOT NULL,
            `accountNumber` TEXT NOT NULL,
            `installmentPaise` INTEGER NOT NULL,
            `openingEpochDay` INTEGER,
            `maturityEpochDay` INTEGER,
            `interestRate` TEXT,
            `status` TEXT NOT NULL,
            FOREIGN KEY(`customerId`) REFERENCES `customer`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_rd_account_accountNumber` ON `rd_account` (`accountNumber`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_rd_account_customerId` ON `rd_account` (`customerId`)",
        )
    }
}
