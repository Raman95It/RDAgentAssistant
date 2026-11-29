package com.rdagent.assistant.domain.installment

import java.time.YearMonth

data class BulkMonthWindow(
    val firstDay: Long,
    val lastDay: Long,
)

data class BulkInstallmentRun(
    val id: Long,
    val year: Int,
    val month: Int,
    val createdAtEpochMillis: Long,
)

data class BulkAccountLine(
    val accountId: Long,
    val accountNumber: String,
    val customerName: String,
    val included: Boolean,
    val nextNumber: Int,
    val amountPaise: Long,
    val dueEpochDay: Long,
)

data class BulkRunPreview(
    val year: Int,
    val month: Int,
    val dueEpochDay: Long,
    val runExists: Boolean,
    val accounts: List<BulkAccountLine>,
) {
    val canConfirm: Boolean
        get() = !runExists && accounts.any { it.included }
}

sealed interface PreviewBulkResult {
    data class Ready(val preview: BulkRunPreview) : PreviewBulkResult

    data object InvalidMonth : PreviewBulkResult
}

sealed interface PlaceBulkResult {
    data class Saved(val installmentIds: List<Long>) : PlaceBulkResult

    data object InvalidMonth : PlaceBulkResult

    data object AlreadyPlaced : PlaceBulkResult

    data object NothingToAdd : PlaceBulkResult
}

object BulkMonth {
    fun window(year: Int, month: Int): BulkMonthWindow? {
        if (year !in 1..9999 || month !in 1..12) {
            return null
        }
        val yearMonth = YearMonth.of(year, month)
        return BulkMonthWindow(
            firstDay = yearMonth.atDay(1).toEpochDay(),
            lastDay = yearMonth.atEndOfMonth().toEpochDay(),
        )
    }
}
