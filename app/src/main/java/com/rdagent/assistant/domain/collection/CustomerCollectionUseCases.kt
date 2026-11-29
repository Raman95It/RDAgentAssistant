package com.rdagent.assistant.domain.collection

import com.rdagent.assistant.domain.account.RdAccountRepository
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.customer.CustomerRepository
import com.rdagent.assistant.domain.installment.InstallmentRepository

class RecordCustomerCollectionUseCase(
    private val customers: CustomerRepository,
    private val accounts: RdAccountRepository,
    private val installments: InstallmentRepository,
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(
        draft: CollectionDraft,
        createdAtEpochMillis: Long = System.currentTimeMillis(),
    ): RecordCollectionResult {
        val customerId = draft.customerId ?: return RecordCollectionResult.MissingCustomer
        if (customers.findById(customerId) == null) {
            return RecordCollectionResult.MissingCustomer
        }
        val collectedOn = draft.collectedOnEpochDay ?: return RecordCollectionResult.MissingDate
        val modeId = draft.modeId ?: return RecordCollectionResult.MissingMode
        if (collections.findMode(modeId) == null) {
            return RecordCollectionResult.MissingMode
        }
        if (draft.lines.isEmpty()) {
            return RecordCollectionResult.NoInstallment
        }
        val reference = CollectionBalances.normalizeReference(draft.reference)
        if (reference != null && collections.referenceTaken(reference)) {
            return RecordCollectionResult.DuplicateReference
        }
        val allocations = mutableListOf<CollectionAllocationWrite>()
        for (line in draft.lines) {
            val amount = RdInstallment.parseRupeesToPaise(line.amountRupees)
                ?: return RecordCollectionResult.InvalidAmount
            val installment = installments.findById(line.installmentId)
                ?: return RecordCollectionResult.WrongCustomer
            val account = accounts.findById(installment.accountId)
                ?: return RecordCollectionResult.WrongCustomer
            if (account.customerId != customerId) {
                return RecordCollectionResult.WrongCustomer
            }
            val outstanding = installment.amountPaise - collections.netCollected(installment.id)
            if (amount > outstanding) {
                return RecordCollectionResult.AboveOutstanding
            }
            allocations += CollectionAllocationWrite(installment.id, amount)
        }
        val id = collections.record(
            CollectionWrite(
                customerId = customerId,
                collectedOnEpochDay = collectedOn,
                modeId = modeId,
                referenceNumber = reference,
                allocations = allocations,
                createdAtEpochMillis = createdAtEpochMillis,
            ),
        )
        return RecordCollectionResult.Saved(id)
    }
}

class AddPaymentModeUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(name: String): AddPaymentModeResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return AddPaymentModeResult.InvalidName
        }
        if (collections.modeExists(trimmed)) {
            return AddPaymentModeResult.DuplicateName
        }
        return AddPaymentModeResult.Saved(collections.addMode(trimmed))
    }
}

class CorrectCustomerCollectionUseCase(
    private val installments: InstallmentRepository,
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(
        draft: CollectionCorrectionDraft,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): CorrectCollectionResult {
        val existing = collections.find(draft.collectionId)
            ?: return CorrectCollectionResult.MissingCollection
        val collectedOn = draft.collectedOnEpochDay ?: return CorrectCollectionResult.MissingDate
        val modeId = draft.modeId ?: return CorrectCollectionResult.MissingMode
        if (collections.findMode(modeId) == null) {
            return CorrectCollectionResult.MissingMode
        }
        val reference = CollectionBalances.normalizeReference(draft.reference)
        if (reference != null && collections.referenceTaken(reference, existing.id)) {
            return CorrectCollectionResult.DuplicateReference
        }
        val amounts = mutableMapOf<Long, Long>()
        for (allocation in existing.allocations) {
            if (allocation.reversedOnEpochDay != null) {
                continue
            }
            val raw = draft.amounts[allocation.id] ?: return CorrectCollectionResult.InvalidAmount
            val amount = RdInstallment.parseRupeesToPaise(raw)
                ?: return CorrectCollectionResult.InvalidAmount
            val installment = installments.findById(allocation.installmentId)
                ?: return CorrectCollectionResult.MissingCollection
            val netWithoutThis = collections.netCollected(installment.id) - allocation.amountPaise
            if (amount > installment.amountPaise - netWithoutThis) {
                return CorrectCollectionResult.AboveOutstanding
            }
            amounts[allocation.id] = amount
        }
        val id = collections.correct(
            CollectionCorrectionWrite(
                collectionId = existing.id,
                collectedOnEpochDay = collectedOn,
                modeId = modeId,
                referenceNumber = reference,
                amounts = amounts,
                changedAtEpochMillis = changedAtEpochMillis,
            ),
        )
        return CorrectCollectionResult.Saved(id)
    }
}

class ReverseCustomerCollectionUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend fun allocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): ReverseCollectionResult {
        return try {
            ReverseCollectionResult.Saved(
                collections.reverseAllocation(allocationId, reversedOnEpochDay, changedAtEpochMillis),
            )
        } catch (_: IllegalStateException) {
            ReverseCollectionResult.Missing
        }
    }

    suspend fun collection(
        collectionId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): ReverseCollectionResult {
        return try {
            ReverseCollectionResult.Saved(
                collections.reverseCollection(collectionId, reversedOnEpochDay, changedAtEpochMillis),
            )
        } catch (_: IllegalStateException) {
            ReverseCollectionResult.Missing
        }
    }
}

class ListPaymentModesUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(): List<PaymentMode> = collections.modes()
}

class GetCustomerCollectionUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(id: Long): CustomerCollection? = collections.find(id)
}

class ListCollectionAuditsUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(collectionId: Long): List<CollectionAudit> = collections.audits(collectionId)
}

class ListOutstandingInstallmentsUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(): List<OutstandingInstallment> = collections.outstanding()
}

class ListCustomerCollectionsUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(customerId: Long): List<CustomerCollection> = collections.history(customerId)
}

class DailyCollectionSummaryUseCase(
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(epochDay: Long): DailyCollectionSummary = collections.summary(epochDay)
}
