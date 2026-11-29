package com.rdagent.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface BulkInstallmentRunDao {
    @Query("SELECT * FROM bulk_installment_run WHERE year = :year AND month = :month")
    suspend fun find(year: Int, month: Int): BulkInstallmentRunEntity?

    @Query(
        """
        SELECT id FROM installment
        WHERE accountId = :accountId AND dueEpochDay BETWEEN :firstDay AND :lastDay
        LIMIT 1
        """,
    )
    suspend fun dueInMonth(accountId: Long, firstDay: Long, lastDay: Long): Long?

    @Insert
    suspend fun insertRun(entity: BulkInstallmentRunEntity): Long

    @Insert
    suspend fun insertInstallment(entity: InstallmentEntity): Long

    @Transaction
    suspend fun place(
        year: Int,
        month: Int,
        firstDay: Long,
        lastDay: Long,
        createdAtEpochMillis: Long,
        installments: List<InstallmentEntity>,
    ): List<Long> {
        if (find(year, month) != null) {
            error("Bulk run $year-$month already exists")
        }
        installments.forEach { installment ->
            if (dueInMonth(installment.accountId, firstDay, lastDay) != null) {
                error("Account ${installment.accountId} already has an installment due in $year-$month")
            }
        }
        val ids = installments.map { insertInstallment(it) }
        insertRun(
            BulkInstallmentRunEntity(
                year = year,
                month = month,
                createdAtEpochMillis = createdAtEpochMillis,
            ),
        )
        return ids
    }
}
