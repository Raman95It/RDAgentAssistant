package com.rdagent.assistant.ui.fund

import androidx.lifecycle.SavedStateHandle
import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import com.rdagent.assistant.domain.fund.CorrectAgentFundingUseCase
import com.rdagent.assistant.domain.fund.FakeAgentFundRepository
import com.rdagent.assistant.domain.fund.FundingDraft
import com.rdagent.assistant.domain.fund.FundingLineDraft
import com.rdagent.assistant.domain.fund.GetAgentFundingUseCase
import com.rdagent.assistant.domain.fund.ListAgentFundHistoryUseCase
import com.rdagent.assistant.domain.fund.ListCustomerInstallmentsUseCase
import com.rdagent.assistant.domain.fund.ListFundingAuditsUseCase
import com.rdagent.assistant.domain.fund.ListOutstandingFundingsUseCase
import com.rdagent.assistant.domain.fund.RecordAgentFundingUseCase
import com.rdagent.assistant.domain.fund.RecordAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.RecordFundingResult
import com.rdagent.assistant.domain.fund.RecoveryDraft
import com.rdagent.assistant.domain.fund.RecoveryLineDraft
import com.rdagent.assistant.domain.fund.ReverseAgentFundingUseCase
import com.rdagent.assistant.domain.installment.FakeInstallmentRepository
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.InstallmentStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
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
class AgentFundViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun invalidAmountAndAboveRecoverableStayOpen() = runBlocking {
        val fixture = fixture()
        val record = recordFunding(fixture)
        record.onCustomer(3)
        record.onAmount(2, "0")
        record.save()
        assertEquals(AgentFundError.InvalidAmount, record.state.value.error)
        assertFalse(record.state.value.saved)
        assertEquals(0, fixture.funds.fundingCalls)

        val saved = fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "100"))),
        ) as RecordFundingResult.Saved
        val allocation = fixture.funds.findFunding(saved.id)!!.allocations.single().id
        val recover = recordRecovery(fixture)
        recover.onCustomer(3)
        recover.onAmount(allocation, "150")
        recover.save()
        assertEquals(AgentFundError.AboveRecoverable, recover.state.value.error)
        assertFalse(recover.state.value.saved)
        assertEquals(0, fixture.funds.recoveryCalls)
    }

    @Test
    fun recoveryOfTwoAllocationsSaves() = runBlocking {
        val fixture = fixture()
        fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "10"), FundingLineDraft(3, "20"))),
        )
        val recover = recordRecovery(fixture)
        recover.onCustomer(3)
        val lines = recover.state.value.lines
        assertEquals(2, lines.size)
        recover.onAmount(lines[0].fundingAllocationId, "4")
        recover.onAmount(lines[1].fundingAllocationId, "5")
        recover.save()
        assertTrue(recover.state.value.saved)
        assertEquals(900L, fixture.funds.recoveries.single().totalPaise)
    }

    @Test
    fun openingOutstandingAndHistoryDoesNotSave() = runBlocking {
        val fixture = fixture()
        val saved = fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "40"))),
        ) as RecordFundingResult.Saved
        val calls = fixture.funds.fundingCalls
        val outstanding = OutstandingFundingsViewModel(ListOutstandingFundingsUseCase(fixture.funds))
        val row = outstanding.state.value.rows.single()
        assertEquals("Meena", row.customerName)
        assertEquals("RD5", row.accountNumber)
        assertEquals(1, row.installmentNumber)
        assertEquals(4000L, row.fundedPaise)
        assertEquals(0L, row.recoveredPaise)
        assertEquals(4000L, row.recoverablePaise)
        ReverseAgentFundingUseCase(fixture.funds).funding(saved.id, day(2026, 3, 12))
        val history = AgentFundHistoryViewModel(
            SavedStateHandle(mapOf("customerId" to 3L)),
            ListAgentFundHistoryUseCase(fixture.funds),
        )
        assertEquals(1, history.state.value.history.fundings.size)
        assertTrue(history.state.value.history.fundings.single().reversedOnEpochDay != null)
        val other = AgentFundHistoryViewModel(
            SavedStateHandle(mapOf("customerId" to 4L)),
            ListAgentFundHistoryUseCase(fixture.funds),
        )
        assertTrue(other.state.value.history.fundings.isEmpty())
        assertEquals(calls, fixture.funds.fundingCalls)
    }

    @Test
    fun laterReversalStaysFundedOnTheOriginalDay() = runBlocking {
        val fixture = fixture()
        val saved = fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "40"))),
        ) as RecordFundingResult.Saved
        ReverseAgentFundingUseCase(fixture.funds).funding(saved.id, day(2026, 3, 12))
        val summary = AgentFundSummaryViewModel(com.rdagent.assistant.domain.fund.AgentFundSummaryUseCase(fixture.funds))
        summary.onDate(day(2026, 3, 10))
        assertEquals(4000L, summary.state.value.summary.day.fundedPaise)
        assertEquals(0L, summary.state.value.summary.day.reversedPaise)
        summary.onDate(day(2026, 3, 12))
        assertEquals(0L, summary.state.value.summary.day.fundedPaise)
        assertEquals(4000L, summary.state.value.summary.day.reversedPaise)
        assertEquals(0L, summary.state.value.summary.month.fundedPaise)
        assertEquals(4000L, summary.state.value.summary.month.reversedPaise)
    }

    @Test
    fun refusedCorrectionLeavesTheAuditUnchanged() = runBlocking {
        val fixture = fixture()
        val saved = fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "100"))),
        ) as RecordFundingResult.Saved
        val allocation = fixture.funds.findFunding(saved.id)!!.allocations.single().id
        fixture.recover(RecoveryDraft(3, day(2026, 3, 11), listOf(RecoveryLineDraft(allocation, "30"))))
        val editor = CorrectFundingViewModel(
            SavedStateHandle(mapOf("fundingId" to saved.id)),
            GetAgentFundingUseCase(fixture.funds),
            CorrectAgentFundingUseCase(fixture.funds),
        )
        val audits = ListFundingAuditsUseCase(fixture.funds)(saved.id).size
        editor.onAmount(allocation, "20")
        editor.save()
        assertEquals(AgentFundError.BelowRecovered, editor.state.value.error)
        assertFalse(editor.state.value.saved)
        assertEquals(audits, ListFundingAuditsUseCase(fixture.funds)(saved.id).size)
        assertEquals(10000L, fixture.funds.findFunding(saved.id)!!.totalPaise)
    }

    private class Fixture(
        val customers: FakeCustomerRepository,
        val accounts: FakeRdAccountRepository,
        val installments: FakeInstallmentRepository,
        val funds: FakeAgentFundRepository,
        val fund: RecordAgentFundingUseCase,
        val recover: RecordAgentRecoveryUseCase,
    )

    private fun fixture(): Fixture {
        val customers = FakeCustomerRepository()
        customers.customers += Customer(3, "Meena", null, "9000000000", null, null, true)
        customers.customers += Customer(4, "Ravi", null, "9000000001", null, null, true)
        val accounts = FakeRdAccountRepository()
        accounts.accounts += RdAccount(5, 3, "Meena", "RD5", 15050, null, null, null, RdAccountStatus.Active)
        accounts.accounts += RdAccount(6, 4, "Ravi", "RD6", 15050, null, null, null, RdAccountStatus.Active)
        val installments = FakeInstallmentRepository()
        installments.installments += Installment(2, 5, "RD5", "Meena", 1, day(2026, 3, 10), 15050, InstallmentStatus.Pending)
        installments.installments += Installment(3, 5, "RD5", "Meena", 2, day(2026, 4, 30), 15050, InstallmentStatus.Pending)
        val funds = FakeAgentFundRepository(installments)
        return Fixture(
            customers,
            accounts,
            installments,
            funds,
            RecordAgentFundingUseCase(customers, accounts, installments, funds),
            RecordAgentRecoveryUseCase(customers, funds),
        )
    }

    private fun recordFunding(fixture: Fixture): RecordFundingViewModel {
        return RecordFundingViewModel(
            SearchCustomersUseCase(fixture.customers),
            ListCustomerInstallmentsUseCase(fixture.accounts, fixture.installments),
            fixture.fund,
        )
    }

    private fun recordRecovery(fixture: Fixture): RecordRecoveryViewModel {
        return RecordRecoveryViewModel(
            SearchCustomersUseCase(fixture.customers),
            ListOutstandingFundingsUseCase(fixture.funds),
            fixture.recover,
        )
    }

    private fun day(year: Int, month: Int, day: Int): Long = LocalDate.of(year, month, day).toEpochDay()
}
