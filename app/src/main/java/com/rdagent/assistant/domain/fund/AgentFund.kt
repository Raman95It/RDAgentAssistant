package com.rdagent.assistant.domain.fund

data class FundingAllocation(
    val id: Long,
    val fundingId: Long,
    val installmentId: Long,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val reversedOnEpochDay: Long?,
)

data class AgentFunding(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val fundedOnEpochDay: Long,
    val createdAtEpochMillis: Long,
    val reversedOnEpochDay: Long?,
    val allocations: List<FundingAllocation>,
) {
    val totalPaise: Long
        get() = allocations.sumOf { it.amountPaise }
}

data class RecoveryAllocation(
    val id: Long,
    val recoveryId: Long,
    val fundingAllocationId: Long,
    val installmentId: Long,
    val accountNumber: String,
    val installmentNumber: Int,
    val amountPaise: Long,
    val reversedOnEpochDay: Long?,
)

data class AgentRecovery(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val recoveredOnEpochDay: Long,
    val createdAtEpochMillis: Long,
    val reversedOnEpochDay: Long?,
    val allocations: List<RecoveryAllocation>,
) {
    val totalPaise: Long
        get() = allocations.sumOf { it.amountPaise }
}

data class AgentFundAudit(
    val id: Long,
    val subjectType: String,
    val subjectId: Long,
    val changeType: String,
    val previousAmountPaise: Long,
    val newAmountPaise: Long,
    val previousEpochDay: Long,
    val newEpochDay: Long,
    val changedAtEpochMillis: Long,
)

data class OutstandingFunding(
    val fundingAllocationId: Long,
    val fundingId: Long,
    val customerId: Long,
    val customerName: String,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val fundedPaise: Long,
    val recoveredPaise: Long,
    val recoverablePaise: Long,
)

data class AgentFundPeriodSummary(
    val fundedPaise: Long,
    val recoveredPaise: Long,
    val reversedPaise: Long,
)

data class FundingLineDraft(
    val installmentId: Long,
    val amountRupees: String,
)

data class FundingDraft(
    val customerId: Long?,
    val fundedOnEpochDay: Long?,
    val lines: List<FundingLineDraft>,
)

data class FundingAllocationWrite(
    val installmentId: Long,
    val amountPaise: Long,
)

data class FundingWrite(
    val customerId: Long,
    val fundedOnEpochDay: Long,
    val allocations: List<FundingAllocationWrite>,
    val createdAtEpochMillis: Long,
)

data class RecoveryLineDraft(
    val fundingAllocationId: Long,
    val amountRupees: String,
)

data class RecoveryDraft(
    val customerId: Long?,
    val recoveredOnEpochDay: Long?,
    val lines: List<RecoveryLineDraft>,
)

data class RecoveryAllocationWrite(
    val fundingAllocationId: Long,
    val amountPaise: Long,
)

data class RecoveryWrite(
    val customerId: Long,
    val recoveredOnEpochDay: Long,
    val allocations: List<RecoveryAllocationWrite>,
    val createdAtEpochMillis: Long,
)

data class FundingCorrectionDraft(
    val fundingId: Long,
    val fundedOnEpochDay: Long?,
    val amounts: Map<Long, String>,
)

data class FundingCorrectionWrite(
    val fundingId: Long,
    val fundedOnEpochDay: Long,
    val amounts: Map<Long, Long>,
    val changedAtEpochMillis: Long,
)

data class RecoveryCorrectionDraft(
    val recoveryId: Long,
    val recoveredOnEpochDay: Long?,
    val amounts: Map<Long, String>,
)

data class RecoveryCorrectionWrite(
    val recoveryId: Long,
    val recoveredOnEpochDay: Long,
    val amounts: Map<Long, Long>,
    val changedAtEpochMillis: Long,
)

sealed interface RecordFundingResult {
    data class Saved(val id: Long) : RecordFundingResult

    data object MissingCustomer : RecordFundingResult

    data object MissingDate : RecordFundingResult

    data object NoInstallment : RecordFundingResult

    data object WrongCustomer : RecordFundingResult

    data object InvalidAmount : RecordFundingResult
}

sealed interface RecordRecoveryResult {
    data class Saved(val id: Long) : RecordRecoveryResult

    data object MissingCustomer : RecordRecoveryResult

    data object MissingDate : RecordRecoveryResult

    data object NoAllocation : RecordRecoveryResult

    data object WrongCustomer : RecordRecoveryResult

    data object InvalidAmount : RecordRecoveryResult

    data object AboveRecoverable : RecordRecoveryResult
}

sealed interface CorrectFundingResult {
    data class Saved(val id: Long) : CorrectFundingResult

    data object MissingFunding : CorrectFundingResult

    data object MissingDate : CorrectFundingResult

    data object InvalidAmount : CorrectFundingResult

    data object BelowRecovered : CorrectFundingResult
}

sealed interface CorrectRecoveryResult {
    data class Saved(val id: Long) : CorrectRecoveryResult

    data object MissingRecovery : CorrectRecoveryResult

    data object MissingDate : CorrectRecoveryResult

    data object InvalidAmount : CorrectRecoveryResult

    data object AboveRecoverable : CorrectRecoveryResult
}

sealed interface ReverseFundingResult {
    data class Saved(val id: Long) : ReverseFundingResult

    data object Missing : ReverseFundingResult

    data object StillRecovered : ReverseFundingResult
}

sealed interface ReverseRecoveryResult {
    data class Saved(val id: Long) : ReverseRecoveryResult

    data object Missing : ReverseRecoveryResult
}

object AgentFundBalances {
    fun recoverable(fundedPaise: Long, reversed: Boolean, netRecovered: Long): Long {
        if (reversed) {
            return 0L
        }
        return (fundedPaise - netRecovered).coerceAtLeast(0L)
    }
}
