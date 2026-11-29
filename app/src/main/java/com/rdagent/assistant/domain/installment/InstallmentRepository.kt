package com.rdagent.assistant.domain.installment

interface InstallmentRepository {
    suspend fun findById(id: Long): Installment?

    suspend fun listForAccount(accountId: Long): List<Installment>

    suspend fun listUpcoming(todayEpochDay: Long): List<Installment>

    suspend fun listOverdue(todayEpochDay: Long): List<Installment>

    suspend fun numbersForAccount(accountId: Long): Set<Int>

    suspend fun highestNumber(accountId: Long): Int?

    suspend fun correctionsFor(installmentId: Long): List<InstallmentCorrection>

    suspend fun insertSeries(writes: List<InstallmentWrite>): List<Long>

    suspend fun correct(write: InstallmentCorrectionWrite): Long

    suspend fun setStatus(id: Long, status: InstallmentStatus)
}
