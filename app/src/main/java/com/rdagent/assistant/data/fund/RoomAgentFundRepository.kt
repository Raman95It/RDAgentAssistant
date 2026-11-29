package com.rdagent.assistant.data.fund

import com.rdagent.assistant.data.db.AgentFundAuditEntity
import com.rdagent.assistant.data.db.AgentFundDao
import com.rdagent.assistant.data.db.AgentFundingAllocationEntity
import com.rdagent.assistant.data.db.AgentFundingEntity
import com.rdagent.assistant.data.db.AgentRecoveryAllocationEntity
import com.rdagent.assistant.data.db.AgentRecoveryEntity
import com.rdagent.assistant.domain.fund.AgentFundAudit
import com.rdagent.assistant.domain.fund.AgentFundPeriodSummary
import com.rdagent.assistant.domain.fund.AgentFundRepository
import com.rdagent.assistant.domain.fund.AgentFunding
import com.rdagent.assistant.domain.fund.AgentRecovery
import com.rdagent.assistant.domain.fund.FundingAllocation
import com.rdagent.assistant.domain.fund.FundingCorrectionWrite
import com.rdagent.assistant.domain.fund.FundingWrite
import com.rdagent.assistant.domain.fund.OutstandingFunding
import com.rdagent.assistant.domain.fund.RecoveryAllocation
import com.rdagent.assistant.domain.fund.RecoveryCorrectionWrite
import com.rdagent.assistant.domain.fund.RecoveryWrite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomAgentFundRepository @Inject constructor(
    private val funds: AgentFundDao,
) : AgentFundRepository {
    override suspend fun netRecovered(fundingAllocationId: Long): Long = withContext(Dispatchers.IO) {
        funds.netRecovered(fundingAllocationId)
    }

    override suspend fun findFundingAllocation(id: Long): FundingAllocation? = withContext(Dispatchers.IO) {
        funds.findFundingAllocation(id)?.toAllocation()
    }

    override suspend fun recordFunding(write: FundingWrite): Long = withContext(Dispatchers.IO) {
        funds.recordFunding(
            AgentFundingEntity(
                customerId = write.customerId,
                fundedOnEpochDay = write.fundedOnEpochDay,
                createdAtEpochMillis = write.createdAtEpochMillis,
                reversedOnEpochDay = null,
            ),
            write.allocations.map {
                AgentFundingAllocationEntity(
                    fundingId = 0,
                    installmentId = it.installmentId,
                    amountPaise = it.amountPaise,
                    reversedOnEpochDay = null,
                )
            },
        )
    }

    override suspend fun findFunding(id: Long): AgentFunding? = withContext(Dispatchers.IO) {
        funds.findFunding(id)?.toFunding()
    }

    override suspend fun correctFunding(write: FundingCorrectionWrite): Long = withContext(Dispatchers.IO) {
        val existing = funds.findFunding(write.fundingId) ?: error("Funding ${write.fundingId} was not found")
        val allocations = funds.allocationsForFunding(existing.id)
        val previous = allocations.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise }
        val updated = allocations.map { allocation ->
            val next = write.amounts[allocation.id]
            if (next == null || allocation.reversedOnEpochDay != null) allocation else allocation.copy(amountPaise = next)
        }
        val newAmount = updated.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise }
        funds.correctFunding(
            existing.copy(fundedOnEpochDay = write.fundedOnEpochDay),
            updated,
            audit("FUNDING", existing.id, "CORRECTION", previous, newAmount, existing.fundedOnEpochDay, write.fundedOnEpochDay, write.changedAtEpochMillis),
        )
        existing.id
    }

    override suspend fun reverseFundingAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long = withContext(Dispatchers.IO) {
        val allocation = funds.findFundingAllocation(allocationId) ?: error("Allocation $allocationId was not found")
        val funding = funds.findFunding(allocation.fundingId) ?: error("Funding was not found")
        val siblings = funds.allocationsForFunding(funding.id).map {
            if (it.id == allocationId) it.copy(reversedOnEpochDay = reversedOnEpochDay) else it
        }
        val fundingReversed = if (siblings.all { it.reversedOnEpochDay != null }) reversedOnEpochDay else funding.reversedOnEpochDay
        funds.reverseFundingAllocation(
            allocation.copy(reversedOnEpochDay = reversedOnEpochDay),
            funding.copy(reversedOnEpochDay = fundingReversed),
            audit("FUNDING", funding.id, "REVERSAL", allocation.amountPaise, 0, funding.fundedOnEpochDay, reversedOnEpochDay, changedAtEpochMillis),
        )
        funding.id
    }

    override suspend fun reverseFunding(
        fundingId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long = withContext(Dispatchers.IO) {
        val funding = funds.findFunding(fundingId) ?: error("Funding $fundingId was not found")
        val allocations = funds.allocationsForFunding(funding.id)
        val previous = allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        funds.reverseFunding(
            funding.copy(reversedOnEpochDay = reversedOnEpochDay),
            allocations.map { it.copy(reversedOnEpochDay = reversedOnEpochDay) },
            audit("FUNDING", funding.id, "REVERSAL", previous, 0, funding.fundedOnEpochDay, reversedOnEpochDay, changedAtEpochMillis),
        )
        funding.id
    }

    override suspend fun recordRecovery(write: RecoveryWrite): Long = withContext(Dispatchers.IO) {
        funds.recordRecovery(
            AgentRecoveryEntity(
                customerId = write.customerId,
                recoveredOnEpochDay = write.recoveredOnEpochDay,
                createdAtEpochMillis = write.createdAtEpochMillis,
                reversedOnEpochDay = null,
            ),
            write.allocations.map {
                AgentRecoveryAllocationEntity(
                    recoveryId = 0,
                    fundingAllocationId = it.fundingAllocationId,
                    amountPaise = it.amountPaise,
                    reversedOnEpochDay = null,
                )
            },
        )
    }

    override suspend fun findRecovery(id: Long): AgentRecovery? = withContext(Dispatchers.IO) {
        funds.findRecovery(id)?.toRecovery()
    }

    override suspend fun correctRecovery(write: RecoveryCorrectionWrite): Long = withContext(Dispatchers.IO) {
        val existing = funds.findRecovery(write.recoveryId) ?: error("Recovery ${write.recoveryId} was not found")
        val allocations = funds.allocationsForRecovery(existing.id)
        val previous = allocations.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise }
        val updated = allocations.map { allocation ->
            val next = write.amounts[allocation.id]
            if (next == null || allocation.reversedOnEpochDay != null) allocation else allocation.copy(amountPaise = next)
        }
        funds.correctRecovery(
            existing.copy(recoveredOnEpochDay = write.recoveredOnEpochDay),
            updated,
            audit(
                "RECOVERY",
                existing.id,
                "CORRECTION",
                previous,
                updated.filter { write.amounts.containsKey(it.id) }.sumOf { it.amountPaise },
                existing.recoveredOnEpochDay,
                write.recoveredOnEpochDay,
                write.changedAtEpochMillis,
            ),
        )
        existing.id
    }

    override suspend fun reverseRecoveryAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long = withContext(Dispatchers.IO) {
        val allocation = funds.findRecoveryAllocation(allocationId) ?: error("Allocation $allocationId was not found")
        val recovery = funds.findRecovery(allocation.recoveryId) ?: error("Recovery was not found")
        val siblings = funds.allocationsForRecovery(recovery.id).map {
            if (it.id == allocationId) it.copy(reversedOnEpochDay = reversedOnEpochDay) else it
        }
        val recoveryReversed = if (siblings.all { it.reversedOnEpochDay != null }) reversedOnEpochDay else recovery.reversedOnEpochDay
        funds.reverseRecoveryAllocation(
            allocation.copy(reversedOnEpochDay = reversedOnEpochDay),
            recovery.copy(reversedOnEpochDay = recoveryReversed),
            audit("RECOVERY", recovery.id, "REVERSAL", allocation.amountPaise, 0, recovery.recoveredOnEpochDay, reversedOnEpochDay, changedAtEpochMillis),
        )
        recovery.id
    }

    override suspend fun reverseRecovery(
        recoveryId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long = withContext(Dispatchers.IO) {
        val recovery = funds.findRecovery(recoveryId) ?: error("Recovery $recoveryId was not found")
        val allocations = funds.allocationsForRecovery(recovery.id)
        val previous = allocations.filter { it.reversedOnEpochDay == null }.sumOf { it.amountPaise }
        funds.reverseRecovery(
            recovery.copy(reversedOnEpochDay = reversedOnEpochDay),
            allocations.map { it.copy(reversedOnEpochDay = reversedOnEpochDay) },
            audit("RECOVERY", recovery.id, "REVERSAL", previous, 0, recovery.recoveredOnEpochDay, reversedOnEpochDay, changedAtEpochMillis),
        )
        recovery.id
    }

    override suspend fun fundingAudits(fundingId: Long): List<AgentFundAudit> = withContext(Dispatchers.IO) {
        funds.audits("FUNDING", fundingId).map { it.toAudit() }
    }

    override suspend fun recoveryAudits(recoveryId: Long): List<AgentFundAudit> = withContext(Dispatchers.IO) {
        funds.audits("RECOVERY", recoveryId).map { it.toAudit() }
    }

    override suspend fun outstanding(): List<OutstandingFunding> = withContext(Dispatchers.IO) {
        funds.allFundingAllocations().mapNotNull { allocation ->
            val funding = funds.findFunding(allocation.fundingId) ?: return@mapNotNull null
            val recovered = funds.netRecovered(allocation.id)
            val recoverable = if (allocation.reversedOnEpochDay != null) 0L else allocation.amountPaise - recovered
            if (recoverable <= 0L) {
                null
            } else {
                val row = funds.installmentRow(allocation.installmentId)
                OutstandingFunding(
                    fundingAllocationId = allocation.id,
                    fundingId = funding.id,
                    customerId = funding.customerId,
                    customerName = row?.customerName ?: "",
                    accountNumber = row?.accountNumber ?: "",
                    installmentNumber = row?.installmentNumber ?: 0,
                    dueEpochDay = row?.dueEpochDay ?: 0L,
                    fundedPaise = allocation.amountPaise,
                    recoveredPaise = recovered,
                    recoverablePaise = recoverable,
                )
            }
        }
    }

    override suspend fun fundings(customerId: Long): List<AgentFunding> = withContext(Dispatchers.IO) {
        funds.fundingsForCustomer(customerId).map { it.toFunding() }
    }

    override suspend fun recoveries(customerId: Long): List<AgentRecovery> = withContext(Dispatchers.IO) {
        funds.recoveriesForCustomer(customerId).map { it.toRecovery() }
    }

    override suspend fun summary(fromEpochDay: Long, toEpochDay: Long): AgentFundPeriodSummary = withContext(Dispatchers.IO) {
        AgentFundPeriodSummary(
            fundedPaise = funds.fundedBetween(fromEpochDay, toEpochDay),
            recoveredPaise = funds.recoveredBetween(fromEpochDay, toEpochDay),
            reversedPaise = funds.fundingReversedBetween(fromEpochDay, toEpochDay) +
                funds.recoveryReversedBetween(fromEpochDay, toEpochDay),
        )
    }

    private suspend fun AgentFundingEntity.toFunding(): AgentFunding {
        val allocations = funds.allocationsForFunding(id).map { it.toAllocation() }
        val name = allocations.firstNotNullOfOrNull { funds.installmentRow(it.installmentId)?.customerName }.orEmpty()
        return AgentFunding(id, customerId, name, fundedOnEpochDay, createdAtEpochMillis, reversedOnEpochDay, allocations)
    }

    private suspend fun AgentFundingAllocationEntity.toAllocation(): FundingAllocation {
        val row = funds.installmentRow(installmentId)
        return FundingAllocation(
            id = id,
            fundingId = fundingId,
            installmentId = installmentId,
            accountNumber = row?.accountNumber ?: "",
            installmentNumber = row?.installmentNumber ?: 0,
            dueEpochDay = row?.dueEpochDay ?: 0L,
            amountPaise = amountPaise,
            reversedOnEpochDay = reversedOnEpochDay,
        )
    }

    private suspend fun AgentRecoveryEntity.toRecovery(): AgentRecovery {
        val allocations = funds.allocationsForRecovery(id).map { allocation ->
            val fundingAllocation = funds.findFundingAllocation(allocation.fundingAllocationId)
            val row = fundingAllocation?.let { funds.installmentRow(it.installmentId) }
            RecoveryAllocation(
                id = allocation.id,
                recoveryId = allocation.recoveryId,
                fundingAllocationId = allocation.fundingAllocationId,
                installmentId = fundingAllocation?.installmentId ?: 0L,
                accountNumber = row?.accountNumber ?: "",
                installmentNumber = row?.installmentNumber ?: 0,
                amountPaise = allocation.amountPaise,
                reversedOnEpochDay = allocation.reversedOnEpochDay,
            )
        }
        val name = allocations.firstNotNullOfOrNull { funds.installmentRow(it.installmentId)?.customerName }.orEmpty()
        return AgentRecovery(id, customerId, name, recoveredOnEpochDay, createdAtEpochMillis, reversedOnEpochDay, allocations)
    }

    private fun AgentFundAuditEntity.toAudit(): AgentFundAudit {
        return AgentFundAudit(
            id, subjectType, subjectId, changeType, previousAmountPaise, newAmountPaise,
            previousEpochDay, newEpochDay, changedAtEpochMillis,
        )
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
    ): AgentFundAuditEntity {
        return AgentFundAuditEntity(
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
