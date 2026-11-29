package com.rdagent.assistant.data.collection

import com.rdagent.assistant.data.db.CustomerCollectionAllocationEntity
import com.rdagent.assistant.data.db.CustomerCollectionAuditEntity
import com.rdagent.assistant.data.db.CustomerCollectionDao
import com.rdagent.assistant.data.db.CustomerCollectionEntity
import com.rdagent.assistant.data.db.PaymentModeEntity
import com.rdagent.assistant.domain.collection.CollectionAllocation
import com.rdagent.assistant.domain.collection.CollectionAudit
import com.rdagent.assistant.domain.collection.CollectionCorrectionWrite
import com.rdagent.assistant.domain.collection.CollectionWrite
import com.rdagent.assistant.domain.collection.CustomerCollection
import com.rdagent.assistant.domain.collection.CustomerCollectionRepository
import com.rdagent.assistant.domain.collection.DailyCollectionSummary
import com.rdagent.assistant.domain.collection.OutstandingInstallment
import com.rdagent.assistant.domain.collection.PaymentMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomCustomerCollectionRepository @Inject constructor(
    private val collections: CustomerCollectionDao,
) : CustomerCollectionRepository {
    override suspend fun modes(): List<PaymentMode> = withContext(Dispatchers.IO) {
        collections.modes().map { it.toMode() }
    }

    override suspend fun addMode(name: String): Long = withContext(Dispatchers.IO) {
        collections.insertMode(PaymentModeEntity(name = name.trim(), builtIn = false))
    }

    override suspend fun modeExists(name: String): Boolean = withContext(Dispatchers.IO) {
        collections.findModeByName(name) != null
    }

    override suspend fun findMode(id: Long): PaymentMode? = withContext(Dispatchers.IO) {
        collections.findMode(id)?.toMode()
    }

    override suspend fun netCollected(installmentId: Long): Long = withContext(Dispatchers.IO) {
        collections.netCollected(installmentId)
    }

    override suspend fun referenceTaken(reference: String, excludingCollectionId: Long?): Boolean {
        return withContext(Dispatchers.IO) {
            collections.findReference(reference, excludingCollectionId ?: -1L) != null
        }
    }

    override suspend fun record(write: CollectionWrite): Long = withContext(Dispatchers.IO) {
        collections.record(
            CustomerCollectionEntity(
                customerId = write.customerId,
                collectedOnEpochDay = write.collectedOnEpochDay,
                modeId = write.modeId,
                referenceNumber = write.referenceNumber,
                createdAtEpochMillis = write.createdAtEpochMillis,
                reversedOnEpochDay = null,
            ),
            write.allocations.map {
                CustomerCollectionAllocationEntity(
                    collectionId = 0,
                    installmentId = it.installmentId,
                    amountPaise = it.amountPaise,
                    reversedOnEpochDay = null,
                )
            },
        )
    }

    override suspend fun find(id: Long): CustomerCollection? = withContext(Dispatchers.IO) {
        collections.findCollection(id)?.toCollection()
    }

    override suspend fun correct(write: CollectionCorrectionWrite): Long = withContext(Dispatchers.IO) {
        val existing = collections.findCollection(write.collectionId)
            ?: error("Collection ${write.collectionId} was not found")
        val allocations = collections.allocationsFor(existing.id).map { allocation ->
            val next = write.amounts[allocation.id]
            if (next == null) allocation else allocation.copy(amountPaise = next)
        }
        val previousAmount = allocations.zip(collections.allocationsFor(existing.id)).firstOrNull { (updated, original) ->
            updated.amountPaise != original.amountPaise
        }?.second?.amountPaise
            ?: allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        val newAmount = write.amounts.values.singleOrNull()
            ?: allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        collections.correct(
            existing.copy(
                collectedOnEpochDay = write.collectedOnEpochDay,
                modeId = write.modeId,
                referenceNumber = write.referenceNumber,
            ),
            allocations,
            audit(
                collectionId = existing.id,
                subjectType = "COLLECTION",
                subjectId = existing.id,
                changeType = "CORRECTION",
                previousAmount = if (write.amounts.size == 1) {
                    collections.allocationsFor(existing.id).first { it.id in write.amounts }.amountPaise
                } else {
                    previousAmount
                },
                newAmount = if (write.amounts.size == 1) write.amounts.values.first() else newAmount,
                previousDay = existing.collectedOnEpochDay,
                newDay = write.collectedOnEpochDay,
                previousModeId = existing.modeId,
                newModeId = write.modeId,
                previousReference = existing.referenceNumber,
                newReference = write.referenceNumber,
                changedAt = write.changedAtEpochMillis,
            ),
        )
        existing.id
    }

    override suspend fun reverseAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long = withContext(Dispatchers.IO) {
        val allocation = collections.findAllocation(allocationId)
            ?: error("Allocation $allocationId was not found")
        if (allocation.reversedOnEpochDay != null) {
            error("Allocation $allocationId was already reversed")
        }
        val collection = collections.findCollection(allocation.collectionId)
            ?: error("Collection ${allocation.collectionId} was not found")
        val remaining = collections.allocationsFor(collection.id).map {
            if (it.id == allocationId) it.copy(reversedOnEpochDay = reversedOnEpochDay) else it
        }
        val collectionReversed = if (remaining.all { it.reversedOnEpochDay != null }) {
            reversedOnEpochDay
        } else {
            collection.reversedOnEpochDay
        }
        collections.reverseAllocation(
            allocation.copy(reversedOnEpochDay = reversedOnEpochDay),
            collection.copy(reversedOnEpochDay = collectionReversed),
            audit(
                collectionId = collection.id,
                subjectType = "ALLOCATION",
                subjectId = allocation.id,
                changeType = "REVERSAL",
                previousAmount = allocation.amountPaise,
                newAmount = 0,
                previousDay = collection.collectedOnEpochDay,
                newDay = reversedOnEpochDay,
                previousModeId = collection.modeId,
                newModeId = collection.modeId,
                previousReference = collection.referenceNumber,
                newReference = collection.referenceNumber,
                changedAt = changedAtEpochMillis,
            ),
        )
        collection.id
    }

    override suspend fun reverseCollection(
        collectionId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long = withContext(Dispatchers.IO) {
        val collection = collections.findCollection(collectionId)
            ?: error("Collection $collectionId was not found")
        val allocations = collections.allocationsFor(collection.id)
        val previous = allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        collections.reverseCollection(
            collection.copy(reversedOnEpochDay = reversedOnEpochDay),
            allocations.map { it.copy(reversedOnEpochDay = reversedOnEpochDay) },
            audit(
                collectionId = collection.id,
                subjectType = "COLLECTION",
                subjectId = collection.id,
                changeType = "REVERSAL",
                previousAmount = previous,
                newAmount = 0,
                previousDay = collection.collectedOnEpochDay,
                newDay = reversedOnEpochDay,
                previousModeId = collection.modeId,
                newModeId = collection.modeId,
                previousReference = collection.referenceNumber,
                newReference = collection.referenceNumber,
                changedAt = changedAtEpochMillis,
            ),
        )
        collection.id
    }

    override suspend fun audits(collectionId: Long): List<CollectionAudit> = withContext(Dispatchers.IO) {
        collections.audits(collectionId).map { it.toAudit() }
    }

    override suspend fun outstanding(): List<OutstandingInstallment> = withContext(Dispatchers.IO) {
        collections.installmentRows().mapNotNull { row ->
            val collected = collections.netCollected(row.id)
            val outstanding = row.amountPaise - collected
            if (outstanding <= 0L) {
                null
            } else {
                OutstandingInstallment(
                    installmentId = row.id,
                    customerId = row.customerId,
                    customerName = row.customerName,
                    accountNumber = row.accountNumber,
                    installmentNumber = row.installmentNumber,
                    dueEpochDay = row.dueEpochDay,
                    amountPaise = row.amountPaise,
                    collectedPaise = collected,
                    outstandingPaise = outstanding,
                )
            }
        }
    }

    override suspend fun history(customerId: Long): List<CustomerCollection> = withContext(Dispatchers.IO) {
        collections.collectionsForCustomer(customerId).map { it.toCollection() }
    }

    override suspend fun summary(epochDay: Long): DailyCollectionSummary = withContext(Dispatchers.IO) {
        DailyCollectionSummary(collections.collectedOn(epochDay), collections.reversedOn(epochDay))
    }

    private suspend fun CustomerCollectionEntity.toCollection(): CustomerCollection {
        val mode = collections.findMode(modeId)
        val customerName = collections.installmentRows().firstOrNull { it.customerId == customerId }?.customerName
            ?: ""
        return CustomerCollection(
            id = id,
            customerId = customerId,
            customerName = customerName,
            collectedOnEpochDay = collectedOnEpochDay,
            modeId = modeId,
            modeName = mode?.name ?: "",
            referenceNumber = referenceNumber,
            createdAtEpochMillis = createdAtEpochMillis,
            reversedOnEpochDay = reversedOnEpochDay,
            allocations = collections.allocationsFor(id).map { allocation ->
                val row = collections.installmentRow(allocation.installmentId)
                CollectionAllocation(
                    id = allocation.id,
                    collectionId = allocation.collectionId,
                    installmentId = allocation.installmentId,
                    accountNumber = row?.accountNumber ?: "",
                    installmentNumber = row?.installmentNumber ?: 0,
                    dueEpochDay = row?.dueEpochDay ?: 0L,
                    amountPaise = allocation.amountPaise,
                    reversedOnEpochDay = allocation.reversedOnEpochDay,
                )
            },
        )
    }
}

private fun PaymentModeEntity.toMode(): PaymentMode = PaymentMode(id, name, builtIn)

private fun CustomerCollectionAuditEntity.toAudit(): CollectionAudit {
    return CollectionAudit(
        id = id,
        collectionId = collectionId,
        changeType = changeType,
        previousAmountPaise = previousAmountPaise,
        newAmountPaise = newAmountPaise,
        previousEpochDay = previousEpochDay,
        newEpochDay = newEpochDay,
        previousModeId = previousModeId,
        newModeId = newModeId,
        previousReference = previousReference,
        newReference = newReference,
        changedAtEpochMillis = changedAtEpochMillis,
    )
}

private fun audit(
    collectionId: Long,
    subjectType: String,
    subjectId: Long,
    changeType: String,
    previousAmount: Long,
    newAmount: Long,
    previousDay: Long,
    newDay: Long,
    previousModeId: Long,
    newModeId: Long,
    previousReference: String?,
    newReference: String?,
    changedAt: Long,
): CustomerCollectionAuditEntity {
    return CustomerCollectionAuditEntity(
        collectionId = collectionId,
        subjectType = subjectType,
        subjectId = subjectId,
        changeType = changeType,
        previousAmountPaise = previousAmount,
        newAmountPaise = newAmount,
        previousEpochDay = previousDay,
        newEpochDay = newDay,
        previousModeId = previousModeId,
        newModeId = newModeId,
        previousReference = previousReference,
        newReference = newReference,
        changedAtEpochMillis = changedAt,
    )
}
