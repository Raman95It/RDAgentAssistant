package com.rdagent.assistant.data.db

import android.app.Application
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.rdagent.assistant.data.account.RoomRdAccountRepository
import com.rdagent.assistant.data.installment.RoomBulkInstallmentRunRepository
import com.rdagent.assistant.data.installment.RoomInstallmentRepository
import com.rdagent.assistant.domain.installment.PlaceBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.PlaceBulkResult
import com.rdagent.assistant.domain.installment.PreviewBulkInstallmentRunUseCase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class BulkInstallmentRoomTest {
    private val context = RuntimeEnvironment.getApplication()

    @After
    fun tearDown() {
        context.deleteDatabase(DATABASE_NAME)
    }

    @Test
    fun placeSkipsOneAccountAndInsertsTheOther() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(customer(3, "Meena", "9811111111"))
            database.customerDao().insert(customer(4, "Arun", "9822222222"))
            database.rdAccountDao().insert(account(7, 3, "RD100", 1000, "ACTIVE"))
            database.rdAccountDao().insert(account(8, 4, "RD200", 15050, "ACTIVE"))
            database.rdAccountDao().insert(account(9, 3, "RD300", 1000, "MATURED"))
            val due = LocalDate.of(2026, 1, 15).toEpochDay()
            database.installmentDao().insert(
                InstallmentEntity(1, 7, 1, due, 100, "PENDING"),
            )
            database.installmentDao().insert(
                InstallmentEntity(2, 7, 2, due, 100, "PARTIALLY_PAID"),
            )
            val place = place(database)

            val saved = place(2026, 1) as PlaceBulkResult.Saved
            assertEquals(1, saved.installmentIds.size)
            val created = database.installmentDao().listForAccount(8).single()
            assertEquals(1, created.installmentNumber)
            assertEquals(15050L, created.amountPaise)
            assertEquals("PENDING", created.status)
            assertEquals(LocalDate.of(2026, 1, 31).toEpochDay(), created.dueEpochDay)
            assertEquals(listOf(1, 2), database.installmentDao().listForAccount(7).map { it.installmentNumber })
            assertTrue(database.installmentDao().listForAccount(9).isEmpty())
            assertFalse(RoomBulkInstallmentRunRepository::class.java.name.contains("http"))
        } finally {
            database.close()
        }
    }

    @Test
    fun aDuplicateMonthAndAnEmptySetWriteNothing() = runBlocking {
        val database = database()
        try {
            val place = place(database)
            assertTrue(place(2026, 4) is PlaceBulkResult.NothingToAdd)
            assertEquals(0, database.bulkInstallmentRunDao().find(2026, 4)?.id ?: 0L)
            assertTrue(database.installmentDao().listUpcoming(0).isEmpty())

            database.customerDao().insert(customer(3, "Meena", "9811111111"))
            database.rdAccountDao().insert(account(7, 3, "RD100", 1000, "ACTIVE"))
            assertTrue(place(2026, 4) is PlaceBulkResult.Saved)
            val stored = database.installmentDao().listForAccount(7).map { it.id }
            assertTrue(place(2026, 4) is PlaceBulkResult.AlreadyPlaced)
            assertEquals(stored, database.installmentDao().listForAccount(7).map { it.id })
            assertEquals(1, countRuns(database))
        } finally {
            database.close()
        }
    }

    @Test
    fun migrationFromVersion4AddsTheBulkTableAndLeavesInstallmentColumns() {
        context.deleteDatabase(DATABASE_NAME)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(DATABASE_NAME)
                .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        createVersion3(db)
                        MIGRATION_3_4.migrate(db)
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build(),
        )
        helper.writableDatabase.close()
        helper.close()

        val database = Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .allowMainThreadQueries()
            .build()
        try {
            val names = tableNames(database)
            assertTrue(names.contains("bulk_installment_run"))
            assertFalse(names.any { it.contains("remittance") })
            assertEquals(
                listOf("id", "accountId", "installmentNumber", "dueEpochDay", "amountPaise", "status"),
                installmentColumns(database),
            )
        } finally {
            database.close()
        }
    }

    private fun place(database: AppDatabase): PlaceBulkInstallmentRunUseCase {
        val accounts = RoomRdAccountRepository(database.rdAccountDao(), database.customerDao())
        val installments = RoomInstallmentRepository(database.installmentDao(), database.rdAccountDao())
        val runs = RoomBulkInstallmentRunRepository(database.bulkInstallmentRunDao())
        return PlaceBulkInstallmentRunUseCase(
            PreviewBulkInstallmentRunUseCase(accounts, installments, runs),
            runs,
        )
    }

    private fun database(): AppDatabase {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    private fun countRuns(database: AppDatabase): Int {
        val cursor = database.openHelper.readableDatabase.query("SELECT COUNT(*) FROM bulk_installment_run")
        return cursor.use {
            it.moveToFirst()
            it.getInt(0)
        }
    }

    private fun tableNames(database: AppDatabase): List<String> {
        val cursor = database.openHelper.readableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type = 'table'",
        )
        return cursor.use {
            val names = mutableListOf<String>()
            while (it.moveToNext()) {
                names += it.getString(0)
            }
            names
        }
    }

    private fun installmentColumns(database: AppDatabase): List<String> {
        val cursor = database.openHelper.readableDatabase.query("PRAGMA table_info(installment)")
        return cursor.use {
            val names = mutableListOf<String>()
            while (it.moveToNext()) {
                names += it.getString(1)
            }
            names
        }
    }

    private fun customer(id: Long, name: String, mobileNumber: String): CustomerEntity {
        return CustomerEntity(id, name, null, mobileNumber, null, null, true)
    }

    private fun account(
        id: Long,
        customerId: Long,
        accountNumber: String,
        paise: Long,
        status: String,
    ): RdAccountEntity {
        return RdAccountEntity(id, customerId, accountNumber, paise, null, null, null, status)
    }

    private companion object {
        const val DATABASE_NAME = "migrate-bulk.db"
    }
}

private fun createVersion3(db: SupportSQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS `foundation_marker` (
        `id` INTEGER NOT NULL,
        `openedAtEpochMillis` INTEGER NOT NULL,
        PRIMARY KEY(`id`)
        )
        """.trimIndent(),
    )
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS `customer` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `name` TEXT NOT NULL,
        `aliasName` TEXT,
        `mobileNumber` TEXT NOT NULL,
        `address` TEXT,
        `photoFileName` TEXT,
        `active` INTEGER NOT NULL
        )
        """.trimIndent(),
    )
    db.execSQL(
        "CREATE UNIQUE INDEX IF NOT EXISTS `index_customer_mobileNumber` ON `customer` (`mobileNumber`)",
    )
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
