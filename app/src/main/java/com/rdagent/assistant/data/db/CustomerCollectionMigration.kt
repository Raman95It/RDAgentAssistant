package com.rdagent.assistant.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

fun seedPaymentModes(db: SupportSQLiteDatabase) {
    db.execSQL(
        """
        INSERT INTO payment_mode (name, builtIn)
        SELECT 'Cash', 1 WHERE NOT EXISTS (SELECT 1 FROM payment_mode WHERE name = 'Cash')
        """.trimIndent(),
    )
    db.execSQL(
        """
        INSERT INTO payment_mode (name, builtIn)
        SELECT 'UPI', 1 WHERE NOT EXISTS (SELECT 1 FROM payment_mode WHERE name = 'UPI')
        """.trimIndent(),
    )
    db.execSQL(
        """
        INSERT INTO payment_mode (name, builtIn)
        SELECT 'Bank Transfer', 1 WHERE NOT EXISTS (SELECT 1 FROM payment_mode WHERE name = 'Bank Transfer')
        """.trimIndent(),
    )
}

val MIGRATION_5_6: Migration = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `payment_mode` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `name` TEXT NOT NULL,
            `builtIn` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_payment_mode_name` ON `payment_mode` (`name`)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `customer_collection` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `customerId` INTEGER NOT NULL,
            `collectedOnEpochDay` INTEGER NOT NULL,
            `modeId` INTEGER NOT NULL,
            `referenceNumber` TEXT,
            `createdAtEpochMillis` INTEGER NOT NULL,
            `reversedOnEpochDay` INTEGER,
            FOREIGN KEY(`customerId`) REFERENCES `customer`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
            FOREIGN KEY(`modeId`) REFERENCES `payment_mode`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_customer_collection_customerId` ON `customer_collection` (`customerId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_customer_collection_modeId` ON `customer_collection` (`modeId`)",
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_customer_collection_collectedOnEpochDay`
            ON `customer_collection` (`collectedOnEpochDay`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS `index_customer_collection_referenceNumber`
            ON `customer_collection` (`referenceNumber`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `customer_collection_allocation` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `collectionId` INTEGER NOT NULL,
            `installmentId` INTEGER NOT NULL,
            `amountPaise` INTEGER NOT NULL,
            `reversedOnEpochDay` INTEGER,
            FOREIGN KEY(`collectionId`) REFERENCES `customer_collection`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
            FOREIGN KEY(`installmentId`) REFERENCES `installment`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_customer_collection_allocation_collectionId`
            ON `customer_collection_allocation` (`collectionId`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_customer_collection_allocation_installmentId`
            ON `customer_collection_allocation` (`installmentId`)
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `customer_collection_audit` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `collectionId` INTEGER NOT NULL,
            `subjectType` TEXT NOT NULL,
            `subjectId` INTEGER NOT NULL,
            `changeType` TEXT NOT NULL,
            `previousAmountPaise` INTEGER NOT NULL,
            `newAmountPaise` INTEGER NOT NULL,
            `previousEpochDay` INTEGER NOT NULL,
            `newEpochDay` INTEGER NOT NULL,
            `previousModeId` INTEGER NOT NULL,
            `newModeId` INTEGER NOT NULL,
            `previousReference` TEXT,
            `newReference` TEXT,
            `changedAtEpochMillis` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_customer_collection_audit_collectionId`
            ON `customer_collection_audit` (`collectionId`)
            """.trimIndent(),
        )
        seedPaymentModes(db)
    }
}
