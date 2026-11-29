package com.rdagent.assistant.domain.collection

import com.rdagent.assistant.domain.installment.InstallmentStatus

data class PaymentMode(
    val id: Long,
    val name: String,
    val builtIn: Boolean,
)

data class CollectionAllocation(
    val id: Long,
    val collectionId: Long,
    val installmentId: Long,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val reversedOnEpochDay: Long?,
) {
    fun isAdvance(collectedOnEpochDay: Long): Boolean = dueEpochDay > collectedOnEpochDay
}

data class CustomerCollection(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val collectedOnEpochDay: Long,
    val modeId: Long,
    val modeName: String,
    val referenceNumber: String?,
    val createdAtEpochMillis: Long,
    val reversedOnEpochDay: Long?,
    val allocations: List<CollectionAllocation>,
) {
    val totalPaise: Long
        get() = allocations.sumOf { it.amountPaise }
}

data class CollectionAudit(
    val id: Long,
    val collectionId: Long,
    val changeType: String,
    val previousAmountPaise: Long,
    val newAmountPaise: Long,
    val previousEpochDay: Long,
    val newEpochDay: Long,
    val previousModeId: Long,
    val newModeId: Long,
    val previousReference: String?,
    val newReference: String?,
    val changedAtEpochMillis: Long,
)

data class OutstandingInstallment(
    val installmentId: Long,
    val customerId: Long,
    val customerName: String,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val collectedPaise: Long,
    val outstandingPaise: Long,
)

data class DailyCollectionSummary(
    val collectedPaise: Long,
    val reversedPaise: Long,
)

data class CollectionLineDraft(
    val installmentId: Long,
    val amountRupees: String,
)

data class CollectionDraft(
    val customerId: Long?,
    val collectedOnEpochDay: Long?,
    val modeId: Long?,
    val reference: String,
    val lines: List<CollectionLineDraft>,
)

data class CollectionAllocationWrite(
    val installmentId: Long,
    val amountPaise: Long,
)

data class CollectionWrite(
    val customerId: Long,
    val collectedOnEpochDay: Long,
    val modeId: Long,
    val referenceNumber: String?,
    val allocations: List<CollectionAllocationWrite>,
    val createdAtEpochMillis: Long,
)

data class CollectionCorrectionDraft(
    val collectionId: Long,
    val collectedOnEpochDay: Long?,
    val modeId: Long?,
    val reference: String,
    val amounts: Map<Long, String>,
)

data class CollectionCorrectionWrite(
    val collectionId: Long,
    val collectedOnEpochDay: Long,
    val modeId: Long,
    val referenceNumber: String?,
    val amounts: Map<Long, Long>,
    val changedAtEpochMillis: Long,
)

sealed interface RecordCollectionResult {
    data class Saved(val id: Long) : RecordCollectionResult

    data object MissingCustomer : RecordCollectionResult

    data object MissingDate : RecordCollectionResult

    data object MissingMode : RecordCollectionResult

    data object NoInstallment : RecordCollectionResult

    data object WrongCustomer : RecordCollectionResult

    data object InvalidAmount : RecordCollectionResult

    data object AboveOutstanding : RecordCollectionResult

    data object DuplicateReference : RecordCollectionResult
}

sealed interface AddPaymentModeResult {
    data class Saved(val id: Long) : AddPaymentModeResult

    data object InvalidName : AddPaymentModeResult

    data object DuplicateName : AddPaymentModeResult
}

sealed interface CorrectCollectionResult {
    data class Saved(val id: Long) : CorrectCollectionResult

    data object MissingCollection : CorrectCollectionResult

    data object MissingDate : CorrectCollectionResult

    data object MissingMode : CorrectCollectionResult

    data object InvalidAmount : CorrectCollectionResult

    data object AboveOutstanding : CorrectCollectionResult

    data object DuplicateReference : CorrectCollectionResult
}

sealed interface ReverseCollectionResult {
    data class Saved(val id: Long) : ReverseCollectionResult

    data object Missing : ReverseCollectionResult
}

object CollectionBalances {
    fun statusFor(amountPaise: Long, netCollected: Long): InstallmentStatus {
        return when {
            netCollected <= 0L -> InstallmentStatus.Pending
            netCollected < amountPaise -> InstallmentStatus.PartiallyPaid
            else -> InstallmentStatus.Paid
        }
    }

    fun normalizeReference(raw: String): String? {
        val trimmed = raw.trim()
        return trimmed.ifEmpty { null }
    }
}
