package com.rdagent.assistant.data.db

import android.app.Application
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.rdagent.assistant.data.fund.RoomAgentFundRepository
import com.rdagent.assistant.domain.fund.FundingAllocationWrite
import com.rdagent.assistant.domain.fund.FundingWrite
import com.rdagent.assistant.domain.fund.RecoveryAllocationWrite
import com.rdagent.assistant.domain.fund.RecoveryWrite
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
class AgentFundRoomTest {
    private val context = RuntimeEnvironment.getApplication()

    @After
    fun tearDown() {
        context.deleteDatabase(DATABASE_NAME)
    }

    @Test
    fun partialRecoveryAndTwoAllocationsStayPending() = runBlocking {
        val database = database()
        try {
            database.customerDao().insert(CustomerEntity(3, "Meena", null, "9811111111", null, null, true))
            database.rdAccountDao().insert(RdAccountEntity(5, 3, "RD100", 15050, null, null, null, "ACTIVE"))
            val due = LocalDate.of(2026, 3, 10).toEpochDay()
            database.installmentDao().insert(InstallmentEntity(2, 5, 1, due, 15050, "PENDING"))
            database.installmentDao().insert(InstallmentEntity(3, 5, 2, due, 10000, "PENDING"))
            val repository = RoomAgentFundRepository(database.agentFundDao())
            val funding = repository.recordFunding(
                FundingWrite(3, due, listOf(FundingAllocationWrite(2, 10000), FundingAllocationWrite(3, 5000)), 10L),
            )
            assertEquals("PENDING", database.installmentDao().findEntity(2)!!.status)
            val stored = repository.findFunding(funding)!!
            val first = stored.allocations.first { it.installmentId == 2L }
            val second = stored.allocations.first { it.installmentId == 3L }
            repository.recordRecovery(
                RecoveryWrite(3, due, listOf(RecoveryAllocationWrite(first.id, 4000)), 11L),
            )
            val both = repository.recordRecovery(
                RecoveryWrite(
                    3,
                    due,
                    listOf(RecoveryAllocationWrite(first.id, 1000), RecoveryAllocationWrite(second.id, 2000)),
                    12L,
                ),
            )
            assertEquals(2, repository.findRecovery(both)!!.allocations.size)
            assertEquals("PENDING", database.installmentDao().findEntity(2)!!.status)
            assertEquals("PENDING", database.installmentDao().findEntity(3)!!.status)
            var failed = false
            try {
                database.agentFundDao().recordRecovery(
                    AgentRecoveryEntity(customerId = 3, recoveredOnEpochDay = due, createdAtEpochMillis = 13, reversedOnEpochDay = null),
                    listOf(
                        AgentRecoveryAllocationEntity(
                            recoveryId = 0,
                            fundingAllocationId = first.id,
                            amountPaise = 9000,
                            reversedOnEpochDay = null,
                        ),
                    ),
                )
            } catch (_: IllegalStateException) {
                failed = true
            }
            assertTrue(failed)
            assertEquals(2, repository.recoveries(3).size)
            var refused = false
            try {
                repository.reverseFunding(funding, LocalDate.of(2026, 3, 12).toEpochDay(), 14L)
            } catch (_: IllegalStateException) {
                refused = true
            }
            assertTrue(refused)
            assertEquals(funding, repository.findFunding(funding)!!.id)
            assertFalse(repository.javaClass.name.contains("http"))
        } finally {
            database.close()
        }
    }

    @Test
    fun migrationFromVersion6AddsFundingTables() {
        context.deleteDatabase(DATABASE_NAME)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(DATABASE_NAME)
                .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        createVersion3(db)
                        MIGRATION_3_4.migrate(db)
                        MIGRATION_4_5.migrate(db)
                        MIGRATION_5_6.migrate(db)
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build(),
        )
        helper.writableDatabase.close()
        helper.close()

        val database = Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
            .addMigrations(MIGRATION_6_7)
            .allowMainThreadQueries()
            .build()
        try {
            val names = tableNames(database)
            assertTrue(names.contains("customer_collection"))
            assertTrue(names.contains("agent_funding"))
            assertTrue(names.contains("agent_funding_allocation"))
            assertTrue(names.contains("agent_recovery"))
            assertTrue(names.contains("agent_recovery_allocation"))
            assertTrue(names.contains("agent_fund_audit"))
            assertFalse(names.any { it.contains("remittance") })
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
        const val DATABASE_NAME = "migrate-agent-fund.db"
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
