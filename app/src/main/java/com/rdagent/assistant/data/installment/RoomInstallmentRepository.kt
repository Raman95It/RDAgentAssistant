package com.rdagent.assistant.data.installment

import com.rdagent.assistant.data.db.InstallmentCorrectionEntity
import com.rdagent.assistant.data.db.InstallmentDao
import com.rdagent.assistant.data.db.InstallmentEntity
import com.rdagent.assistant.data.db.InstallmentRow
import com.rdagent.assistant.data.db.RdAccountDao
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.InstallmentCorrection
import com.rdagent.assistant.domain.installment.InstallmentCorrectionWrite
import com.rdagent.assistant.domain.installment.InstallmentRepository
import com.rdagent.assistant.domain.installment.InstallmentStatus
import com.rdagent.assistant.domain.installment.InstallmentWrite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomInstallmentRepository @Inject constructor(
    private val installments: InstallmentDao,
    private val accounts: RdAccountDao,
) : InstallmentRepository {
    override suspend fun findById(id: Long): Installment? = withContext(Dispatchers.IO) {
        installments.findById(id)?.toInstallment()
    }

    override suspend fun listForAccount(accountId: Long): List<Installment> = withContext(Dispatchers.IO) {
        installments.listForAccount(accountId).map { it.toInstallment() }
    }

    override suspend fun listUpcoming(todayEpochDay: Long): List<Installment> = withContext(Dispatchers.IO) {
        installments.listUpcoming(todayEpochDay).map { it.toInstallment() }
    }

    override suspend fun listOverdue(todayEpochDay: Long): List<Installment> = withContext(Dispatchers.IO) {
        installments.listOverdue(todayEpochDay).map { it.toInstallment() }
    }

    override suspend fun numbersForAccount(accountId: Long): Set<Int> = withContext(Dispatchers.IO) {
        installments.listForAccount(accountId).map { it.installmentNumber }.toSet()
    }

    override suspend fun highestNumber(accountId: Long): Int? = withContext(Dispatchers.IO) {
        installments.highestNumber(accountId)
    }

    override suspend fun correctionsFor(installmentId: Long): List<InstallmentCorrection> = withContext(Dispatchers.IO) {
        installments.correctionsFor(installmentId).map { it.toCorrection() }
    }

    override suspend fun insertSeries(writes: List<InstallmentWrite>): List<Long> = withContext(Dispatchers.IO) {
        val accountId = writes.first().accountId
        accounts.findById(accountId) ?: error("Account $accountId was not found")
        installments.insertSeries(writes.map { it.toEntity() })
    }

    override suspend fun setStatus(id: Long, status: InstallmentStatus) = withContext(Dispatchers.IO) {
        installments.updateStatus(id, status.stored())
    }

    override suspend fun correct(write: InstallmentCorrectionWrite): Long = withContext(Dispatchers.IO) {
        val existing = installments.findEntity(write.installmentId)
            ?: error("Installment ${write.installmentId} was not found")
        installments.correct(
            existing.copy(
                installmentNumber = write.installmentNumber,
                dueEpochDay = write.dueEpochDay,
                amountPaise = write.amountPaise,
            ),
            InstallmentCorrectionEntity(
                installmentId = existing.id,
                changedAtEpochMillis = write.changedAtEpochMillis,
                previousNumber = existing.installmentNumber,
                newNumber = write.installmentNumber,
                previousDueEpochDay = existing.dueEpochDay,
                newDueEpochDay = write.dueEpochDay,
                previousAmountPaise = existing.amountPaise,
                newAmountPaise = write.amountPaise,
            ),
        )
        existing.id
    }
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

private fun InstallmentRow.toInstallment(): Installment {
    return Installment(
        id = id,
        accountId = accountId,
        accountNumber = accountNumber,
        customerName = customerName,
        installmentNumber = installmentNumber,
        dueEpochDay = dueEpochDay,
        amountPaise = amountPaise,
        status = InstallmentStatus.fromStored(status),
    )
}

private fun InstallmentCorrectionEntity.toCorrection(): InstallmentCorrection {
    return InstallmentCorrection(
        id = id,
        installmentId = installmentId,
        changedAtEpochMillis = changedAtEpochMillis,
        previousNumber = previousNumber,
        newNumber = newNumber,
        previousDueEpochDay = previousDueEpochDay,
        newDueEpochDay = newDueEpochDay,
        previousAmountPaise = previousAmountPaise,
        newAmountPaise = newAmountPaise,
    )
}
