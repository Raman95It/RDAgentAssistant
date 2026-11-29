package com.rdagent.assistant.data.db

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.rdagent.assistant.data.account.RoomRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.RdAccountWrite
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class RdAccountRoomTest {
    private val context = RuntimeEnvironment.getApplication()

    @After
    fun tearDown() {
        context.deleteDatabase(MIGRATION_NAME)
    }

    @Test
    fun searchMatchesAccountNumberCustomerNameNobodyAndClosed() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val customers = database.customerDao()
            customers.insert(customer(id = 3, name = "Meena", mobileNumber = "9811111111"))
            customers.insert(customer(id = 4, name = "Arun", mobileNumber = "9822222222"))
            val accounts = database.rdAccountDao()
            accounts.insert(account(id = 1, customerId = 3, accountNumber = "RD100"))
            accounts.insert(account(id = 2, customerId = 4, accountNumber = "RD200", status = "CLOSED"))

            assertEquals(listOf(1L), accounts.search("rd100", "").map { it.id })
            assertEquals(listOf(1L), accounts.search("meena", "").map { it.id })
            assertTrue(accounts.search("nobody", "").isEmpty())
            val closed = accounts.search("RD200", "").single()
            assertEquals("CLOSED", closed.status)
        } finally {
            database.close()
        }
    }

    @Test
    fun saveForAnUnknownCustomerFailsOnTheDevice() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = RoomRdAccountRepository(database.rdAccountDao(), database.customerDao())
            var failed = false
            try {
                repository.save(
                    RdAccountWrite(
                        id = null,
                        customerId = 50,
                        accountNumber = "RD50",
                        installmentPaise = 100,
                        openingEpochDay = null,
                        maturityEpochDay = null,
                        interestRate = null,
                        status = RdAccountStatus.Active,
                    ),
                )
            } catch (error: IllegalStateException) {
                failed = true
                assertTrue(error.message.orEmpty().contains("50"))
            }
            assertTrue(failed)

            var foreignKeyRejected = false
            try {
                database.rdAccountDao().insert(account(id = 9, customerId = 50, accountNumber = "RD50"))
            } catch (error: SQLiteConstraintException) {
                foreignKeyRejected = true
            }
            assertTrue(foreignKeyRejected)
        } finally {
            database.close()
        }
    }

    @Test
    fun migrationFromVersion2AddsRdAccountAndNoSchedule() {
        context.deleteDatabase(MIGRATION_NAME)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(MIGRATION_NAME)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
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
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build(),
        )
        helper.writableDatabase.close()
        helper.close()

        val database = Room.databaseBuilder(context, AppDatabase::class.java, MIGRATION_NAME)
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .allowMainThreadQueries()
            .build()
        try {
            val names = tableNames(database)
            assertTrue(names.contains("rd_account"))
            assertFalse(names.any { it.contains("remittance") })
        } finally {
            database.close()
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

    private fun customer(id: Long, name: String, mobileNumber: String): CustomerEntity {
        return CustomerEntity(
            id = id,
            name = name,
            aliasName = null,
            mobileNumber = mobileNumber,
            address = null,
            photoFileName = null,
            active = true,
        )
    }

    private fun account(
        id: Long,
        customerId: Long,
        accountNumber: String,
        status: String = "ACTIVE",
    ): RdAccountEntity {
        return RdAccountEntity(
            id = id,
            customerId = customerId,
            accountNumber = accountNumber,
            installmentPaise = 100,
            openingEpochDay = null,
            maturityEpochDay = null,
            interestRate = null,
            status = status,
        )
    }

    private companion object {
        const val MIGRATION_NAME = "migrate-rd.db"
    }
}
