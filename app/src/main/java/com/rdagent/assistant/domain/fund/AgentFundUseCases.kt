package com.rdagent.assistant.domain.fund

import com.rdagent.assistant.domain.account.RdAccountRepository
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.customer.CustomerRepository
import com.rdagent.assistant.domain.installment.InstallmentRepository
import java.time.LocalDate

class RecordAgentFundingUseCase(
    private val customers: CustomerRepository,
    private val accounts: RdAccountRepository,
    private val installments: InstallmentRepository,
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(
        draft: FundingDraft,
        createdAtEpochMillis: Long = System.currentTimeMillis(),
    ): RecordFundingResult {
        val customerId = draft.customerId ?: return RecordFundingResult.MissingCustomer
        if (customers.findById(customerId) == null) {
            return RecordFundingResult.MissingCustomer
        }
        val fundedOn = draft.fundedOnEpochDay ?: return RecordFundingResult.MissingDate
        if (draft.lines.isEmpty()) {
            return RecordFundingResult.NoInstallment
        }
        val allocations = mutableListOf<FundingAllocationWrite>()
        for (line in draft.lines) {
            val amount = RdInstallment.parseRupeesToPaise(line.amountRupees)
                ?: return RecordFundingResult.InvalidAmount
            val installment = installments.findById(line.installmentId)
                ?: return RecordFundingResult.WrongCustomer
            val account = accounts.findById(installment.accountId) ?: return RecordFundingResult.WrongCustomer
            if (account.customerId != customerId) {
                return RecordFundingResult.WrongCustomer
            }
            allocations += FundingAllocationWrite(installment.id, amount)
        }
        val id = funds.recordFunding(
            FundingWrite(customerId, fundedOn, allocations, createdAtEpochMillis),
        )
        return RecordFundingResult.Saved(id)
    }
}

class RecordAgentRecoveryUseCase(
    private val customers: CustomerRepository,
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(
        draft: RecoveryDraft,
        createdAtEpochMillis: Long = System.currentTimeMillis(),
    ): RecordRecoveryResult {
        val customerId = draft.customerId ?: return RecordRecoveryResult.MissingCustomer
        if (customers.findById(customerId) == null) {
            return RecordRecoveryResult.MissingCustomer
        }
        val recoveredOn = draft.recoveredOnEpochDay ?: return RecordRecoveryResult.MissingDate
        if (draft.lines.isEmpty()) {
            return RecordRecoveryResult.NoAllocation
        }
        val allocations = mutableListOf<RecoveryAllocationWrite>()
        for (line in draft.lines) {
            val amount = RdInstallment.parseRupeesToPaise(line.amountRupees)
                ?: return RecordRecoveryResult.InvalidAmount
            val allocation = funds.findFundingAllocation(line.fundingAllocationId)
                ?: return RecordRecoveryResult.WrongCustomer
            val funding = funds.findFunding(allocation.fundingId) ?: return RecordRecoveryResult.WrongCustomer
            if (funding.customerId != customerId) {
                return RecordRecoveryResult.WrongCustomer
            }
            val recoverable = AgentFundBalances.recoverable(
                allocation.amountPaise,
                allocation.reversedOnEpochDay != null,
                funds.netRecovered(allocation.id),
            )
            if (amount > recoverable) {
                return RecordRecoveryResult.AboveRecoverable
            }
            allocations += RecoveryAllocationWrite(allocation.id, amount)
        }
        val id = funds.recordRecovery(
            RecoveryWrite(customerId, recoveredOn, allocations, createdAtEpochMillis),
        )
        return RecordRecoveryResult.Saved(id)
    }
}

class CorrectAgentFundingUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(
        draft: FundingCorrectionDraft,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): CorrectFundingResult {
        val funding = funds.findFunding(draft.fundingId) ?: return CorrectFundingResult.MissingFunding
        val fundedOn = draft.fundedOnEpochDay ?: return CorrectFundingResult.MissingDate
        val amounts = mutableMapOf<Long, Long>()
        for (allocation in funding.allocations) {
            if (allocation.reversedOnEpochDay != null) {
                continue
            }
            val raw = draft.amounts[allocation.id] ?: continue
            val amount = RdInstallment.parseRupeesToPaise(raw) ?: return CorrectFundingResult.InvalidAmount
            if (amount < funds.netRecovered(allocation.id)) {
                return CorrectFundingResult.BelowRecovered
            }
            amounts[allocation.id] = amount
        }
        val id = funds.correctFunding(
            FundingCorrectionWrite(funding.id, fundedOn, amounts, changedAtEpochMillis),
        )
        return CorrectFundingResult.Saved(id)
    }
}

class CorrectAgentRecoveryUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(
        draft: RecoveryCorrectionDraft,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): CorrectRecoveryResult {
        val recovery = funds.findRecovery(draft.recoveryId) ?: return CorrectRecoveryResult.MissingRecovery
        val recoveredOn = draft.recoveredOnEpochDay ?: return CorrectRecoveryResult.MissingDate
        val amounts = mutableMapOf<Long, Long>()
        for (allocation in recovery.allocations) {
            if (allocation.reversedOnEpochDay != null) {
                continue
            }
            val raw = draft.amounts[allocation.id] ?: continue
            val amount = RdInstallment.parseRupeesToPaise(raw) ?: return CorrectRecoveryResult.InvalidAmount
            val fundingAllocation = funds.findFundingAllocation(allocation.fundingAllocationId)
                ?: return CorrectRecoveryResult.AboveRecoverable
            val others = funds.netRecovered(fundingAllocation.id) - allocation.amountPaise
            val room = AgentFundBalances.recoverable(
                fundingAllocation.amountPaise,
                fundingAllocation.reversedOnEpochDay != null,
                others,
            )
            if (amount > room) {
                return CorrectRecoveryResult.AboveRecoverable
            }
            amounts[allocation.id] = amount
        }
        val id = funds.correctRecovery(
            RecoveryCorrectionWrite(recovery.id, recoveredOn, amounts, changedAtEpochMillis),
        )
        return CorrectRecoveryResult.Saved(id)
    }
}

class ReverseAgentFundingUseCase(
    private val funds: AgentFundRepository,
) {
    suspend fun allocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): ReverseFundingResult {
        val allocation = funds.findFundingAllocation(allocationId) ?: return ReverseFundingResult.Missing
        if (funds.netRecovered(allocation.id) > 0L) {
            return ReverseFundingResult.StillRecovered
        }
        return try {
            ReverseFundingResult.Saved(
                funds.reverseFundingAllocation(allocationId, reversedOnEpochDay, changedAtEpochMillis),
            )
        } catch (_: IllegalStateException) {
            ReverseFundingResult.StillRecovered
        }
    }

    suspend fun funding(
        fundingId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): ReverseFundingResult {
        val funding = funds.findFunding(fundingId) ?: return ReverseFundingResult.Missing
        val blocked = funding.allocations.any {
            it.reversedOnEpochDay == null && funds.netRecovered(it.id) > 0L
        }
        if (blocked) {
            return ReverseFundingResult.StillRecovered
        }
        return try {
            ReverseFundingResult.Saved(
                funds.reverseFunding(fundingId, reversedOnEpochDay, changedAtEpochMillis),
            )
        } catch (_: IllegalStateException) {
            ReverseFundingResult.StillRecovered
        }
    }
}

class ReverseAgentRecoveryUseCase(
    private val funds: AgentFundRepository,
) {
    suspend fun allocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): ReverseRecoveryResult {
        return try {
            ReverseRecoveryResult.Saved(
                funds.reverseRecoveryAllocation(allocationId, reversedOnEpochDay, changedAtEpochMillis),
            )
        } catch (_: IllegalStateException) {
            ReverseRecoveryResult.Missing
        }
    }

    suspend fun recovery(
        recoveryId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): ReverseRecoveryResult {
        return try {
            ReverseRecoveryResult.Saved(
                funds.reverseRecovery(recoveryId, reversedOnEpochDay, changedAtEpochMillis),
            )
        } catch (_: IllegalStateException) {
            ReverseRecoveryResult.Missing
        }
    }
}

class ListCustomerInstallmentsUseCase(
    private val accounts: RdAccountRepository,
    private val installments: InstallmentRepository,
) {
    suspend operator fun invoke(customerId: Long): List<CustomerInstallmentChoice> {
        return accounts.listForCustomer(customerId).flatMap { account ->
            installments.listForAccount(account.id).map { installment ->
                CustomerInstallmentChoice(
                    installmentId = installment.id,
                    accountNumber = installment.accountNumber,
                    installmentNumber = installment.installmentNumber,
                    dueEpochDay = installment.dueEpochDay,
                )
            }
        }
    }
}

data class CustomerInstallmentChoice(
    val installmentId: Long,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
)

class ListOutstandingFundingsUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(): List<OutstandingFunding> = funds.outstanding()
}

class ListAgentFundHistoryUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(customerId: Long): AgentFundHistory {
        return AgentFundHistory(funds.fundings(customerId), funds.recoveries(customerId))
    }
}

data class AgentFundHistory(
    val fundings: List<AgentFunding>,
    val recoveries: List<AgentRecovery>,
)

class GetAgentFundingUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(id: Long): AgentFunding? = funds.findFunding(id)
}

class GetAgentRecoveryUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(id: Long): AgentRecovery? = funds.findRecovery(id)
}

class ListFundingAuditsUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(fundingId: Long): List<AgentFundAudit> = funds.fundingAudits(fundingId)
}

class ListRecoveryAuditsUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(recoveryId: Long): List<AgentFundAudit> = funds.recoveryAudits(recoveryId)
}

class AgentFundSummaryUseCase(
    private val funds: AgentFundRepository,
) {
    suspend operator fun invoke(epochDay: Long): AgentFundSummary {
        val date = LocalDate.ofEpochDay(epochDay)
        val monthStart = date.withDayOfMonth(1).toEpochDay()
        val monthEnd = date.withDayOfMonth(1).plusMonths(1).toEpochDay()
        return AgentFundSummary(
            day = funds.summary(epochDay, epochDay + 1),
            month = funds.summary(monthStart, monthEnd),
        )
    }
}

data class AgentFundSummary(
    val day: AgentFundPeriodSummary,
    val month: AgentFundPeriodSummary,
)
