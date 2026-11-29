package com.rdagent.assistant.domain.fund

interface AgentFundRepository {
    suspend fun netRecovered(fundingAllocationId: Long): Long

    suspend fun findFundingAllocation(id: Long): FundingAllocation?

    suspend fun recordFunding(write: FundingWrite): Long

    suspend fun findFunding(id: Long): AgentFunding?

    suspend fun correctFunding(write: FundingCorrectionWrite): Long

    suspend fun reverseFundingAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long

    suspend fun reverseFunding(
        fundingId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long

    suspend fun recordRecovery(write: RecoveryWrite): Long

    suspend fun findRecovery(id: Long): AgentRecovery?

    suspend fun correctRecovery(write: RecoveryCorrectionWrite): Long

    suspend fun reverseRecoveryAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long

    suspend fun reverseRecovery(
        recoveryId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long

    suspend fun fundingAudits(fundingId: Long): List<AgentFundAudit>

    suspend fun recoveryAudits(recoveryId: Long): List<AgentFundAudit>

    suspend fun outstanding(): List<OutstandingFunding>

    suspend fun fundings(customerId: Long): List<AgentFunding>

    suspend fun recoveries(customerId: Long): List<AgentRecovery>

    suspend fun summary(fromEpochDay: Long, toEpochDay: Long): AgentFundPeriodSummary
}
