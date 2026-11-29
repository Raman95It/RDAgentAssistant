package com.rdagent.assistant.ui.installment

import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.installment.BulkInstallmentRun
import com.rdagent.assistant.domain.installment.FakeBulkInstallmentRunRepository
import com.rdagent.assistant.domain.installment.FakeInstallmentRepository
import com.rdagent.assistant.domain.installment.InstallmentStatus
import com.rdagent.assistant.domain.installment.PlaceBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.PreviewBulkInstallmentRunUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class BulkInstallmentViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun openingAndChangingTheMonthDoesNotSave() {
        val fixture = fixture()
        val viewModel = viewModel(fixture)
        val month = viewModel.state.value.month
        viewModel.onMonthChange(if (month == 12) 1 else month + 1)
        assertEquals(0, fixture.runs.placeCalls)
        assertFalse(viewModel.state.value.saved)
        assertTrue(viewModel.state.value.preview != null)
    }

    @Test
    fun confirmStaysOpenWhenTheYearIsInvalidOrTheMonthIsClosedOrEmpty() {
        val today = LocalDate.now()
        val closed = fixture()
        closed.runs.runs += BulkInstallmentRun(1, today.year, today.monthValue, 1)
        val closedModel = viewModel(closed)
        assertFalse(closedModel.state.value.canConfirm)
        closedModel.confirm()
        assertFalse(closedModel.state.value.saved)
        assertEquals(0, closed.runs.placeCalls)

        val empty = fixture()
        val emptyModel = viewModel(empty)
        assertFalse(emptyModel.state.value.canConfirm)
        emptyModel.confirm()
        assertFalse(emptyModel.state.value.saved)
        assertEquals(0, empty.runs.placeCalls)

        val invalid = fixture()
        invalid.accounts.accounts += activeAccount()
        val invalidModel = viewModel(invalid)
        invalidModel.onYearChange("0")
        assertFalse(invalidModel.state.value.canConfirm)
        invalidModel.confirm()
        assertFalse(invalidModel.state.value.saved)
        assertEquals(0, invalid.runs.placeCalls)
        assertTrue(invalid.installments.installments.isEmpty())
    }

    @Test
    fun confirmStoresPendingInstallments() {
        val fixture = fixture()
        fixture.accounts.accounts += activeAccount()
        val viewModel = viewModel(fixture)
        assertTrue(viewModel.state.value.canConfirm)
        viewModel.confirm()
        assertTrue(viewModel.state.value.saved)
        val stored = fixture.installments.installments.single()
        assertEquals(InstallmentStatus.Pending, stored.status)
        assertEquals(15050L, stored.amountPaise)
        assertEquals(1, stored.installmentNumber)
    }

    private fun viewModel(fixture: Fixture): BulkInstallmentViewModel {
        val preview = PreviewBulkInstallmentRunUseCase(fixture.accounts, fixture.installments, fixture.runs)
        return BulkInstallmentViewModel(
            preview,
            PlaceBulkInstallmentRunUseCase(preview, fixture.runs),
        )
    }

    private fun fixture(): Fixture {
        val installments = FakeInstallmentRepository()
        return Fixture(
            accounts = FakeRdAccountRepository(),
            installments = installments,
            runs = FakeBulkInstallmentRunRepository(installments),
        )
    }

    private fun activeAccount(): RdAccount {
        return RdAccount(5, 3, "Meena", "RD5", 15050, null, null, null, RdAccountStatus.Active)
    }

    private data class Fixture(
        val accounts: FakeRdAccountRepository,
        val installments: FakeInstallmentRepository,
        val runs: FakeBulkInstallmentRunRepository,
    )
}
