package com.rdagent.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

data class FundingInstallmentRow(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
)

@Dao
interface AgentFundDao {
    @Insert
    suspend fun insertFunding(entity: AgentFundingEntity): Long

    @Insert
    suspend fun insertFundingAllocation(entity: AgentFundingAllocationEntity): Long

    @Insert
    suspend fun insertRecovery(entity: AgentRecoveryEntity): Long

    @Insert
    suspend fun insertRecoveryAllocation(entity: AgentRecoveryAllocationEntity): Long

    @Insert
    suspend fun insertAudit(entity: AgentFundAuditEntity): Long

    @Update
    suspend fun updateFunding(entity: AgentFundingEntity)

    @Update
    suspend fun updateFundingAllocation(entity: AgentFundingAllocationEntity)

    @Update
    suspend fun updateRecovery(entity: AgentRecoveryEntity)

    @Update
    suspend fun updateRecoveryAllocation(entity: AgentRecoveryAllocationEntity)

    @Query("SELECT * FROM agent_funding WHERE id = :id")
    suspend fun findFunding(id: Long): AgentFundingEntity?

    @Query("SELECT * FROM agent_funding_allocation WHERE id = :id")
    suspend fun findFundingAllocation(id: Long): AgentFundingAllocationEntity?

    @Query("SELECT * FROM agent_funding_allocation WHERE fundingId = :fundingId ORDER BY id")
    suspend fun allocationsForFunding(fundingId: Long): List<AgentFundingAllocationEntity>

    @Query("SELECT * FROM agent_recovery WHERE id = :id")
    suspend fun findRecovery(id: Long): AgentRecoveryEntity?

    @Query("SELECT * FROM agent_recovery_allocation WHERE id = :id")
    suspend fun findRecoveryAllocation(id: Long): AgentRecoveryAllocationEntity?

    @Query("SELECT * FROM agent_recovery_allocation WHERE recoveryId = :recoveryId ORDER BY id")
    suspend fun allocationsForRecovery(recoveryId: Long): List<AgentRecoveryAllocationEntity>

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0) FROM agent_recovery_allocation
        WHERE fundingAllocationId = :fundingAllocationId AND reversedOnEpochDay IS NULL
        """,
    )
    suspend fun netRecovered(fundingAllocationId: Long): Long

    @Query(
        """
        SELECT installment.id AS id, rd_account.customerId AS customerId, customer.name AS customerName,
               rd_account.accountNumber AS accountNumber, installment.installmentNumber AS installmentNumber,
               installment.dueEpochDay AS dueEpochDay
        FROM installment
        INNER JOIN rd_account ON rd_account.id = installment.accountId
        INNER JOIN customer ON customer.id = rd_account.customerId
        WHERE installment.id = :id
        """,
    )
    suspend fun installmentRow(id: Long): FundingInstallmentRow?

    @Query("SELECT * FROM agent_funding WHERE customerId = :customerId ORDER BY fundedOnEpochDay, id")
    suspend fun fundingsForCustomer(customerId: Long): List<AgentFundingEntity>

    @Query("SELECT * FROM agent_recovery WHERE customerId = :customerId ORDER BY recoveredOnEpochDay, id")
    suspend fun recoveriesForCustomer(customerId: Long): List<AgentRecoveryEntity>

    @Query("SELECT * FROM agent_funding_allocation")
    suspend fun allFundingAllocations(): List<AgentFundingAllocationEntity>

    @Query(
        """
        SELECT * FROM agent_fund_audit
        WHERE subjectType = :subjectType AND subjectId = :subjectId
        ORDER BY id
        """,
    )
    suspend fun audits(subjectType: String, subjectId: Long): List<AgentFundAuditEntity>

    @Query(
        """
        SELECT COALESCE(SUM(agent_funding_allocation.amountPaise), 0)
        FROM agent_funding_allocation
        INNER JOIN agent_funding ON agent_funding.id = agent_funding_allocation.fundingId
        WHERE agent_funding.fundedOnEpochDay >= :fromDay
            AND agent_funding.fundedOnEpochDay < :toDay
            AND (
                agent_funding_allocation.reversedOnEpochDay IS NULL
                OR agent_funding_allocation.reversedOnEpochDay < :fromDay
                OR agent_funding_allocation.reversedOnEpochDay >= :toDay
            )
        """,
    )
    suspend fun fundedBetween(fromDay: Long, toDay: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(agent_recovery_allocation.amountPaise), 0)
        FROM agent_recovery_allocation
        INNER JOIN agent_recovery ON agent_recovery.id = agent_recovery_allocation.recoveryId
        WHERE agent_recovery.recoveredOnEpochDay >= :fromDay
            AND agent_recovery.recoveredOnEpochDay < :toDay
            AND (
                agent_recovery_allocation.reversedOnEpochDay IS NULL
                OR agent_recovery_allocation.reversedOnEpochDay < :fromDay
                OR agent_recovery_allocation.reversedOnEpochDay >= :toDay
            )
        """,
    )
    suspend fun recoveredBetween(fromDay: Long, toDay: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0) FROM agent_funding_allocation
        WHERE reversedOnEpochDay >= :fromDay AND reversedOnEpochDay < :toDay
        """,
    )
    suspend fun fundingReversedBetween(fromDay: Long, toDay: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0) FROM agent_recovery_allocation
        WHERE reversedOnEpochDay >= :fromDay AND reversedOnEpochDay < :toDay
        """,
    )
    suspend fun recoveryReversedBetween(fromDay: Long, toDay: Long): Long

    @Transaction
    suspend fun recordFunding(
        funding: AgentFundingEntity,
        allocations: List<AgentFundingAllocationEntity>,
    ): Long {
        val id = insertFunding(funding)
        allocations.forEach { insertFundingAllocation(it.copy(fundingId = id)) }
        return id
    }

    @Transaction
    suspend fun correctFunding(
        funding: AgentFundingEntity,
        allocations: List<AgentFundingAllocationEntity>,
        audit: AgentFundAuditEntity,
    ) {
        allocations.forEach { allocation ->
            if (allocation.reversedOnEpochDay == null) {
                val recovered = netRecovered(allocation.id)
                if (allocation.amountPaise < recovered) {
                    error("Funding amount is below the recovered amount")
                }
            }
        }
        updateFunding(funding)
        allocations.forEach { updateFundingAllocation(it) }
        insertAudit(audit)
    }

    @Transaction
    suspend fun reverseFundingAllocation(
        allocation: AgentFundingAllocationEntity,
        funding: AgentFundingEntity,
        audit: AgentFundAuditEntity,
    ) {
        val stored = findFundingAllocation(allocation.id) ?: error("Allocation ${allocation.id} was not found")
        if (netRecovered(stored.id) > 0L) {
            error("Funding still has a recovery")
        }
        updateFundingAllocation(allocation)
        updateFunding(funding)
        insertAudit(audit)
    }

    @Transaction
    suspend fun reverseFunding(
        funding: AgentFundingEntity,
        allocations: List<AgentFundingAllocationEntity>,
        audit: AgentFundAuditEntity,
    ) {
        allocations.forEach { allocation ->
            val stored = findFundingAllocation(allocation.id)
            if (stored != null && stored.reversedOnEpochDay == null && netRecovered(stored.id) > 0L) {
                error("Funding still has a recovery")
            }
        }
        updateFunding(funding)
        allocations.forEach { updateFundingAllocation(it) }
        insertAudit(audit)
    }

    @Transaction
    suspend fun recordRecovery(
        recovery: AgentRecoveryEntity,
        allocations: List<AgentRecoveryAllocationEntity>,
    ): Long {
        allocations.forEach { allocation ->
            val fundingAllocation = findFundingAllocation(allocation.fundingAllocationId)
                ?: error("Funding allocation ${allocation.fundingAllocationId} was not found")
            val recovered = netRecovered(fundingAllocation.id)
            val recoverable = if (fundingAllocation.reversedOnEpochDay != null) {
                0L
            } else {
                fundingAllocation.amountPaise - recovered
            }
            if (allocation.amountPaise > recoverable) {
                error("Recovery exceeds the recoverable amount")
            }
        }
        val id = insertRecovery(recovery)
        allocations.forEach { insertRecoveryAllocation(it.copy(recoveryId = id)) }
        return id
    }

    @Transaction
    suspend fun correctRecovery(
        recovery: AgentRecoveryEntity,
        allocations: List<AgentRecoveryAllocationEntity>,
        audit: AgentFundAuditEntity,
    ) {
        allocations.forEach { allocation ->
            if (allocation.reversedOnEpochDay == null) {
                val fundingAllocation = findFundingAllocation(allocation.fundingAllocationId)
                    ?: error("Funding allocation was not found")
                val current = findRecoveryAllocation(allocation.id)?.amountPaise ?: 0L
                val others = netRecovered(fundingAllocation.id) - current
                val room = if (fundingAllocation.reversedOnEpochDay != null) 0L else fundingAllocation.amountPaise - others
                if (allocation.amountPaise > room) {
                    error("Recovery exceeds the recoverable amount")
                }
            }
        }
        updateRecovery(recovery)
        allocations.forEach { updateRecoveryAllocation(it) }
        insertAudit(audit)
    }

    @Transaction
    suspend fun reverseRecoveryAllocation(
        allocation: AgentRecoveryAllocationEntity,
        recovery: AgentRecoveryEntity,
        audit: AgentFundAuditEntity,
    ) {
        updateRecoveryAllocation(allocation)
        updateRecovery(recovery)
        insertAudit(audit)
    }

    @Transaction
    suspend fun reverseRecovery(
        recovery: AgentRecoveryEntity,
        allocations: List<AgentRecoveryAllocationEntity>,
        audit: AgentFundAuditEntity,
    ) {
        updateRecovery(recovery)
        allocations.forEach { updateRecoveryAllocation(it) }
        insertAudit(audit)
    }
}
