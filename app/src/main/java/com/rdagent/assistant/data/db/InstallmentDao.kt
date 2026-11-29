package com.rdagent.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

data class InstallmentRow(
    val id: Long,
    val accountId: Long,
    val accountNumber: String,
    val customerName: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val status: String,
)

@Dao
interface InstallmentDao {
    @Query(
        """
        SELECT installment.id, installment.accountId, rd_account.accountNumber AS accountNumber,
               customer.name AS customerName, installment.installmentNumber, installment.dueEpochDay,
               installment.amountPaise, installment.status
        FROM installment
        INNER JOIN rd_account ON rd_account.id = installment.accountId
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE installment.id = :id
        """,
    )
    suspend fun findById(id: Long): InstallmentRow?

    @Query("SELECT * FROM installment WHERE id = :id")
    suspend fun findEntity(id: Long): InstallmentEntity?

    @Query(
        """
        SELECT installment.id, installment.accountId, rd_account.accountNumber AS accountNumber,
               customer.name AS customerName, installment.installmentNumber, installment.dueEpochDay,
               installment.amountPaise, installment.status
        FROM installment
        INNER JOIN rd_account ON rd_account.id = installment.accountId
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE installment.accountId = :accountId
        ORDER BY installment.installmentNumber
        """,
    )
    suspend fun listForAccount(accountId: Long): List<InstallmentRow>

    @Query(
        """
        SELECT installment.id, installment.accountId, rd_account.accountNumber AS accountNumber,
               customer.name AS customerName, installment.installmentNumber, installment.dueEpochDay,
               installment.amountPaise, installment.status
        FROM installment
        INNER JOIN rd_account ON rd_account.id = installment.accountId
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE installment.status = 'PENDING' AND installment.dueEpochDay >= :todayEpochDay
        ORDER BY installment.dueEpochDay, installment.installmentNumber
        """,
    )
    suspend fun listUpcoming(todayEpochDay: Long): List<InstallmentRow>

    @Query(
        """
        SELECT installment.id, installment.accountId, rd_account.accountNumber AS accountNumber,
               customer.name AS customerName, installment.installmentNumber, installment.dueEpochDay,
               installment.amountPaise, installment.status
        FROM installment
        INNER JOIN rd_account ON rd_account.id = installment.accountId
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE installment.status = 'PENDING' AND installment.dueEpochDay < :todayEpochDay
        ORDER BY installment.dueEpochDay, installment.installmentNumber
        """,
    )
    suspend fun listOverdue(todayEpochDay: Long): List<InstallmentRow>

    @Query(
        """
        SELECT installmentNumber FROM installment
        WHERE accountId = :accountId AND installmentNumber IN (:numbers)
        """,
    )
    suspend fun findNumbers(accountId: Long, numbers: List<Int>): List<Int>

    @Query("SELECT MAX(installmentNumber) FROM installment WHERE accountId = :accountId")
    suspend fun highestNumber(accountId: Long): Int?

    @Query(
        """
        SELECT * FROM installment_correction
        WHERE installmentId = :installmentId
        ORDER BY changedAtEpochMillis, id
        """,
    )
    suspend fun correctionsFor(installmentId: Long): List<InstallmentCorrectionEntity>

    @Insert
    suspend fun insert(entity: InstallmentEntity): Long

    @Insert
    suspend fun insertCorrection(entity: InstallmentCorrectionEntity): Long

    @Update
    suspend fun update(entity: InstallmentEntity)

    @Query("UPDATE installment SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Transaction
    suspend fun insertSeries(entities: List<InstallmentEntity>): List<Long> {
        if (entities.isEmpty()) {
            return emptyList()
        }
        val accountId = entities.first().accountId
        val numbers = entities.map { it.installmentNumber }
        if (findNumbers(accountId, numbers).isNotEmpty()) {
            error("Installment number already exists for account $accountId")
        }
        return entities.map { insert(it) }
    }

    @Transaction
    suspend fun correct(installment: InstallmentEntity, correction: InstallmentCorrectionEntity) {
        update(installment)
        insertCorrection(correction)
    }
}
