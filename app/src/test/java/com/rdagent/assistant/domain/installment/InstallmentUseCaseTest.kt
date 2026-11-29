package com.rdagent.assistant.domain.installment

import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountDraft
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.SaveRdAccountUseCase
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class InstallmentUseCaseTest {
    @Test
    fun generateRejectsABadSeriesAndStoresPaiseOnAValidOne() = runBlocking {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 5, installmentPaise = 15050)
        val installments = FakeInstallmentRepository()
        val generate = GenerateInstallmentsUseCase(installments, accounts)
        val january31 = LocalDate.of(2025, 1, 31).toEpochDay()

        assertEquals(GenerateInstallmentsResult.MissingAccount, generate(series(accountId = 99)))
        assertEquals(GenerateInstallmentsResult.InvalidSeries, generate(series(count = "0")))
        assertEquals(GenerateInstallmentsResult.InvalidSeries, generate(series(intervalMonths = "-1")))
        assertEquals(GenerateInstallmentsResult.InvalidSeries, generate(series(firstNumber = "1.5")))
        assertEquals(GenerateInstallmentsResult.MissingDueDate, generate(series(firstDueEpochDay = null)))
        assertEquals(GenerateInstallmentsResult.InvalidAmount, generate(series(amountRupees = "")))
        assertEquals(GenerateInstallmentsResult.InvalidAmount, generate(series(amountRupees = "0")))
        assertEquals(GenerateInstallmentsResult.InvalidAmount, generate(series(amountRupees = "-1")))
        assertEquals(GenerateInstallmentsResult.InvalidAmount, generate(series(amountRupees = "150.501")))
        assertEquals(0, installments.insertCalls)

        val saved = generate(series(firstDueEpochDay = january31, count = "2", amountRupees = "150.50"))
        val ids = (saved as GenerateInstallmentsResult.Saved).ids
        assertEquals(2, ids.distinct().size)
        val stored = installments.installments.sortedBy { it.installmentNumber }
        assertEquals(15050L, stored[0].amountPaise)
        assertEquals(15050L, stored[1].amountPaise)
        assertEquals(LocalDate.of(2025, 2, 28).toEpochDay(), stored[1].dueEpochDay)
        assertTrue(stored.all { it.status == InstallmentStatus.Pending })
    }

    @Test
    fun duplicateGenerationWritesNothingAndALaterSeriesAddsOnlyNewNumbers() = runBlocking {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 5)
        val installments = FakeInstallmentRepository()
        installments.installments += stored(id = 1, accountId = 5, number = 1, amountPaise = 100)
        val generate = GenerateInstallmentsUseCase(installments, accounts)
        val before = installments.installments.map { it.id to it.amountPaise }

        assertEquals(
            GenerateInstallmentsResult.DuplicateNumber,
            generate(series(firstNumber = "1", count = "2")),
        )
        assertEquals(0, installments.insertCalls)
        assertEquals(before, installments.installments.map { it.id to it.amountPaise })

        val saved = generate(series(firstNumber = "2", count = "1", amountRupees = "10"))
        assertEquals(listOf(2L), (saved as GenerateInstallmentsResult.Saved).ids)
        assertEquals(listOf(1, 2), installments.installments.map { it.installmentNumber }.sorted())
        assertEquals(100L, installments.installments.first { it.installmentNumber == 1 }.amountPaise)
        assertEquals(InstallmentStatus.Pending, installments.installments.first { it.installmentNumber == 2 }.status)
    }

    @Test
    fun correctionKeepsTheAccountAndStatusAndAppendsAnAuditRow() = runBlocking {
        val installments = FakeInstallmentRepository()
        installments.installments += stored(id = 4, accountId = 5, number = 1, amountPaise = 100)
        installments.installments += stored(id = 8, accountId = 5, number = 2, amountPaise = 100)
        val correct = CorrectInstallmentUseCase(
            installments,
            com.rdagent.assistant.domain.collection.FakeCustomerCollectionRepository(
                installments,
                FakeRdAccountRepository(),
            ),
        )

        val saved = correct(
            InstallmentCorrectionDraft(4, "1", due(), "20.00"),
            changedAtEpochMillis = 1_700_000_000_000,
        )
        assertEquals(CorrectInstallmentResult.Saved(4), saved)
        val stored = installments.installments.first { it.id == 4L }
        assertEquals(5L, stored.accountId)
        assertEquals(2000L, stored.amountPaise)
        assertEquals(InstallmentStatus.Pending, stored.status)
        val audit = installments.corrections.single()
        assertEquals(100L, audit.previousAmountPaise)
        assertEquals(2000L, audit.newAmountPaise)
        assertEquals(1_700_000_000_000, audit.changedAtEpochMillis)

        assertEquals(
            CorrectInstallmentResult.DuplicateNumber,
            correct(InstallmentCorrectionDraft(4, "2", due(), "20.00")),
        )
        assertEquals(
            CorrectInstallmentResult.InvalidAmount,
            correct(InstallmentCorrectionDraft(4, "1", due(), "0")),
        )
        assertEquals(1, installments.correctCalls)
        assertEquals(1, installments.corrections.size)
        assertEquals(2000L, installments.installments.first { it.id == 4L }.amountPaise)
    }

    @Test
    fun listsKeepPendingStatusAndStayInsideOneAccount() = runBlocking {
        val today = LocalDate.of(2025, 6, 15).toEpochDay()
        val installments = FakeInstallmentRepository()
        installments.installments += stored(id = 1, accountId = 3, number = 2, dueEpochDay = today, status = InstallmentStatus.Pending)
        installments.installments += stored(id = 2, accountId = 3, number = 1, dueEpochDay = today - 1, status = InstallmentStatus.Pending)
        installments.installments += stored(id = 3, accountId = 3, number = 3, dueEpochDay = today, status = InstallmentStatus.PartiallyPaid)
        installments.installments += stored(id = 4, accountId = 3, number = 4, dueEpochDay = today - 1, status = InstallmentStatus.Paid)
        installments.installments += stored(id = 5, accountId = 9, number = 1, dueEpochDay = today - 1, status = InstallmentStatus.Pending)
        val before = installments.installments.map { it.copy() }

        val upcoming = ListUpcomingInstallmentsUseCase(installments)
        val overdue = ListOverdueInstallmentsUseCase(installments)
        val history = ListInstallmentsForAccountUseCase(installments)

        assertEquals(listOf(1L), upcoming(today).map { it.id })
        assertEquals(listOf(2L, 5L), overdue(today).map { it.id })
        assertEquals(InstallmentStatus.Pending, installments.installments.first { it.id == 2L }.status)
        assertTrue(upcoming(today).none { it.status != InstallmentStatus.Pending })
        assertTrue(overdue(today).none { it.status == InstallmentStatus.Paid || it.status == InstallmentStatus.PartiallyPaid })
        assertEquals(listOf(1, 2, 3, 4), history(3).map { it.installmentNumber })
        assertEquals(
            listOf(InstallmentStatus.Pending, InstallmentStatus.Pending, InstallmentStatus.PartiallyPaid, InstallmentStatus.Paid),
            history(3).map { it.status },
        )
        assertTrue(history(3).none { it.accountId != 3L })
        assertEquals(before, installments.installments)
    }

    @Test
    fun savingAnAccountDoesNotCreateInstallments() = runBlocking {
        val customers = FakeCustomerRepository()
        customers.customers += Customer(3, "Meena", null, "9000000003", null, null, true)
        val accounts = FakeRdAccountRepository()
        val installments = FakeInstallmentRepository()
        val saved = SaveRdAccountUseCase(accounts, customers)(
            RdAccountDraft(
                id = null,
                customerId = 3,
                accountNumber = "RD1",
                installmentRupees = "10",
                openingEpochDay = null,
                maturityEpochDay = null,
                interestRate = "",
                status = RdAccountStatus.Active,
            ),
        )
        assertTrue(saved is com.rdagent.assistant.domain.account.SaveRdAccountResult.Saved)
        assertTrue(installments.installments.isEmpty())
        assertEquals(0, installments.insertCalls)
    }

    private fun series(
        accountId: Long? = 5L,
        firstNumber: String = "1",
        count: String = "1",
        firstDueEpochDay: Long? = due(),
        intervalMonths: String = "1",
        amountRupees: String = "10",
    ): InstallmentSeriesDraft {
        return InstallmentSeriesDraft(
            accountId = accountId,
            firstNumber = firstNumber,
            count = count,
            firstDueEpochDay = firstDueEpochDay,
            intervalMonths = intervalMonths,
            amountRupees = amountRupees,
        )
    }

    private fun due(): Long = LocalDate.of(2025, 6, 15).toEpochDay()

    private fun account(id: Long, installmentPaise: Long = 1000): RdAccount {
        return RdAccount(
            id = id,
            customerId = 3,
            customerName = "Meena",
            accountNumber = "RD$id",
            installmentPaise = installmentPaise,
            openingEpochDay = null,
            maturityEpochDay = null,
            interestRate = null,
            status = RdAccountStatus.Active,
        )
    }

    private fun stored(
        id: Long,
        accountId: Long,
        number: Int,
        dueEpochDay: Long = due(),
        amountPaise: Long = 100,
        status: InstallmentStatus = InstallmentStatus.Pending,
    ): Installment {
        return Installment(
            id = id,
            accountId = accountId,
            accountNumber = "RD$accountId",
            customerName = "Meena",
            installmentNumber = number,
            dueEpochDay = dueEpochDay,
            amountPaise = amountPaise,
            status = status,
        )
    }
}
