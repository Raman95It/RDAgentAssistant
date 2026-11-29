package com.rdagent.assistant.domain.installment

import com.rdagent.assistant.domain.account.RdAccountRepository
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.collection.CustomerCollectionRepository

class GenerateInstallmentsUseCase(
    private val installments: InstallmentRepository,
    private val accounts: RdAccountRepository,
) {
    suspend operator fun invoke(draft: InstallmentSeriesDraft): GenerateInstallmentsResult {
        val accountId = draft.accountId
        if (accountId == null || accounts.findById(accountId) == null) {
            return GenerateInstallmentsResult.MissingAccount
        }
        val firstNumber = InstallmentNumbers.parsePositiveWhole(draft.firstNumber)
        val count = InstallmentNumbers.parsePositiveWhole(draft.count)
        val intervalMonths = InstallmentNumbers.parsePositiveWhole(draft.intervalMonths)
        if (firstNumber == null || count == null || intervalMonths == null) {
            return GenerateInstallmentsResult.InvalidSeries
        }
        val lastNumber = firstNumber.toLong() + count.toLong() - 1L
        if (lastNumber > Int.MAX_VALUE) {
            return GenerateInstallmentsResult.InvalidSeries
        }
        val firstDueEpochDay = draft.firstDueEpochDay
            ?: return GenerateInstallmentsResult.MissingDueDate
        val amountPaise = RdInstallment.parseRupeesToPaise(draft.amountRupees)
            ?: return GenerateInstallmentsResult.InvalidAmount
        val numbers = (0 until count).map { firstNumber + it }
        val existing = installments.numbersForAccount(accountId)
        if (numbers.any { it in existing }) {
            return GenerateInstallmentsResult.DuplicateNumber
        }
        val dueDates = InstallmentSchedule.dueDates(firstDueEpochDay, count, intervalMonths)
        val ids = installments.insertSeries(
            numbers.zip(dueDates).map { (number, dueEpochDay) ->
                InstallmentWrite(
                    accountId = accountId,
                    installmentNumber = number,
                    dueEpochDay = dueEpochDay,
                    amountPaise = amountPaise,
                )
            },
        )
        return GenerateInstallmentsResult.Saved(ids)
    }
}

class CorrectInstallmentUseCase(
    private val installments: InstallmentRepository,
    private val collections: CustomerCollectionRepository,
) {
    suspend operator fun invoke(
        draft: InstallmentCorrectionDraft,
        changedAtEpochMillis: Long = System.currentTimeMillis(),
    ): CorrectInstallmentResult {
        val existing = installments.findById(draft.installmentId)
            ?: return CorrectInstallmentResult.MissingInstallment
        val number = InstallmentNumbers.parsePositiveWhole(draft.installmentNumber)
            ?: return CorrectInstallmentResult.InvalidSeries
        val dueEpochDay = draft.dueEpochDay
            ?: return CorrectInstallmentResult.MissingDueDate
        val amountPaise = RdInstallment.parseRupeesToPaise(draft.amountRupees)
            ?: return CorrectInstallmentResult.InvalidAmount
        if (amountPaise != existing.amountPaise && collections.netCollected(existing.id) > 0L) {
            return CorrectInstallmentResult.CollectedAmount
        }
        val taken = installments.numbersForAccount(existing.accountId)
        if (number != existing.installmentNumber && number in taken) {
            return CorrectInstallmentResult.DuplicateNumber
        }
        val id = installments.correct(
            InstallmentCorrectionWrite(
                installmentId = existing.id,
                installmentNumber = number,
                dueEpochDay = dueEpochDay,
                amountPaise = amountPaise,
                changedAtEpochMillis = changedAtEpochMillis,
            ),
        )
        return CorrectInstallmentResult.Saved(id)
    }
}

class NextInstallmentNumberUseCase(
    private val installments: InstallmentRepository,
) {
    suspend operator fun invoke(accountId: Long): Int {
        return (installments.highestNumber(accountId) ?: 0) + 1
    }
}

class GetInstallmentUseCase(
    private val installments: InstallmentRepository,
) {
    suspend operator fun invoke(id: Long): Installment? = installments.findById(id)
}

class ListInstallmentCorrectionsUseCase(
    private val installments: InstallmentRepository,
) {
    suspend operator fun invoke(installmentId: Long): List<InstallmentCorrection> {
        return installments.correctionsFor(installmentId)
    }
}

class ListUpcomingInstallmentsUseCase(
    private val installments: InstallmentRepository,
) {
    suspend operator fun invoke(todayEpochDay: Long): List<Installment> {
        return installments.listUpcoming(todayEpochDay)
    }
}

class ListOverdueInstallmentsUseCase(
    private val installments: InstallmentRepository,
) {
    suspend operator fun invoke(todayEpochDay: Long): List<Installment> {
        return installments.listOverdue(todayEpochDay)
    }
}

class ListInstallmentsForAccountUseCase(
    private val installments: InstallmentRepository,
) {
    suspend operator fun invoke(accountId: Long): List<Installment> {
        return installments.listForAccount(accountId)
    }
}
