package com.rdagent.assistant.domain.installment

class FakeBulkInstallmentRunRepository(
    private val installments: FakeInstallmentRepository,
) : BulkInstallmentRunRepository {
    val runs = mutableListOf<BulkInstallmentRun>()
    var placeCalls = 0

    override suspend fun find(year: Int, month: Int): BulkInstallmentRun? {
        return runs.find { it.year == year && it.month == month }
    }

    override suspend fun place(
        year: Int,
        month: Int,
        writes: List<InstallmentWrite>,
        createdAtEpochMillis: Long,
    ): List<Long> {
        placeCalls += 1
        if (find(year, month) != null) {
            error("Bulk run $year-$month already exists")
        }
        val ids = writes.map { write -> installments.insertSeries(listOf(write)).single() }
        val id = (runs.maxOfOrNull { it.id } ?: 0L) + 1L
        runs += BulkInstallmentRun(
            id = id,
            year = year,
            month = month,
            createdAtEpochMillis = createdAtEpochMillis,
        )
        return ids
    }
}
