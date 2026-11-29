package com.rdagent.assistant.domain.fund

import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountDraft
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.SaveRdAccountUseCase
import com.rdagent.assistant.domain.collection.CollectionDraft
import com.rdagent.assistant.domain.collection.CollectionLineDraft
import com.rdagent.assistant.domain.collection.FakeCustomerCollectionRepository
import com.rdagent.assistant.domain.collection.RecordCustomerCollectionUseCase
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import com.rdagent.assistant.domain.installment.FakeBulkInstallmentRunRepository
import com.rdagent.assistant.domain.installment.FakeInstallmentRepository
import com.rdagent.assistant.domain.installment.GenerateInstallmentsUseCase
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.InstallmentSeriesDraft
import com.rdagent.assistant.domain.installment.InstallmentStatus
import com.rdagent.assistant.domain.installment.PlaceBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.PreviewBulkInstallmentRunUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AgentFundUseCaseTest {
    @Test
    fun recordsPaiseAndRejectsABadFunding() = runBlocking {
        val fixture = fixture()
        val saved = fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "150.50"))),
        ) as RecordFundingResult.Saved
        val stored = fixture.funds.findFunding(saved.id)!!
        assertEquals(15050L, stored.allocations.single().amountPaise)
        assertTrue(stored.id > 0L)

        val both = fixture.fund(
            FundingDraft(
                3,
                day(2026, 3, 10),
                listOf(FundingLineDraft(3, "10"), FundingLineDraft(4, "20.50")),
            ),
        ) as RecordFundingResult.Saved
        val two = fixture.funds.findFunding(both.id)!!
        assertEquals(2, two.allocations.size)
        assertEquals(3050L, two.totalPaise)

        val again = fixture.fund(
            FundingDraft(3, day(2026, 3, 11), listOf(FundingLineDraft(2, "10"))),
        ) as RecordFundingResult.Saved
        assertEquals(2, fixture.funds.fundings.count { funding -> funding.allocations.any { it.installmentId == 2L } })
        assertTrue(fixture.collections.collections.isEmpty())
        assertEquals(again.id, fixture.funds.findFunding(again.id)!!.id)

        assertEquals(
            RecordFundingResult.WrongCustomer,
            fixture.fund(FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(8, "10")))),
        )
        assertEquals(
            RecordFundingResult.InvalidAmount,
            fixture.fund(FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "0")))),
        )
        assertEquals(
            RecordFundingResult.InvalidAmount,
            fixture.fund(FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "-1")))),
        )
        assertEquals(
            RecordFundingResult.InvalidAmount,
            fixture.fund(FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "1.234")))),
        )
        assertEquals(
            RecordFundingResult.NoInstallment,
            fixture.fund(FundingDraft(3, day(2026, 3, 10), emptyList())),
        )
        assertEquals(3, fixture.funds.fundings.size)
    }

    @Test
    fun savingGeneratingBulkOrACollectionDoesNotFund() = runBlocking {
        val customers = FakeCustomerRepository()
        customers.customers += Customer(3, "Meena", null, "9000000000", null, null, true)
        val accounts = FakeRdAccountRepository()
        val installments = FakeInstallmentRepository()
        val collections = FakeCustomerCollectionRepository(installments, accounts)
        val funds = FakeAgentFundRepository(installments)
        SaveRdAccountUseCase(accounts, customers)(
            RdAccountDraft(null, 3, "RD9", "150", null, null, "", RdAccountStatus.Active),
        )
        accounts.accounts += RdAccount(5, 3, "Meena", "RD5", 15050, null, null, null, RdAccountStatus.Active)
        GenerateInstallmentsUseCase(installments, accounts)(
            InstallmentSeriesDraft(5, "1", "1", day(2026, 3, 31), "1", "150"),
        )
        val runs = FakeBulkInstallmentRunRepository(installments)
        PlaceBulkInstallmentRunUseCase(
            PreviewBulkInstallmentRunUseCase(accounts, installments, runs),
            runs,
        )(2026, 3)
        installments.installments += Installment(2, 5, "RD5", "Meena", 1, day(2026, 3, 10), 15050, InstallmentStatus.Pending)
        RecordCustomerCollectionUseCase(customers, accounts, installments, collections)(
            CollectionDraft(3, day(2026, 3, 10), 1, "", listOf(CollectionLineDraft(2, "10"))),
        )
        assertTrue(funds.fundings.isEmpty())
        assertEquals(0, funds.fundingCalls)
    }

    @Test
    fun partialFullAndTwoAllocationsRecoverWithoutGoingNegative() = runBlocking {
        val fixture = fixture()
        val fundedOn = day(2026, 3, 10)
        val funding = fixture.fund(
            FundingDraft(3, fundedOn, listOf(FundingLineDraft(2, "100"), FundingLineDraft(3, "50"))),
        ) as RecordFundingResult.Saved
        val stored = fixture.funds.findFunding(funding.id)!!
        val first = stored.allocations.first { it.installmentId == 2L }
        val second = stored.allocations.first { it.installmentId == 3L }
        val partial = fixture.recover(
            RecoveryDraft(3, fundedOn, listOf(RecoveryLineDraft(first.id, "40"))),
        ) as RecordRecoveryResult.Saved
        assertEquals(6000L, fixture.funds.netRecovered(first.id).let { 10000L - it })
        assertEquals(
            RecordRecoveryResult.AboveRecoverable,
            fixture.recover(RecoveryDraft(3, fundedOn, listOf(RecoveryLineDraft(first.id, "70")))),
        )
        assertEquals(1, fixture.funds.recoveries.size)
        fixture.recover(RecoveryDraft(3, fundedOn, listOf(RecoveryLineDraft(first.id, "60"))))
        assertEquals(0L, AgentFundBalances.recoverable(10000L, false, fixture.funds.netRecovered(first.id)))
        val both = fixture.recover(
            RecoveryDraft(
                3,
                fundedOn,
                listOf(RecoveryLineDraft(second.id, "10"), RecoveryLineDraft(second.id, "5")),
            ),
        )
        assertTrue(both is RecordRecoveryResult.Saved)
        assertEquals(1500L, (both as RecordRecoveryResult.Saved).let { fixture.funds.findRecovery(it.id)!!.totalPaise })
        assertEquals(
            RecordRecoveryResult.WrongCustomer,
            fixture.recover(RecoveryDraft(4, fundedOn, listOf(RecoveryLineDraft(second.id, "1")))),
        )
        assertEquals(
            RecordRecoveryResult.NoAllocation,
            fixture.recover(RecoveryDraft(3, fundedOn, emptyList())),
        )
        assertEquals(partial.id, fixture.funds.findRecovery(partial.id)!!.id)
    }

    @Test
    fun fundingAndRecoveryLeaveTheInstallmentPending() = runBlocking {
        val fixture = fixture()
        val funding = fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "40"))),
        ) as RecordFundingResult.Saved
        assertEquals(InstallmentStatus.Pending, fixture.installments.findById(2)!!.status)
        assertTrue(fixture.collections.collections.isEmpty())
        assertEquals(4, fixture.installments.installments.size)
        val allocation = fixture.funds.findFunding(funding.id)!!.allocations.single()
        fixture.recover(RecoveryDraft(3, day(2026, 3, 12), listOf(RecoveryLineDraft(allocation.id, "10"))))
        assertEquals(InstallmentStatus.Pending, fixture.installments.findById(2)!!.status)
        assertTrue(fixture.collections.collections.isEmpty())
        assertEquals(4, fixture.installments.installments.size)
    }

    @Test
    fun correctionAndReversalKeepTheAuditAndTheOriginalRow() = runBlocking {
        val fixture = fixture()
        val funding = fixture.fund(
            FundingDraft(3, day(2026, 3, 10), listOf(FundingLineDraft(2, "100"), FundingLineDraft(3, "50"))),
        ) as RecordFundingResult.Saved
        val stored = fixture.funds.findFunding(funding.id)!!
        val first = stored.allocations.first { it.installmentId == 2L }
        val second = stored.allocations.first { it.installmentId == 3L }
        val corrected = CorrectAgentFundingUseCase(fixture.funds)(
            FundingCorrectionDraft(funding.id, day(2026, 3, 11), mapOf(first.id to "80")),
            50L,
        ) as CorrectFundingResult.Saved
        val after = fixture.funds.findFunding(corrected.id)!!
        assertEquals(8000L, after.allocations.first { it.id == first.id }.amountPaise)
        assertEquals(8000L, AgentFundBalances.recoverable(8000L, false, fixture.funds.netRecovered(first.id)))
        val audit = fixture.funds.fundingAudits(funding.id).single()
        assertEquals(10000L, audit.previousAmountPaise)
        assertEquals(50L, audit.changedAtEpochMillis)
        assertEquals(after.totalPaise, fixture.funds.findFunding(funding.id)!!.totalPaise)

        fixture.recover(RecoveryDraft(3, day(2026, 3, 12), listOf(RecoveryLineDraft(first.id, "30"))))
        val calls = fixture.funds.audits.size
        assertEquals(
            CorrectFundingResult.BelowRecovered,
            CorrectAgentFundingUseCase(fixture.funds)(
                FundingCorrectionDraft(funding.id, day(2026, 3, 11), mapOf(first.id to "20")),
            ),
        )
        assertEquals(calls, fixture.funds.audits.size)
        val recovery = fixture.funds.recoveries.single()
        assertEquals(
            CorrectRecoveryResult.AboveRecoverable,
            CorrectAgentRecoveryUseCase(fixture.funds)(
                RecoveryCorrectionDraft(recovery.id, day(2026, 3, 12), mapOf(recovery.allocations.single().id to "90")),
            ),
        )
        assertEquals(calls, fixture.funds.audits.size)
        assertEquals(3000L, fixture.funds.netRecovered(first.id))

        val opened = fixture.funds.fundingAudits(funding.id)
        assertEquals(1, opened.size)
        assertEquals(8000L, fixture.funds.findFunding(funding.id)!!.allocations.first { it.id == first.id }.amountPaise)

        ReverseAgentRecoveryUseCase(fixture.funds).allocation(recovery.allocations.single().id, day(2026, 3, 13))
        assertEquals(0L, fixture.funds.netRecovered(first.id))
        assertEquals(recovery.id, fixture.funds.findRecovery(recovery.id)!!.id)
        val wholeSaved = fixture.recover(
            RecoveryDraft(3, day(2026, 3, 14), listOf(RecoveryLineDraft(first.id, "10"), RecoveryLineDraft(second.id, "10"))),
        ) as RecordRecoveryResult.Saved
        ReverseAgentRecoveryUseCase(fixture.funds).recovery(wholeSaved.id, day(2026, 3, 15))
        assertEquals(0L, fixture.funds.netRecovered(first.id))
        assertEquals(0L, fixture.funds.netRecovered(second.id))
        assertEquals(wholeSaved.id, fixture.funds.findRecovery(wholeSaved.id)!!.id)

        val openFunding = fixture.fund(
            FundingDraft(3, day(2026, 3, 16), listOf(FundingLineDraft(4, "20"))),
        ) as RecordFundingResult.Saved
        ReverseAgentFundingUseCase(fixture.funds).funding(openFunding.id, day(2026, 3, 17))
        val reversed = fixture.funds.findFunding(openFunding.id)!!
        assertEquals(0L, AgentFundBalances.recoverable(2000L, true, 0L))
        assertEquals(openFunding.id, reversed.id)
        assertTrue(reversed.reversedOnEpochDay != null)

        fixture.recover(RecoveryDraft(3, day(2026, 3, 18), listOf(RecoveryLineDraft(first.id, "10"))))
        assertEquals(
            ReverseFundingResult.StillRecovered,
            ReverseAgentFundingUseCase(fixture.funds).allocation(first.id, day(2026, 3, 18)),
        )
        val before = fixture.funds.audits.size
        assertEquals(
            ReverseFundingResult.StillRecovered,
            ReverseAgentFundingUseCase(fixture.funds).funding(funding.id, day(2026, 3, 19)),
        )
        assertEquals(before, fixture.funds.audits.size)
        assertEquals(funding.id, fixture.funds.findFunding(funding.id)!!.id)
    }

    private class Fixture(
        val installments: FakeInstallmentRepository,
        val collections: FakeCustomerCollectionRepository,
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
        installments.installments += Installment(4, 5, "RD5", "Meena", 3, day(2026, 5, 31), 15050, InstallmentStatus.Pending)
        installments.installments += Installment(8, 6, "RD6", "Ravi", 1, day(2026, 3, 10), 15050, InstallmentStatus.Pending)
        val collections = FakeCustomerCollectionRepository(installments, accounts)
        val funds = FakeAgentFundRepository(installments)
        return Fixture(
            installments,
            collections,
            funds,
            RecordAgentFundingUseCase(customers, accounts, installments, funds),
            RecordAgentRecoveryUseCase(customers, funds),
        )
    }

    private fun day(year: Int, month: Int, day: Int): Long = LocalDate.of(year, month, day).toEpochDay()
}
