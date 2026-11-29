package com.rdagent.assistant.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_4_5: Migration = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `bulk_installment_run` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `year` INTEGER NOT NULL,
            `month` INTEGER NOT NULL,
            `createdAtEpochMillis` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS `index_bulk_installment_run_year_month`
            ON `bulk_installment_run` (`year`, `month`)
            """.trimIndent(),
        )
    }
}
