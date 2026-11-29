package com.rdagent.assistant.domain.installment

import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountDraft
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.SaveRdAccountResult
import com.rdagent.assistant.domain.account.SaveRdAccountUseCase
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BulkInstallmentRunUseCaseTest {
    @Test
    fun previewUsesTheLastDayAndWritesNothing() = runBlocking {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 5, number = "RD5", paise = 15050, status = RdAccountStatus.Active)
        accounts.accounts += account(id = 6, number = "RD6", paise = 1000, status = RdAccountStatus.Active)
        accounts.accounts += account(id = 7, number = "RD7", paise = 1000, status = RdAccountStatus.Matured)
        accounts.accounts += account(id = 8, number = "RD8", paise = 1000, status = RdAccountStatus.Closed)
        accounts.accounts += account(id = 9, number = "RD9", paise = 1000, status = RdAccountStatus.Inactive)
        val installments = FakeInstallmentRepository()
        installments.installments += installment(id = 1, accountId = 5, number = 3, dueEpochDay = day(2025, 6, 1))
        val runs = FakeBulkInstallmentRunRepository(installments)
        val preview = PreviewBulkInstallmentRunUseCase(accounts, installments, runs)

        assertTrue(preview(0, 1) is PreviewBulkResult.InvalidMonth)
        assertTrue(preview(10000, 1) is PreviewBulkResult.InvalidMonth)
        assertTrue(preview(2026, 0) is PreviewBulkResult.InvalidMonth)
        assertTrue(preview(2026, 13) is PreviewBulkResult.InvalidMonth)

        val january = ready(preview(2026, 1))
        val february = ready(preview(2025, 2))
        val leap = ready(preview(2024, 2))
        assertEquals(day(2026, 1, 31), january.dueEpochDay)
        assertEquals(day(2025, 2, 28), february.dueEpochDay)
        assertEquals(day(2024, 2, 29), leap.dueEpochDay)
        assertEquals(listOf("RD5", "RD6"), january.accounts.map { it.accountNumber })
        val included = january.accounts.first { it.accountId == 5L }
        assertEquals(4, included.nextNumber)
        assertEquals(15050L, included.amountPaise)
        assertTrue(included.included)
        assertEquals(1, january.accounts.first { it.accountId == 6L }.nextNumber)
        assertEquals(0, runs.placeCalls)
        assertEquals(1, installments.installments.size)
    }

    @Test
    fun placeSkipsAccountsAlreadyDueAndStoresPendingForTheRest() = runBlocking {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 5, number = "RD5", paise = 100, status = RdAccountStatus.Active)
        accounts.accounts += account(id = 6, number = "RD6", paise = 200, status = RdAccountStatus.Active)
        accounts.accounts += account(id = 7, number = "RD7", paise = 15050, status = RdAccountStatus.Active)
        val installments = FakeInstallmentRepository()
        val pending = installment(id = 1, accountId = 5, number = 1, dueEpochDay = day(2026, 1, 15))
        val paid = installment(
            id = 2,
            accountId = 6,
            number = 2,
            dueEpochDay = day(2026, 1, 31),
            amountPaise = 200,
            status = InstallmentStatus.Paid,
        )
        installments.installments += pending
        installments.installments += paid
        val place = place(accounts, installments)

        val saved = place(2026, 1) as PlaceBulkResult.Saved
        assertEquals(1, saved.installmentIds.size)
        val created = installments.installments.first { it.accountId == 7L }
        assertEquals(saved.installmentIds.single(), created.id)
        assertTrue(created.id != 1L && created.id != 2L)
        assertEquals(1, created.installmentNumber)
        assertEquals(15050L, created.amountPaise)
        assertEquals(day(2026, 1, 31), created.dueEpochDay)
        assertEquals(InstallmentStatus.Pending, created.status)
        assertEquals(pending, installments.installments.first { it.id == 1L })
        assertEquals(paid, installments.installments.first { it.id == 2L })
        assertEquals(listOf(5L, 6L, 7L), installments.installments.map { it.accountId }.sorted())
    }

    @Test
    fun aMonthIsRecordedOnceAndAnEmptyConfirmLeavesItOpen() = runBlocking {
        val accounts = FakeRdAccountRepository()
        val installments = FakeInstallmentRepository()
        val runs = FakeBulkInstallmentRunRepository(installments)
        val place = place(accounts, installments, runs)
        val preview = PreviewBulkInstallmentRunUseCase(accounts, installments, runs)

        assertTrue(place(2026, 3) is PlaceBulkResult.NothingToAdd)
        assertTrue(runs.runs.isEmpty())
        assertEquals(0, runs.placeCalls)
        preview(2026, 3)
        assertEquals(0, runs.placeCalls)

        accounts.accounts += account(id = 5, number = "RD5", paise = 1000, status = RdAccountStatus.Active)
        assertTrue(place(2026, 3) is PlaceBulkResult.Saved)
        accounts.accounts += account(id = 6, number = "RD6", paise = 1000, status = RdAccountStatus.Active)
        val before = installments.installments.map { it.id }
        assertTrue(place(2026, 3) is PlaceBulkResult.AlreadyPlaced)
        assertEquals(before, installments.installments.map { it.id })
        assertEquals(1, runs.runs.size)
        assertTrue(installments.installments.none { it.accountId == 6L })

        val generated = GenerateInstallmentsUseCase(installments, accounts)(
            InstallmentSeriesDraft(
                accountId = 6,
                firstNumber = "1",
                count = "1",
                firstDueEpochDay = day(2026, 3, 31),
                intervalMonths = "1",
                amountRupees = "10",
            ),
        )
        assertTrue(generated is GenerateInstallmentsResult.Saved)
        assertEquals(6L, installments.installments.last().accountId)
    }

    @Test
    fun savingAnAccountDoesNotCreateABulkRequest() = runBlocking {
        val customers = FakeCustomerRepository()
        customers.customers += Customer(3, "Meena", null, "9000000003", null, null, true)
        val accounts = FakeRdAccountRepository()
        val installments = FakeInstallmentRepository()
        val runs = FakeBulkInstallmentRunRepository(installments)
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
        assertTrue(saved is SaveRdAccountResult.Saved)
        assertTrue(installments.installments.isEmpty())
        assertTrue(runs.runs.isEmpty())
        assertEquals(0, runs.placeCalls)
    }

    private fun place(
        accounts: FakeRdAccountRepository,
        installments: FakeInstallmentRepository,
        runs: FakeBulkInstallmentRunRepository = FakeBulkInstallmentRunRepository(installments),
    ): PlaceBulkInstallmentRunUseCase {
        val preview = PreviewBulkInstallmentRunUseCase(accounts, installments, runs)
        return PlaceBulkInstallmentRunUseCase(preview, runs)
    }

    private fun ready(result: PreviewBulkResult): BulkRunPreview {
        return (result as PreviewBulkResult.Ready).preview
    }

    private fun account(id: Long, number: String, paise: Long, status: RdAccountStatus): RdAccount {
        return RdAccount(id, 3, "Meena", number, paise, null, null, null, status)
    }

    private fun installment(
        id: Long,
        accountId: Long,
        number: Int,
        dueEpochDay: Long,
        amountPaise: Long = 100,
        status: InstallmentStatus = InstallmentStatus.Pending,
    ): Installment {
        return Installment(id, accountId, "RD$accountId", "Meena", number, dueEpochDay, amountPaise, status)
    }

    private fun day(year: Int, month: Int, day: Int): Long {
        return LocalDate.of(year, month, day).toEpochDay()
    }
}
