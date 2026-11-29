package com.rdagent.assistant.domain.collection

import com.rdagent.assistant.domain.account.RdAccountRepository
import com.rdagent.assistant.domain.installment.FakeInstallmentRepository

class FakeCustomerCollectionRepository(
    private val installments: FakeInstallmentRepository,
    private val accounts: RdAccountRepository,
) : CustomerCollectionRepository {
    val modes = mutableListOf(
        PaymentMode(1, "Cash", true),
        PaymentMode(2, "UPI", true),
        PaymentMode(3, "Bank Transfer", true),
    )
    val collections = mutableListOf<CustomerCollection>()
    val audits = mutableListOf<CollectionAudit>()
    var recordCalls = 0

    override suspend fun modes(): List<PaymentMode> = modes.toList()

    override suspend fun addMode(name: String): Long {
        if (modeExists(name)) {
            error("Payment mode $name already exists")
        }
        val id = (modes.maxOfOrNull { it.id } ?: 0L) + 1L
        modes += PaymentMode(id, name.trim(), false)
        return id
    }

    override suspend fun modeExists(name: String): Boolean {
        return modes.any { it.name.equals(name.trim(), ignoreCase = true) }
    }

    override suspend fun findMode(id: Long): PaymentMode? = modes.find { it.id == id }

    override suspend fun netCollected(installmentId: Long): Long {
        return collections.flatMap { it.allocations }
            .filter { it.installmentId == installmentId && it.reversedOnEpochDay == null }
            .sumOf { it.amountPaise }
    }

    override suspend fun referenceTaken(reference: String, excludingCollectionId: Long?): Boolean {
        return collections.any {
            it.id != excludingCollectionId && it.referenceNumber == reference
        }
    }

    override suspend fun record(write: CollectionWrite): Long {
        recordCalls += 1
        val id = (collections.maxOfOrNull { it.id } ?: 0L) + 1L
        val mode = findMode(write.modeId) ?: error("Payment mode ${write.modeId} was not found")
        val stored = CustomerCollection(
            id = id,
            customerId = write.customerId,
            customerName = "Customer ${write.customerId}",
            collectedOnEpochDay = write.collectedOnEpochDay,
            modeId = mode.id,
            modeName = mode.name,
            referenceNumber = write.referenceNumber,
            createdAtEpochMillis = write.createdAtEpochMillis,
            reversedOnEpochDay = null,
            allocations = write.allocations.mapIndexed { index, allocation ->
                val installment = installments.findById(allocation.installmentId)
                    ?: error("Installment ${allocation.installmentId} was not found")
                CollectionAllocation(
                    id = id * 100 + index + 1,
                    collectionId = id,
                    installmentId = installment.id,
                    accountNumber = installment.accountNumber,
                    installmentNumber = installment.installmentNumber,
                    dueEpochDay = installment.dueEpochDay,
                    amountPaise = allocation.amountPaise,
                    reversedOnEpochDay = null,
                )
            },
        )
        collections += stored
        stored.allocations.map { it.installmentId }.distinct().forEach { refreshStatus(it) }
        return id
    }

    override suspend fun find(id: Long): CustomerCollection? = collections.find { it.id == id }

    override suspend fun correct(write: CollectionCorrectionWrite): Long {
        val existing = find(write.collectionId)
            ?: error("Collection ${write.collectionId} was not found")
        val mode = findMode(write.modeId) ?: error("Payment mode ${write.modeId} was not found")
        val changed = existing.allocations.filter { allocation ->
            val next = write.amounts[allocation.id]
            next != null && next != allocation.amountPaise
        }
        val previousAmount = if (changed.size == 1) {
            changed.first().amountPaise
        } else {
            existing.allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        }
        val newAmount = if (changed.size == 1) {
            write.amounts.getValue(changed.first().id)
        } else {
            write.amounts.values.sum()
        }
        val updated = existing.copy(
            collectedOnEpochDay = write.collectedOnEpochDay,
            modeId = mode.id,
            modeName = mode.name,
            referenceNumber = write.referenceNumber,
            allocations = existing.allocations.map { allocation ->
                val next = write.amounts[allocation.id]
                if (next == null) allocation else allocation.copy(amountPaise = next)
            },
        )
        replace(updated)
        audits += audit(
            collectionId = existing.id,
            changeType = "CORRECTION",
            previousAmount = previousAmount,
            newAmount = newAmount,
            previousDay = existing.collectedOnEpochDay,
            newDay = write.collectedOnEpochDay,
            previousModeId = existing.modeId,
            newModeId = mode.id,
            previousReference = existing.referenceNumber,
            newReference = write.referenceNumber,
            changedAt = write.changedAtEpochMillis,
        )
        updated.allocations.map { it.installmentId }.distinct().forEach { refreshStatus(it) }
        return existing.id
    }

    override suspend fun reverseAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long {
        val existing = collections.firstOrNull { collection ->
            collection.allocations.any { it.id == allocationId && it.reversedOnEpochDay == null }
        } ?: error("Allocation $allocationId was not found")
        val allocation = existing.allocations.first { it.id == allocationId }
        val allocations = existing.allocations.map {
            if (it.id == allocationId) it.copy(reversedOnEpochDay = reversedOnEpochDay) else it
        }
        val collectionReversed = if (allocations.all { it.reversedOnEpochDay != null }) {
            reversedOnEpochDay
        } else {
            existing.reversedOnEpochDay
        }
        replace(existing.copy(reversedOnEpochDay = collectionReversed, allocations = allocations))
        audits += audit(
            collectionId = existing.id,
            changeType = "REVERSAL",
            previousAmount = allocation.amountPaise,
            newAmount = 0,
            previousDay = existing.collectedOnEpochDay,
            newDay = reversedOnEpochDay,
            previousModeId = existing.modeId,
            newModeId = existing.modeId,
            previousReference = existing.referenceNumber,
            newReference = existing.referenceNumber,
            changedAt = changedAtEpochMillis,
        )
        refreshStatus(allocation.installmentId)
        return existing.id
    }

    override suspend fun reverseCollection(
        collectionId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long {
        val existing = find(collectionId) ?: error("Collection $collectionId was not found")
        val previous = existing.allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        replace(
            existing.copy(
                reversedOnEpochDay = reversedOnEpochDay,
                allocations = existing.allocations.map { it.copy(reversedOnEpochDay = reversedOnEpochDay) },
            ),
        )
        audits += audit(
            collectionId = existing.id,
            changeType = "REVERSAL",
            previousAmount = previous,
            newAmount = 0,
            previousDay = existing.collectedOnEpochDay,
            newDay = reversedOnEpochDay,
            previousModeId = existing.modeId,
            newModeId = existing.modeId,
            previousReference = existing.referenceNumber,
            newReference = existing.referenceNumber,
            changedAt = changedAtEpochMillis,
        )
        existing.allocations.map { it.installmentId }.distinct().forEach { refreshStatus(it) }
        return existing.id
    }

    override suspend fun audits(collectionId: Long): List<CollectionAudit> {
        return audits.filter { it.collectionId == collectionId }
    }

    override suspend fun outstanding(): List<OutstandingInstallment> {
        return installments.installments.mapNotNull { installment ->
            val net = netCollected(installment.id)
            val outstandingPaise = installment.amountPaise - net
            if (outstandingPaise <= 0L) {
                null
            } else {
                val account = accounts.findById(installment.accountId)
                OutstandingInstallment(
                    installmentId = installment.id,
                    customerId = account?.customerId ?: 0L,
                    customerName = installment.customerName,
                    accountNumber = installment.accountNumber,
                    installmentNumber = installment.installmentNumber,
                    dueEpochDay = installment.dueEpochDay,
                    amountPaise = installment.amountPaise,
                    collectedPaise = net,
                    outstandingPaise = outstandingPaise,
                )
            }
        }
    }

    override suspend fun history(customerId: Long): List<CustomerCollection> {
        return collections.filter { it.customerId == customerId }
            .sortedWith(compareBy({ it.collectedOnEpochDay }, { it.id }))
    }

    override suspend fun summary(epochDay: Long): DailyCollectionSummary {
        val allocations = collections.flatMap { collection ->
            collection.allocations.map { collection to it }
        }
        val collected = allocations.filter { (collection, allocation) ->
            collection.collectedOnEpochDay == epochDay &&
                (allocation.reversedOnEpochDay == null || allocation.reversedOnEpochDay != epochDay)
        }.sumOf { it.second.amountPaise }
        val reversed = allocations.filter { (_, allocation) ->
            allocation.reversedOnEpochDay == epochDay
        }.sumOf { it.second.amountPaise }
        return DailyCollectionSummary(collected, reversed)
    }

    private suspend fun refreshStatus(installmentId: Long) {
        val installment = installments.findById(installmentId) ?: return
        installments.setStatus(
            installmentId,
            CollectionBalances.statusFor(installment.amountPaise, netCollected(installmentId)),
        )
    }

    private fun replace(collection: CustomerCollection) {
        collections.removeAll { it.id == collection.id }
        collections += collection
    }

    private fun audit(
        collectionId: Long,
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
    ): CollectionAudit {
        return CollectionAudit(
            id = (audits.maxOfOrNull { it.id } ?: 0L) + 1L,
            collectionId = collectionId,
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
}
