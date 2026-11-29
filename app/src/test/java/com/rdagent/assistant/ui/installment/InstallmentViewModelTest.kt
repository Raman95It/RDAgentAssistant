package com.rdagent.assistant.ui.installment

import androidx.lifecycle.SavedStateHandle
import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.GetRdAccountUseCase
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.installment.CorrectInstallmentUseCase
import com.rdagent.assistant.domain.installment.FakeInstallmentRepository
import com.rdagent.assistant.domain.installment.GenerateInstallmentsUseCase
import com.rdagent.assistant.domain.installment.GetInstallmentUseCase
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.InstallmentStatus
import com.rdagent.assistant.domain.installment.NextInstallmentNumberUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class InstallmentViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun generateStaysOpenForEachFailedSave() {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += RdAccount(5, 3, "Meena", "RD5", 15050, null, null, null, RdAccountStatus.Active)
        val installments = FakeInstallmentRepository()
        installments.installments += installment(id = 1, accountId = 5, number = 1)
        val viewModel = GenerateInstallmentsViewModel(
            SavedStateHandle(mapOf("accountId" to 5L)),
            GetRdAccountUseCase(accounts),
            NextInstallmentNumberUseCase(installments),
            GenerateInstallmentsUseCase(installments, accounts),
        )

        assertEquals("RD5", viewModel.state.value.accountNumber)
        assertEquals("2", viewModel.state.value.firstNumber)
        assertEquals("1", viewModel.state.value.intervalMonths)
        assertEquals("150.50", viewModel.state.value.amountRupees)

        viewModel.onCountChange("0")
        viewModel.onDueDateChange(LocalDate.of(2025, 6, 15).toEpochDay())
        viewModel.save()
        assertEquals(GenerateError.InvalidSeries, viewModel.state.value.error)
        assertFalse(viewModel.state.value.saved)

        viewModel.onCountChange("1")
        viewModel.onIntervalChange("0")
        viewModel.save()
        assertEquals(GenerateError.InvalidSeries, viewModel.state.value.error)
        assertFalse(viewModel.state.value.saved)

        viewModel.onIntervalChange("1")
        viewModel.onAmountChange("150.501")
        viewModel.save()
        assertEquals(GenerateError.InvalidAmount, viewModel.state.value.error)
        assertFalse(viewModel.state.value.saved)

        viewModel.onAmountChange("10")
        viewModel.onDueDateChange(null)
        viewModel.save()
        assertEquals(GenerateError.MissingDueDate, viewModel.state.value.error)
        assertFalse(viewModel.state.value.saved)

        viewModel.onDueDateChange(LocalDate.of(2025, 6, 15).toEpochDay())
        viewModel.onFirstNumberChange("1")
        viewModel.save()
        assertEquals(GenerateError.DuplicateNumber, viewModel.state.value.error)
        assertFalse(viewModel.state.value.saved)
        assertEquals(0, installments.insertCalls)
    }

    @Test
    fun correctionStaysOpenWhenInvalidAndReturnsTheIdWithoutChangingStatus() {
        val installments = FakeInstallmentRepository()
        installments.installments += installment(id = 4, accountId = 5, number = 1, amountPaise = 1000)
        installments.installments += installment(id = 8, accountId = 5, number = 2)
        val viewModel = CorrectInstallmentViewModel(
            SavedStateHandle(mapOf("installmentId" to 4L)),
            GetInstallmentUseCase(installments),
            CorrectInstallmentUseCase(
                installments,
                com.rdagent.assistant.domain.collection.FakeCustomerCollectionRepository(
                    installments,
                    FakeRdAccountRepository(),
                ),
            ),
        )

        assertEquals(InstallmentStatus.Pending, viewModel.state.value.status)
        assertEquals("RD5", viewModel.state.value.accountNumber)
        assertEquals(5L, viewModel.state.value.accountId)

        viewModel.onAmountChange("0")
        viewModel.save()
        assertEquals(CorrectionError.InvalidAmount, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)
        assertEquals(InstallmentStatus.Pending, installments.installments.first { it.id == 4L }.status)

        viewModel.onAmountChange("20.00")
        viewModel.onNumberChange("2")
        viewModel.save()
        assertEquals(CorrectionError.DuplicateNumber, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)

        viewModel.onNumberChange("1")
        viewModel.save()
        assertNull(viewModel.state.value.error)
        assertEquals(4L, viewModel.state.value.savedId)
        val stored = installments.installments.first { it.id == 4L }
        assertEquals(5L, stored.accountId)
        assertEquals(InstallmentStatus.Pending, stored.status)
        assertEquals(2000L, stored.amountPaise)
    }

    private fun installment(
        id: Long,
        accountId: Long,
        number: Int,
        amountPaise: Long = 100,
    ): Installment {
        return Installment(
            id = id,
            accountId = accountId,
            accountNumber = "RD$accountId",
            customerName = "Meena",
            installmentNumber = number,
            dueEpochDay = LocalDate.of(2025, 6, 15).toEpochDay(),
            amountPaise = amountPaise,
            status = InstallmentStatus.Pending,
        )
    }
}
