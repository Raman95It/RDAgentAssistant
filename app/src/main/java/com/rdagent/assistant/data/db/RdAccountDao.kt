package com.rdagent.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

data class RdAccountRow(
    val id: Long,
    val customerId: Long,
    val accountNumber: String,
    val installmentPaise: Long,
    val openingEpochDay: Long?,
    val maturityEpochDay: Long?,
    val interestRate: String?,
    val status: String,
    val customerName: String,
)

@Dao
interface RdAccountDao {
    @Query(
        """
        SELECT rd_account.id, rd_account.customerId, rd_account.accountNumber, rd_account.installmentPaise,
               rd_account.openingEpochDay, rd_account.maturityEpochDay, rd_account.interestRate,
               rd_account.status, customer.name AS customerName
        FROM rd_account
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE rd_account.id = :id
        """,
    )
    suspend fun findById(id: Long): RdAccountRow?

    @Query(
        """
        SELECT rd_account.id, rd_account.customerId, rd_account.accountNumber, rd_account.installmentPaise,
               rd_account.openingEpochDay, rd_account.maturityEpochDay, rd_account.interestRate,
               rd_account.status, customer.name AS customerName
        FROM rd_account
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE rd_account.accountNumber = :accountNumber
        LIMIT 1
        """,
    )
    suspend fun findByAccountNumber(accountNumber: String): RdAccountRow?

    @Insert
    suspend fun insert(entity: RdAccountEntity): Long

    @Update
    suspend fun update(entity: RdAccountEntity)

    @Query(
        """
        SELECT rd_account.id, rd_account.customerId, rd_account.accountNumber, rd_account.installmentPaise,
               rd_account.openingEpochDay, rd_account.maturityEpochDay, rd_account.interestRate,
               rd_account.status, customer.name AS customerName
        FROM rd_account
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE (
            trim(:query) = ''
            OR instr(lower(rd_account.accountNumber), lower(trim(:query))) > 0
            OR instr(lower(customer.name), lower(trim(:query))) > 0
        )
        AND (trim(:status) = '' OR rd_account.status = :status)
        ORDER BY rd_account.accountNumber COLLATE NOCASE
        """,
    )
    suspend fun search(query: String, status: String): List<RdAccountRow>

    @Query(
        """
        SELECT rd_account.id, rd_account.customerId, rd_account.accountNumber, rd_account.installmentPaise,
               rd_account.openingEpochDay, rd_account.maturityEpochDay, rd_account.interestRate,
               rd_account.status, customer.name AS customerName
        FROM rd_account
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE rd_account.customerId = :customerId
        ORDER BY rd_account.accountNumber COLLATE NOCASE
        """,
    )
    suspend fun listForCustomer(customerId: Long): List<RdAccountRow>
}
