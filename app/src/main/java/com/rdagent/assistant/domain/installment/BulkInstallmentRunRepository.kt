package com.rdagent.assistant.domain.installment

interface BulkInstallmentRunRepository {
    suspend fun find(year: Int, month: Int): BulkInstallmentRun?

    suspend fun place(
        year: Int,
        month: Int,
        writes: List<InstallmentWrite>,
        createdAtEpochMillis: Long,
    ): List<Long>
}
