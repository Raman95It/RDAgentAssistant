package com.rdagent.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

data class CollectionInstallmentRow(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
)

@Dao
interface CustomerCollectionDao {
    @Query("SELECT * FROM payment_mode ORDER BY id")
    suspend fun modes(): List<PaymentModeEntity>

    @Query("SELECT * FROM payment_mode WHERE id = :id")
    suspend fun findMode(id: Long): PaymentModeEntity?

    @Query("SELECT id FROM payment_mode WHERE lower(trim(name)) = lower(trim(:name)) LIMIT 1")
    suspend fun findModeByName(name: String): Long?

    @Insert
    suspend fun insertMode(entity: PaymentModeEntity): Long

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0) FROM customer_collection_allocation
        WHERE installmentId = :installmentId AND reversedOnEpochDay IS NULL
        """,
    )
    suspend fun netCollected(installmentId: Long): Long

    @Query(
        """
        SELECT id FROM customer_collection
        WHERE referenceNumber = :reference AND id != :excludingCollectionId
        LIMIT 1
        """,
    )
    suspend fun findReference(reference: String, excludingCollectionId: Long): Long?

    @Insert
    suspend fun insertCollection(entity: CustomerCollectionEntity): Long

    @Insert
    suspend fun insertAllocation(entity: CustomerCollectionAllocationEntity): Long

    @Insert
    suspend fun insertAudit(entity: CustomerCollectionAuditEntity): Long

    @Update
    suspend fun updateCollection(entity: CustomerCollectionEntity)

    @Update
    suspend fun updateAllocation(entity: CustomerCollectionAllocationEntity)

    @Query("SELECT * FROM customer_collection WHERE id = :id")
    suspend fun findCollection(id: Long): CustomerCollectionEntity?

    @Query("SELECT * FROM customer_collection_allocation WHERE collectionId = :collectionId ORDER BY id")
    suspend fun allocationsFor(collectionId: Long): List<CustomerCollectionAllocationEntity>

    @Query("SELECT * FROM customer_collection_allocation WHERE id = :id")
    suspend fun findAllocation(id: Long): CustomerCollectionAllocationEntity?

    @Query("SELECT * FROM customer_collection_audit WHERE collectionId = :collectionId ORDER BY id")
    suspend fun audits(collectionId: Long): List<CustomerCollectionAuditEntity>

    @Query("SELECT * FROM customer_collection WHERE customerId = :customerId ORDER BY collectedOnEpochDay, id")
    suspend fun collectionsForCustomer(customerId: Long): List<CustomerCollectionEntity>

    @Query("SELECT * FROM installment WHERE id = :id")
    suspend fun findInstallment(id: Long): InstallmentEntity?

    @Query("UPDATE installment SET status = :status WHERE id = :id")
    suspend fun updateInstallmentStatus(id: Long, status: String)

    @Query(
        """
        SELECT installment.id AS id, rd_account.customerId AS customerId, customer.name AS customerName,
               rd_account.accountNumber AS accountNumber, installment.installmentNumber AS installmentNumber,
               installment.dueEpochDay AS dueEpochDay, installment.amountPaise AS amountPaise
        FROM installment
        INNER JOIN rd_account ON rd_account.id = installment.accountId
        INNER JOIN customer ON customer.id = rd_account.customerId
        ORDER BY customer.name, rd_account.accountNumber, installment.installmentNumber
        """,
    )
    suspend fun installmentRows(): List<CollectionInstallmentRow>

    @Query(
        """
        SELECT installment.id AS id, rd_account.customerId AS customerId, customer.name AS customerName,
               rd_account.accountNumber AS accountNumber, installment.installmentNumber AS installmentNumber,
               installment.dueEpochDay AS dueEpochDay, installment.amountPaise AS amountPaise
        FROM installment
        INNER JOIN rd_account ON rd_account.id = installment.accountId
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE installment.id = :id
        """,
    )
    suspend fun installmentRow(id: Long): CollectionInstallmentRow?

    @Query(
        """
        SELECT COALESCE(SUM(customer_collection_allocation.amountPaise), 0)
        FROM customer_collection_allocation
        INNER JOIN customer_collection
            ON customer_collection.id = customer_collection_allocation.collectionId
        WHERE customer_collection.collectedOnEpochDay = :epochDay
            AND (
                customer_collection_allocation.reversedOnEpochDay IS NULL
                OR customer_collection_allocation.reversedOnEpochDay != :epochDay
            )
        """,
    )
    suspend fun collectedOn(epochDay: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0) FROM customer_collection_allocation
        WHERE reversedOnEpochDay = :epochDay
        """,
    )
    suspend fun reversedOn(epochDay: Long): Long

    @Transaction
    suspend fun record(
        collection: CustomerCollectionEntity,
        allocations: List<CustomerCollectionAllocationEntity>,
    ): Long {
        allocations.forEach { allocation ->
            val installment = findInstallment(allocation.installmentId)
                ?: error("Installment ${allocation.installmentId} was not found")
            val outstanding = installment.amountPaise - netCollected(installment.id)
            if (allocation.amountPaise > outstanding) {
                error("Allocation exceeds the outstanding amount")
            }
        }
        val id = insertCollection(collection)
        allocations.forEach { insertAllocation(it.copy(collectionId = id)) }
        allocations.map { it.installmentId }.distinct().forEach { refreshStatus(it) }
        return id
    }

    @Transaction
    suspend fun correct(
        collection: CustomerCollectionEntity,
        allocations: List<CustomerCollectionAllocationEntity>,
        audit: CustomerCollectionAuditEntity,
    ) {
        updateCollection(collection)
        allocations.forEach { allocation ->
            val installment = findInstallment(allocation.installmentId)
                ?: error("Installment ${allocation.installmentId} was not found")
            val others = netCollected(installment.id) - (findAllocation(allocation.id)?.amountPaise ?: 0L)
            if (allocation.reversedOnEpochDay == null && allocation.amountPaise > installment.amountPaise - others) {
                error("Allocation exceeds the outstanding amount")
            }
            updateAllocation(allocation)
        }
        insertAudit(audit)
        allocations.map { it.installmentId }.distinct().forEach { refreshStatus(it) }
    }

    @Transaction
    suspend fun reverseAllocation(
        allocation: CustomerCollectionAllocationEntity,
        collection: CustomerCollectionEntity,
        audit: CustomerCollectionAuditEntity,
    ) {
        updateAllocation(allocation)
        updateCollection(collection)
        insertAudit(audit)
        refreshStatus(allocation.installmentId)
    }

    @Transaction
    suspend fun reverseCollection(
        collection: CustomerCollectionEntity,
        allocations: List<CustomerCollectionAllocationEntity>,
        audit: CustomerCollectionAuditEntity,
    ) {
        updateCollection(collection)
        allocations.forEach { updateAllocation(it) }
        insertAudit(audit)
        allocations.map { it.installmentId }.distinct().forEach { refreshStatus(it) }
    }

    private suspend fun refreshStatus(installmentId: Long) {
        val installment = findInstallment(installmentId) ?: return
        val net = netCollected(installmentId)
        val status = when {
            net <= 0L -> "PENDING"
            net < installment.amountPaise -> "PARTIALLY_PAID"
            else -> "PAID"
        }
        updateInstallmentStatus(installmentId, status)
    }
}
