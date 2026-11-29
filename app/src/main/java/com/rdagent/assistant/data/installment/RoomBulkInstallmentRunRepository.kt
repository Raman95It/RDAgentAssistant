package com.rdagent.assistant.data.installment

import com.rdagent.assistant.data.db.BulkInstallmentRunDao
import com.rdagent.assistant.data.db.BulkInstallmentRunEntity
import com.rdagent.assistant.data.db.InstallmentEntity
import com.rdagent.assistant.domain.installment.BulkInstallmentRun
import com.rdagent.assistant.domain.installment.BulkInstallmentRunRepository
import com.rdagent.assistant.domain.installment.BulkMonth
import com.rdagent.assistant.domain.installment.InstallmentWrite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomBulkInstallmentRunRepository @Inject constructor(
    private val runs: BulkInstallmentRunDao,
) : BulkInstallmentRunRepository {
    override suspend fun find(year: Int, month: Int): BulkInstallmentRun? = withContext(Dispatchers.IO) {
        runs.find(year, month)?.toRun()
    }

    override suspend fun place(
        year: Int,
        month: Int,
        writes: List<InstallmentWrite>,
        createdAtEpochMillis: Long,
    ): List<Long> = withContext(Dispatchers.IO) {
        val window = BulkMonth.window(year, month)
            ?: error("Bulk run $year-$month is not a valid month")
        runs.place(
            year = year,
            month = month,
            firstDay = window.firstDay,
            lastDay = window.lastDay,
            createdAtEpochMillis = createdAtEpochMillis,
            installments = writes.map { it.toEntity() },
        )
    }
}

private fun BulkInstallmentRunEntity.toRun(): BulkInstallmentRun {
    return BulkInstallmentRun(
        id = id,
        year = year,
        month = month,
        createdAtEpochMillis = createdAtEpochMillis,
    )
}

private fun InstallmentWrite.toEntity(): InstallmentEntity {
    return InstallmentEntity(
        accountId = accountId,
        installmentNumber = installmentNumber,
        dueEpochDay = dueEpochDay,
        amountPaise = amountPaise,
        status = status.stored(),
    )
}
