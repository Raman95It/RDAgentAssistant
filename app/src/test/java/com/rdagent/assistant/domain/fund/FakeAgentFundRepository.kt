package com.rdagent.assistant.domain.fund

import com.rdagent.assistant.domain.installment.InstallmentRepository

class FakeAgentFundRepository(
    private val installments: InstallmentRepository,
) : AgentFundRepository {
    val fundings = mutableListOf<AgentFunding>()
    val recoveries = mutableListOf<AgentRecovery>()
    val audits = mutableListOf<AgentFundAudit>()
    var fundingCalls = 0
    var recoveryCalls = 0
    private var nextFundingId = 1L
    private var nextAllocationId = 1L
    private var nextRecoveryId = 1L
    private var nextRecoveryAllocationId = 1L
    private var nextAuditId = 1L

    override suspend fun netRecovered(fundingAllocationId: Long): Long {
        return recoveries.flatMap { it.allocations }
            .filter { it.fundingAllocationId == fundingAllocationId && it.reversedOnEpochDay == null }
            .sumOf { it.amountPaise }
    }

    override suspend fun findFundingAllocation(id: Long): FundingAllocation? {
        return fundings.flatMap { it.allocations }.firstOrNull { it.id == id }
    }

    override suspend fun recordFunding(write: FundingWrite): Long {
        fundingCalls += 1
        val id = nextFundingId++
        val customerName = customerName(write.allocations.firstOrNull()?.installmentId)
        val allocations = write.allocations.map { line ->
            val installment = installments.findById(line.installmentId)
            FundingAllocation(
                id = nextAllocationId++,
                fundingId = id,
                installmentId = line.installmentId,
                accountNumber = installment?.accountNumber ?: "",
                installmentNumber = installment?.installmentNumber ?: 0,
                dueEpochDay = installment?.dueEpochDay ?: 0L,
                amountPaise = line.amountPaise,
                reversedOnEpochDay = null,
            )
        }
        fundings += AgentFunding(
            id = id,
            customerId = write.customerId,
            customerName = customerName,
            fundedOnEpochDay = write.fundedOnEpochDay,
            createdAtEpochMillis = write.createdAtEpochMillis,
            reversedOnEpochDay = null,
            allocations = allocations,
        )
        return id
    }

    override suspend fun findFunding(id: Long): AgentFunding? = fundings.firstOrNull { it.id == id }

    override suspend fun correctFunding(write: FundingCorrectionWrite): Long {
        val existing = findFunding(write.fundingId) ?: error("Funding ${write.fundingId} was not found")
        val previous = existing.allocations.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise }
        val updated = existing.allocations.map { allocation ->
            val next = write.amounts[allocation.id]
            if (next == null || allocation.reversedOnEpochDay != null) {
                allocation
            } else {
                if (next < netRecovered(allocation.id)) {
                    error("Funding amount is below the recovered amount")
                }
                allocation.copy(amountPaise = next)
            }
        }
        replaceFunding(
            existing.copy(fundedOnEpochDay = write.fundedOnEpochDay, allocations = updated),
        )
        val newAmount = updated.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise }
        audits += audit(
            "FUNDING",
            existing.id,
            "CORRECTION",
            previous,
            newAmount,
            existing.fundedOnEpochDay,
            write.fundedOnEpochDay,
            write.changedAtEpochMillis,
        )
        return existing.id
    }

    override suspend fun reverseFundingAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long {
        val allocation = findFundingAllocation(allocationId) ?: error("Allocation $allocationId was not found")
        if (allocation.reversedOnEpochDay != null) {
            error("Allocation $allocationId is already reversed")
        }
        if (netRecovered(allocation.id) > 0L) {
            error("Funding still has a recovery")
        }
        val funding = findFunding(allocation.fundingId) ?: error("Funding was not found")
        val allocations = funding.allocations.map {
            if (it.id == allocationId) it.copy(reversedOnEpochDay = reversedOnEpochDay) else it
        }
        val fundingReversed = if (allocations.all { it.reversedOnEpochDay != null }) reversedOnEpochDay else funding.reversedOnEpochDay
        replaceFunding(funding.copy(reversedOnEpochDay = fundingReversed, allocations = allocations))
        audits += audit(
            "FUNDING",
            funding.id,
            "REVERSAL",
            allocation.amountPaise,
            0L,
            funding.fundedOnEpochDay,
            reversedOnEpochDay,
            changedAtEpochMillis,
        )
        return funding.id
    }

    override suspend fun reverseFunding(
        fundingId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long {
        val existing = findFunding(fundingId) ?: error("Funding $fundingId was not found")
        if (existing.allocations.any { it.reversedOnEpochDay == null && netRecovered(it.id) > 0L }) {
            error("Funding still has a recovery")
        }
        val previous = existing.allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        replaceFunding(
            existing.copy(
                reversedOnEpochDay = reversedOnEpochDay,
                allocations = existing.allocations.map { it.copy(reversedOnEpochDay = reversedOnEpochDay) },
            ),
        )
        audits += audit(
            "FUNDING",
            existing.id,
            "REVERSAL",
            previous,
            0L,
            existing.fundedOnEpochDay,
            reversedOnEpochDay,
            changedAtEpochMillis,
        )
        return existing.id
    }

    override suspend fun recordRecovery(write: RecoveryWrite): Long {
        recoveryCalls += 1
        for (line in write.allocations) {
            val allocation = findFundingAllocation(line.fundingAllocationId)
                ?: error("Funding allocation ${line.fundingAllocationId} was not found")
            val recoverable = AgentFundBalances.recoverable(
                allocation.amountPaise,
                allocation.reversedOnEpochDay != null,
                netRecovered(allocation.id),
            )
            if (line.amountPaise > recoverable) {
                error("Recovery exceeds the recoverable amount")
            }
        }
        val id = nextRecoveryId++
        val allocations = write.allocations.map { line ->
            val fundingAllocation = findFundingAllocation(line.fundingAllocationId)
            RecoveryAllocation(
                id = nextRecoveryAllocationId++,
                recoveryId = id,
                fundingAllocationId = line.fundingAllocationId,
                installmentId = fundingAllocation?.installmentId ?: 0L,
                accountNumber = fundingAllocation?.accountNumber ?: "",
                installmentNumber = fundingAllocation?.installmentNumber ?: 0,
                amountPaise = line.amountPaise,
                reversedOnEpochDay = null,
            )
        }
        recoveries += AgentRecovery(
            id = id,
            customerId = write.customerId,
            customerName = customerName(allocations.firstOrNull()?.installmentId),
            recoveredOnEpochDay = write.recoveredOnEpochDay,
            createdAtEpochMillis = write.createdAtEpochMillis,
            reversedOnEpochDay = null,
            allocations = allocations,
        )
        return id
    }

    override suspend fun findRecovery(id: Long): AgentRecovery? = recoveries.firstOrNull { it.id == id }

    override suspend fun correctRecovery(write: RecoveryCorrectionWrite): Long {
        val existing = findRecovery(write.recoveryId) ?: error("Recovery ${write.recoveryId} was not found")
        val previous = existing.allocations.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise }
        val updated = existing.allocations.map { allocation ->
            val next = write.amounts[allocation.id]
            if (next == null || allocation.reversedOnEpochDay != null) {
                allocation
            } else {
                val fundingAllocation = findFundingAllocation(allocation.fundingAllocationId)
                    ?: error("Funding allocation was not found")
                val others = netRecovered(fundingAllocation.id) - allocation.amountPaise
                val room = AgentFundBalances.recoverable(
                    fundingAllocation.amountPaise,
                    fundingAllocation.reversedOnEpochDay != null,
                    others,
                )
                if (next > room) {
                    error("Recovery exceeds the recoverable amount")
                }
                allocation.copy(amountPaise = next)
            }
        }
        replaceRecovery(existing.copy(recoveredOnEpochDay = write.recoveredOnEpochDay, allocations = updated))
        audits += audit(
            "RECOVERY",
            existing.id,
            "CORRECTION",
            previous,
            updated.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise },
            existing.recoveredOnEpochDay,
            write.recoveredOnEpochDay,
            write.changedAtEpochMillis,
        )
        return existing.id
    }

    override suspend fun reverseRecoveryAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long {
        val allocation = recoveries.flatMap { it.allocations }.firstOrNull { it.id == allocationId }
            ?: error("Recovery allocation $allocationId was not found")
        if (allocation.reversedOnEpochDay != null) {
            error("Allocation $allocationId is already reversed")
        }
        val recovery = findRecovery(allocation.recoveryId) ?: error("Recovery was not found")
        val allocations = recovery.allocations.map {
            if (it.id == allocationId) it.copy(reversedOnEpochDay = reversedOnEpochDay) else it
        }
        val recoveryReversed = if (allocations.all { it.reversedOnEpochDay != null }) {
            reversedOnEpochDay
        } else {
            recovery.reversedOnEpochDay
        }
        replaceRecovery(recovery.copy(reversedOnEpochDay = recoveryReversed, allocations = allocations))
        audits += audit(
            "RECOVERY",
            recovery.id,
            "REVERSAL",
            allocation.amountPaise,
            0L,
            recovery.recoveredOnEpochDay,
            reversedOnEpochDay,
            changedAtEpochMillis,
        )
        return recovery.id
    }

    override suspend fun reverseRecovery(
        recoveryId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long {
        val existing = findRecovery(recoveryId) ?: error("Recovery $recoveryId was not found")
        val previous = existing.allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        replaceRecovery(
            existing.copy(
                reversedOnEpochDay = reversedOnEpochDay,
                allocations = existing.allocations.map { it.copy(reversedOnEpochDay = reversedOnEpochDay) },
            ),
        )
        audits += audit(
            "RECOVERY",
            existing.id,
            "REVERSAL",
            previous,
            0L,
            existing.recoveredOnEpochDay,
            reversedOnEpochDay,
            changedAtEpochMillis,
        )
        return existing.id
    }

    override suspend fun fundingAudits(fundingId: Long): List<AgentFundAudit> {
        return audits.filter { it.subjectType == "FUNDING" && it.subjectId == fundingId }
    }

    override suspend fun recoveryAudits(recoveryId: Long): List<AgentFundAudit> {
        return audits.filter { it.subjectType == "RECOVERY" && it.subjectId == recoveryId }
    }

    override suspend fun outstanding(): List<OutstandingFunding> {
        return fundings.flatMap { funding ->
            funding.allocations.mapNotNull { allocation ->
                val recovered = netRecovered(allocation.id)
                val recoverable = AgentFundBalances.recoverable(
                    allocation.amountPaise,
                    allocation.reversedOnEpochDay != null,
                    recovered,
                )
                if (recoverable <= 0L) {
                    null
                } else {
                    OutstandingFunding(
                        fundingAllocationId = allocation.id,
                        fundingId = funding.id,
                        customerId = funding.customerId,
                        customerName = funding.customerName,
                        accountNumber = allocation.accountNumber,
                        installmentNumber = allocation.installmentNumber,
                        dueEpochDay = allocation.dueEpochDay,
                        fundedPaise = allocation.amountPaise,
                        recoveredPaise = recovered,
                        recoverablePaise = recoverable,
                    )
                }
            }
        }
    }

    override suspend fun fundings(customerId: Long): List<AgentFunding> {
        return fundings.filter { it.customerId == customerId }.sortedBy { it.id }
    }

    override suspend fun recoveries(customerId: Long): List<AgentRecovery> {
        return recoveries.filter { it.customerId == customerId }.sortedBy { it.id }
    }

    override suspend fun summary(fromEpochDay: Long, toEpochDay: Long): AgentFundPeriodSummary {
        val funded = fundings.flatMap { funding -> funding.allocations.map { funding to it } }
            .filter { (funding, allocation) ->
                funding.fundedOnEpochDay in fromEpochDay until toEpochDay &&
                    (allocation.reversedOnEpochDay == null || allocation.reversedOnEpochDay !in fromEpochDay until toEpochDay)
            }
            .sumOf { it.second.amountPaise }
        val recovered = recoveries.flatMap { recovery -> recovery.allocations.map { recovery to it } }
            .filter { (recovery, allocation) ->
                recovery.recoveredOnEpochDay in fromEpochDay until toEpochDay &&
                    (allocation.reversedOnEpochDay == null || allocation.reversedOnEpochDay !in fromEpochDay until toEpochDay)
            }
            .sumOf { it.second.amountPaise }
        val reversedFunding = fundings.flatMap { it.allocations }
            .filter { it.reversedOnEpochDay != null && it.reversedOnEpochDay in fromEpochDay until toEpochDay }
            .sumOf { it.amountPaise }
        val reversedRecovery = recoveries.flatMap { it.allocations }
            .filter { it.reversedOnEpochDay != null && it.reversedOnEpochDay in fromEpochDay until toEpochDay }
            .sumOf { it.amountPaise }
        return AgentFundPeriodSummary(funded, recovered, reversedFunding + reversedRecovery)
    }

    private suspend fun customerName(installmentId: Long?): String {
        return installmentId?.let { installments.findById(it)?.customerName }.orEmpty()
    }

    private fun replaceFunding(funding: AgentFunding) {
        fundings.removeAll { it.id == funding.id }
        fundings += funding
    }

    private fun replaceRecovery(recovery: AgentRecovery) {
        recoveries.removeAll { it.id == recovery.id }
        recoveries += recovery
    }

    private fun audit(
        subjectType: String,
        subjectId: Long,
        changeType: String,
        previousAmount: Long,
        newAmount: Long,
        previousDay: Long,
        newDay: Long,
        changedAt: Long,
    ): AgentFundAudit {
        return AgentFundAudit(
            id = nextAuditId++,
            subjectType = subjectType,
            subjectId = subjectId,
            changeType = changeType,
            previousAmountPaise = previousAmount,
            newAmountPaise = newAmount,
            previousEpochDay = previousDay,
            newEpochDay = newDay,
            changedAtEpochMillis = changedAt,
        )
    }
}
