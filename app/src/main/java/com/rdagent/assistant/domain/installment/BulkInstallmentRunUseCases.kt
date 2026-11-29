package com.rdagent.assistant.domain.installment

import com.rdagent.assistant.domain.account.RdAccountRepository
import com.rdagent.assistant.domain.account.RdAccountStatus

class PreviewBulkInstallmentRunUseCase(
    private val accounts: RdAccountRepository,
    private val installments: InstallmentRepository,
    private val runs: BulkInstallmentRunRepository,
) {
    suspend operator fun invoke(year: Int, month: Int): PreviewBulkResult {
        val window = BulkMonth.window(year, month) ?: return PreviewBulkResult.InvalidMonth
        val lines = accounts.search("", RdAccountStatus.Active)
            .sortedBy { it.accountNumber }
            .map { account ->
                val existing = installments.listForAccount(account.id)
                val skipped = existing.any { it.dueEpochDay in window.firstDay..window.lastDay }
                val highest = existing.maxOfOrNull { it.installmentNumber } ?: 0
                BulkAccountLine(
                    accountId = account.id,
                    accountNumber = account.accountNumber,
                    customerName = account.customerName,
                    included = !skipped,
                    nextNumber = highest + 1,
                    amountPaise = account.installmentPaise,
                    dueEpochDay = window.lastDay,
                )
            }
        return PreviewBulkResult.Ready(
            BulkRunPreview(
                year = year,
                month = month,
                dueEpochDay = window.lastDay,
                runExists = runs.find(year, month) != null,
                accounts = lines,
            ),
        )
    }
}

class PlaceBulkInstallmentRunUseCase(
    private val preview: PreviewBulkInstallmentRunUseCase,
    private val runs: BulkInstallmentRunRepository,
) {
    suspend operator fun invoke(
        year: Int,
        month: Int,
        createdAtEpochMillis: Long = System.currentTimeMillis(),
    ): PlaceBulkResult {
        val ready = when (val result = preview(year, month)) {
            PreviewBulkResult.InvalidMonth -> return PlaceBulkResult.InvalidMonth
            is PreviewBulkResult.Ready -> result.preview
        }
        if (ready.runExists) {
            return PlaceBulkResult.AlreadyPlaced
        }
        val included = ready.accounts.filter { it.included }
        if (included.isEmpty()) {
            return PlaceBulkResult.NothingToAdd
        }
        val ids = runs.place(
            year = year,
            month = month,
            writes = included.map { line ->
                InstallmentWrite(
                    accountId = line.accountId,
                    installmentNumber = line.nextNumber,
                    dueEpochDay = line.dueEpochDay,
                    amountPaise = line.amountPaise,
                    status = InstallmentStatus.Pending,
                )
            },
            createdAtEpochMillis = createdAtEpochMillis,
        )
        return PlaceBulkResult.Saved(ids)
    }
}
