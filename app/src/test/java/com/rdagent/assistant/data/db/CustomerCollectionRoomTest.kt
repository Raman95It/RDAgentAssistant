package com.rdagent.assistant.data.db

import android.app.Application
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.rdagent.assistant.data.collection.RoomCustomerCollectionRepository
import com.rdagent.assistant.domain.collection.CollectionAllocationWrite
import com.rdagent.assistant.domain.collection.CollectionWrite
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
class CustomerCollectionRoomTest {
    private val context = RuntimeEnvironment.getApplication()

    @After
    fun tearDown() {
        context.deleteDatabase(DATABASE_NAME)
    }

    @Test
    fun partialPaymentAndTwoAllocationsSetStatusAndReverseToPending() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(CustomerEntity(3, "Meena", null, "9811111111", null, null, true))
            database.rdAccountDao().insert(RdAccountEntity(5, 3, "RD100", 15050, null, null, null, "ACTIVE"))
            val due = LocalDate.of(2026, 3, 31).toEpochDay()
            database.installmentDao().insert(InstallmentEntity(2, 5, 1, due, 15050, "PENDING"))
            database.installmentDao().insert(InstallmentEntity(3, 5, 2, due, 10000, "PENDING"))
            val repository = RoomCustomerCollectionRepository(database.customerCollectionDao())
            val cash = repository.modes().first { it.name == "Cash" }.id
            val partial = repository.record(
                CollectionWrite(3, due, cash, null, listOf(CollectionAllocationWrite(2, 4000)), 10L),
            )
            assertEquals("PARTIALLY_PAID", database.installmentDao().findEntity(2)!!.status)
            val both = repository.record(
                CollectionWrite(
                    3,
                    due,
                    cash,
                    "REF-1",
                    listOf(CollectionAllocationWrite(2, 11050), CollectionAllocationWrite(3, 10000)),
                    11L,
                ),
            )
            assertEquals("PAID", database.installmentDao().findEntity(2)!!.status)
            assertEquals("PAID", database.installmentDao().findEntity(3)!!.status)
            var failed = false
            try {
                database.customerCollectionDao().record(
                    CustomerCollectionEntity(customerId = 3, collectedOnEpochDay = due, modeId = cash, referenceNumber = null, createdAtEpochMillis = 12, reversedOnEpochDay = null),
                    listOf(CustomerCollectionAllocationEntity(collectionId = 0, installmentId = 2, amountPaise = 1, reversedOnEpochDay = null)),
                )
            } catch (_: IllegalStateException) {
                failed = true
            }
            assertTrue(failed)
            assertEquals(2, repository.history(3).size)
            repository.reverseCollection(both, due, 13L)
            assertEquals("PARTIALLY_PAID", database.installmentDao().findEntity(2)!!.status)
            repository.reverseCollection(partial, due, 14L)
            assertEquals("PENDING", database.installmentDao().findEntity(2)!!.status)
            assertEquals("PENDING", database.installmentDao().findEntity(3)!!.status)
            assertEquals(partial, repository.find(partial)!!.id)
            assertFalse(repository.javaClass.name.contains("http"))
        } finally {
            database.close()
        }
    }

    @Test
    fun laterReversalStaysCollectedOnTheOriginalDay() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(CustomerEntity(3, "Meena", null, "9811111111", null, null, true))
            database.customerDao().insert(CustomerEntity(4, "Ravi", null, "9822222222", null, null, true))
            database.rdAccountDao().insert(RdAccountEntity(5, 3, "RD100", 15050, null, null, null, "ACTIVE"))
            database.rdAccountDao().insert(RdAccountEntity(6, 4, "RD200", 15050, null, null, null, "ACTIVE"))
            val collectedOn = LocalDate.of(2026, 3, 10).toEpochDay()
            val reversedOn = LocalDate.of(2026, 3, 12).toEpochDay()
            database.installmentDao().insert(InstallmentEntity(2, 5, 1, collectedOn, 15050, "PENDING"))
            database.installmentDao().insert(InstallmentEntity(7, 6, 1, collectedOn, 15050, "PENDING"))
            val repository = RoomCustomerCollectionRepository(database.customerCollectionDao())
            val cash = repository.modes().first { it.name == "Cash" }.id
            val id = repository.record(
                CollectionWrite(3, collectedOn, cash, "REV-1", listOf(CollectionAllocationWrite(2, 4000)), 10L),
            )
            repository.record(
                CollectionWrite(4, collectedOn, cash, "OTHER", listOf(CollectionAllocationWrite(7, 1000)), 11L),
            )
            repository.reverseCollection(id, reversedOn, 20L)
            val originalDay = repository.summary(collectedOn)
            assertEquals(5000L, originalDay.collectedPaise)
            assertEquals(0L, originalDay.reversedPaise)
            val reversalDay = repository.summary(reversedOn)
            assertEquals(0L, reversalDay.collectedPaise)
            assertEquals(4000L, reversalDay.reversedPaise)
            val meena = repository.history(3)
            assertEquals(listOf(id), meena.map { it.id })
            assertEquals("REV-1", meena.single().referenceNumber)
            assertTrue(meena.none { it.customerId == 4L })
            assertEquals("OTHER", repository.history(4).single().referenceNumber)
            val outstanding = repository.outstanding().single { it.installmentId == 7L }
            assertEquals("Ravi", outstanding.customerName)
            assertEquals("RD200", outstanding.accountNumber)
            assertEquals(15050L, outstanding.amountPaise)
            assertEquals(1000L, outstanding.collectedPaise)
            assertEquals(14050L, outstanding.outstandingPaise)
            val restored = repository.outstanding().single { it.installmentId == 2L }
            assertEquals(0L, restored.collectedPaise)
            assertEquals(15050L, restored.outstandingPaise)
        } finally {
            database.close()
        }
    }

    @Test
    fun migrationFromVersion5AddsCollectionTablesAndSeedsModes() {
        context.deleteDatabase(DATABASE_NAME)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(DATABASE_NAME)
                .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        createVersion3(db)
                        MIGRATION_3_4.migrate(db)
                        MIGRATION_4_5.migrate(db)
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build(),
        )
        helper.writableDatabase.close()
        helper.close()

        val database = Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
            .addMigrations(MIGRATION_5_6, MIGRATION_6_7)
            .allowMainThreadQueries()
            .build()
        try {
            val names = tableNames(database)
            assertTrue(names.contains("payment_mode"))
            assertTrue(names.contains("customer_collection"))
            assertTrue(names.contains("customer_collection_allocation"))
            assertTrue(names.contains("customer_collection_audit"))
            assertFalse(names.any { it.contains("remittance") })
            val modes = database.openHelper.writableDatabase.query("SELECT name FROM payment_mode ORDER BY id")
            val stored = mutableListOf<String>()
            modes.use {
                while (it.moveToNext()) {
                    stored += it.getString(0)
                }
            }
            assertEquals(listOf("Cash", "UPI", "Bank Transfer"), stored)
        } finally {
            database.close()
        }
    }

    private fun database(): AppDatabase {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .addCallback(AppDatabase.seedModes)
            .allowMainThreadQueries()
            .build()
    }

    private fun tableNames(database: AppDatabase): List<String> {
        val cursor = database.openHelper.writableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name",
        )
        return cursor.use {
            val names = mutableListOf<String>()
            while (it.moveToNext()) {
                names += it.getString(0)
            }
            names
        }
    }

    private companion object {
        const val DATABASE_NAME = "migrate-collection.db"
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
