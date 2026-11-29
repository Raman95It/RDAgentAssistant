package com.rdagent.assistant.data.db

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.rdagent.assistant.data.account.RoomRdAccountRepository
import com.rdagent.assistant.data.installment.RoomInstallmentRepository
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.RdAccountWrite
import com.rdagent.assistant.domain.installment.InstallmentCorrectionWrite
import com.rdagent.assistant.domain.installment.InstallmentStatus
import com.rdagent.assistant.domain.installment.InstallmentWrite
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
class InstallmentRoomTest {
    private val context = RuntimeEnvironment.getApplication()
    private val today = LocalDate.of(2025, 6, 15).toEpochDay()

    @After
    fun tearDown() {
        context.deleteDatabase(MIGRATION_NAME)
    }

    @Test
    fun listsUpcomingOverdueAndOneAccountForAFixedToday() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(customer(id = 3, name = "Meena", mobileNumber = "9811111111"))
            database.customerDao().insert(customer(id = 4, name = "Arun", mobileNumber = "9822222222"))
            database.rdAccountDao().insert(account(id = 7, customerId = 3, accountNumber = "RD100"))
            database.rdAccountDao().insert(account(id = 8, customerId = 4, accountNumber = "RD200"))
            val installments = database.installmentDao()
            installments.insert(installment(id = 1, accountId = 7, number = 2, dueEpochDay = today))
            installments.insert(installment(id = 2, accountId = 7, number = 1, dueEpochDay = today - 1))
            installments.insert(installment(id = 3, accountId = 7, number = 3, dueEpochDay = today, status = "PARTIALLY_PAID"))
            installments.insert(installment(id = 4, accountId = 7, number = 4, dueEpochDay = today - 1, status = "PAID"))
            installments.insert(installment(id = 5, accountId = 8, number = 1, dueEpochDay = today - 1))

            assertEquals(listOf(1L), installments.listUpcoming(today).map { it.id })
            assertEquals(setOf(2L, 5L), installments.listOverdue(today).map { it.id }.toSet())
            assertEquals("PENDING", installments.findEntity(2)?.status)
            assertEquals(listOf(1, 2, 3, 4), installments.listForAccount(7).map { it.installmentNumber })
            assertTrue(installments.listForAccount(7).none { it.accountId != 7L })
        } finally {
            database.close()
        }
    }

    @Test
    fun saveForAnUnknownAccountFailsAndADuplicateWritesNothing() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(customer(id = 3, name = "Meena", mobileNumber = "9811111111"))
            database.rdAccountDao().insert(account(id = 7, customerId = 3, accountNumber = "RD100"))
            val repository = RoomInstallmentRepository(database.installmentDao(), database.rdAccountDao())
            repository.insertSeries(listOf(write(accountId = 7, number = 1)))

            var unknownFailed = false
            try {
                repository.insertSeries(listOf(write(accountId = 50, number = 1)))
            } catch (error: IllegalStateException) {
                unknownFailed = true
                assertTrue(error.message.orEmpty().contains("50"))
            }
            assertTrue(unknownFailed)

            var duplicateFailed = false
            try {
                repository.insertSeries(listOf(write(accountId = 7, number = 1), write(accountId = 7, number = 2)))
            } catch (error: IllegalStateException) {
                duplicateFailed = true
            }
            assertTrue(duplicateFailed)
            assertEquals(listOf(1), database.installmentDao().listForAccount(7).map { it.installmentNumber })

            var foreignKeyRejected = false
            try {
                database.installmentDao().insert(installment(id = 9, accountId = 50, number = 9))
            } catch (error: SQLiteConstraintException) {
                foreignKeyRejected = true
            }
            assertTrue(foreignKeyRejected)
        } finally {
            database.close()
        }
    }

    @Test
    fun correctionUpdatesTheInstallmentAndInsertsOneAuditRow() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(customer(id = 3, name = "Meena", mobileNumber = "9811111111"))
            database.rdAccountDao().insert(account(id = 7, customerId = 3, accountNumber = "RD100"))
            database.installmentDao().insert(installment(id = 4, accountId = 7, number = 1, amountPaise = 100))
            val repository = RoomInstallmentRepository(database.installmentDao(), database.rdAccountDao())

            val id = repository.correct(
                InstallmentCorrectionWrite(
                    installmentId = 4,
                    installmentNumber = 1,
                    dueEpochDay = today,
                    amountPaise = 2000,
                    changedAtEpochMillis = 1_700_000_000_000,
                ),
            )

            assertEquals(4L, id)
            val stored = database.installmentDao().findEntity(4)
            assertEquals(2000L, stored?.amountPaise)
            assertEquals("PENDING", stored?.status)
            assertEquals(7L, stored?.accountId)
            val audit = database.installmentDao().correctionsFor(4).single()
            assertEquals(100L, audit.previousAmountPaise)
            assertEquals(2000L, audit.newAmountPaise)
            assertEquals(1_700_000_000_000, audit.changedAtEpochMillis)
        } finally {
            database.close()
        }
    }

    @Test
    fun savingAnAccountDoesNotCreateInstallments() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(customer(id = 3, name = "Meena", mobileNumber = "9811111111"))
            val accounts = RoomRdAccountRepository(database.rdAccountDao(), database.customerDao())
            accounts.save(
                RdAccountWrite(
                    id = null,
                    customerId = 3,
                    accountNumber = "RD1",
                    installmentPaise = 1000,
                    openingEpochDay = null,
                    maturityEpochDay = null,
                    interestRate = null,
                    status = RdAccountStatus.Active,
                ),
            )
            assertTrue(database.installmentDao().listUpcoming(today).isEmpty())
            assertTrue(database.installmentDao().listForAccount(1).isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun migrationFromVersion3AddsInstallmentTablesAndNoCollection() {
        context.deleteDatabase(MIGRATION_NAME)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(MIGRATION_NAME)
                .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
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

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build(),
        )
        helper.writableDatabase.close()
        helper.close()

        val database = Room.databaseBuilder(context, AppDatabase::class.java, MIGRATION_NAME)
            .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .allowMainThreadQueries()
            .build()
        try {
            val names = tableNames(database)
            assertTrue(names.contains("installment"))
            assertTrue(names.contains("installment_correction"))
            assertFalse(names.any { it.contains("remittance") })
        } finally {
            database.close()
        }
    }

    private fun database(): AppDatabase {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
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

    private fun customer(id: Long, name: String, mobileNumber: String): CustomerEntity {
        return CustomerEntity(id, name, null, mobileNumber, null, null, true)
    }

    private fun account(id: Long, customerId: Long, accountNumber: String): RdAccountEntity {
        return RdAccountEntity(
            id = id,
            customerId = customerId,
            accountNumber = accountNumber,
            installmentPaise = 1000,
            openingEpochDay = null,
            maturityEpochDay = null,
            interestRate = null,
            status = "ACTIVE",
        )
    }

    private fun installment(
        id: Long,
        accountId: Long,
        number: Int,
        dueEpochDay: Long = today,
        amountPaise: Long = 100,
        status: String = "PENDING",
    ): InstallmentEntity {
        return InstallmentEntity(id, accountId, number, dueEpochDay, amountPaise, status)
    }

    private fun write(accountId: Long, number: Int): InstallmentWrite {
        return InstallmentWrite(
            accountId = accountId,
            installmentNumber = number,
            dueEpochDay = today,
            amountPaise = 100,
            status = InstallmentStatus.Pending,
        )
    }

    private companion object {
        const val MIGRATION_NAME = "migrate-installment.db"
    }
}
