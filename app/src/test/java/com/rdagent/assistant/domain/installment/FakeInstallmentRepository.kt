package com.rdagent.assistant.domain.installment

class FakeInstallmentRepository : InstallmentRepository {
    val installments = mutableListOf<Installment>()
    val corrections = mutableListOf<InstallmentCorrection>()
    var insertCalls = 0
    var correctCalls = 0

    override suspend fun findById(id: Long): Installment? = installments.find { it.id == id }

    override suspend fun listForAccount(accountId: Long): List<Installment> {
        return installments.filter { it.accountId == accountId }.sortedBy { it.installmentNumber }
    }

    override suspend fun listUpcoming(todayEpochDay: Long): List<Installment> {
        return installments.filter { InstallmentQuery.isUpcoming(it, todayEpochDay) }
    }

    override suspend fun listOverdue(todayEpochDay: Long): List<Installment> {
        return installments.filter { InstallmentQuery.isOverdue(it, todayEpochDay) }
    }

    override suspend fun numbersForAccount(accountId: Long): Set<Int> {
        return installments.filter { it.accountId == accountId }.map { it.installmentNumber }.toSet()
    }

    override suspend fun highestNumber(accountId: Long): Int? {
        return installments.filter { it.accountId == accountId }.maxOfOrNull { it.installmentNumber }
    }

    override suspend fun correctionsFor(installmentId: Long): List<InstallmentCorrection> {
        return corrections.filter { it.installmentId == installmentId }
    }

    override suspend fun insertSeries(writes: List<InstallmentWrite>): List<Long> {
        insertCalls += 1
        val accountId = writes.first().accountId
        val existing = numbersForAccount(accountId)
        if (writes.any { it.installmentNumber in existing }) {
            error("Installment number already exists for account $accountId")
        }
        return writes.map { write ->
            val id = (installments.maxOfOrNull { it.id } ?: 0L) + 1L
            installments += Installment(
                id = id,
                accountId = write.accountId,
                accountNumber = "RD$accountId",
                customerName = "Customer",
                installmentNumber = write.installmentNumber,
                dueEpochDay = write.dueEpochDay,
                amountPaise = write.amountPaise,
                status = write.status,
            )
            id
        }
    }

    override suspend fun correct(write: InstallmentCorrectionWrite): Long {
        correctCalls += 1
        val existing = findById(write.installmentId)
            ?: error("Installment ${write.installmentId} was not found")
        val taken = numbersForAccount(existing.accountId)
        if (write.installmentNumber != existing.installmentNumber && write.installmentNumber in taken) {
            error("Installment number already exists for account ${existing.accountId}")
        }
        val correctionId = (corrections.maxOfOrNull { it.id } ?: 0L) + 1L
        corrections += InstallmentCorrection(
            id = correctionId,
            installmentId = existing.id,
            changedAtEpochMillis = write.changedAtEpochMillis,
            previousNumber = existing.installmentNumber,
            newNumber = write.installmentNumber,
            previousDueEpochDay = existing.dueEpochDay,
            newDueEpochDay = write.dueEpochDay,
            previousAmountPaise = existing.amountPaise,
            newAmountPaise = write.amountPaise,
        )
        installments.removeAll { it.id == existing.id }
        installments += existing.copy(
            installmentNumber = write.installmentNumber,
            dueEpochDay = write.dueEpochDay,
            amountPaise = write.amountPaise,
        )
        return existing.id
    }

    override suspend fun setStatus(id: Long, status: InstallmentStatus) {
        val existing = findById(id) ?: return
        installments.removeAll { it.id == id }
        installments += existing.copy(status = status)
    }
}
