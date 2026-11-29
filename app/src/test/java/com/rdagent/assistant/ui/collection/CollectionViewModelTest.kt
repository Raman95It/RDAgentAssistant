package com.rdagent.assistant.ui.collection

import androidx.lifecycle.SavedStateHandle
import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.collection.AddPaymentModeUseCase
import com.rdagent.assistant.domain.collection.CollectionDraft
import com.rdagent.assistant.domain.collection.CollectionLineDraft
import com.rdagent.assistant.domain.collection.CorrectCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.DailyCollectionSummaryUseCase
import com.rdagent.assistant.domain.collection.FakeCustomerCollectionRepository
import com.rdagent.assistant.domain.collection.GetCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.ListCollectionAuditsUseCase
import com.rdagent.assistant.domain.collection.ListCustomerCollectionsUseCase
import com.rdagent.assistant.domain.collection.ListOutstandingInstallmentsUseCase
import com.rdagent.assistant.domain.collection.ListPaymentModesUseCase
import com.rdagent.assistant.domain.collection.RecordCollectionResult
import com.rdagent.assistant.domain.collection.RecordCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.ReverseCustomerCollectionUseCase
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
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
class CollectionViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun openingListsDoesNotSave() = runBlocking {
        val fixture = fixture()
        fixture.record(CollectionDraft(3, day(2026, 3, 10), 1, "", listOf(CollectionLineDraft(2, "150.50"))))
        val calls = fixture.collections.recordCalls
        val outstanding = OutstandingCollectionsViewModel(ListOutstandingInstallmentsUseCase(fixture.collections))
        val summary = DailyCollectionSummaryViewModel(DailyCollectionSummaryUseCase(fixture.collections))
        summary.onDate(day(2026, 3, 11))
        assertEquals(calls, fixture.collections.recordCalls)
        assertEquals(3L, outstanding.state.value.rows.single().installmentId)
        assertEquals(0L, summary.state.value.collectedPaise)
        summary.onDate(day(2026, 3, 10))
        assertEquals(15050L, summary.state.value.collectedPaise)
        assertEquals(0L, summary.state.value.reversedPaise)
    }

    @Test
    fun outstandingRowShowsAmountCollectedAndRemaining() = runBlocking {
        val fixture = fixture()
        fixture.record(CollectionDraft(3, day(2026, 3, 10), 1, "", listOf(CollectionLineDraft(2, "40"))))
        val outstanding = OutstandingCollectionsViewModel(ListOutstandingInstallmentsUseCase(fixture.collections))
        val partial = outstanding.state.value.rows.single { it.installmentId == 2L }
        assertEquals("Meena", partial.customerName)
        assertEquals("RD5", partial.accountNumber)
        assertEquals(1, partial.installmentNumber)
        assertEquals(day(2026, 3, 10), partial.dueEpochDay)
        assertEquals(15050L, partial.amountPaise)
        assertEquals(4000L, partial.collectedPaise)
        assertEquals(11050L, partial.outstandingPaise)
    }

    @Test
    fun reversalDaySummaryKeepsTheOriginalCollectionDay() = runBlocking {
        val fixture = fixture()
        val saved = fixture.record(
            CollectionDraft(3, day(2026, 3, 10), 1, "REV-1", listOf(CollectionLineDraft(2, "40"))),
        ) as RecordCollectionResult.Saved
        ReverseCustomerCollectionUseCase(fixture.collections).collection(saved.id, day(2026, 3, 12))
        val summary = DailyCollectionSummaryViewModel(DailyCollectionSummaryUseCase(fixture.collections))
        summary.onDate(day(2026, 3, 10))
        assertEquals(4000L, summary.state.value.collectedPaise)
        assertEquals(0L, summary.state.value.reversedPaise)
        summary.onDate(day(2026, 3, 12))
        assertEquals(0L, summary.state.value.collectedPaise)
        assertEquals(4000L, summary.state.value.reversedPaise)
    }

    @Test
    fun failedCollectionStaysOpen() = runBlocking {
        val fixture = fixture()
        val viewModel = recordViewModel(fixture)
        viewModel.onCustomer(3)
        viewModel.onMode(1)
        viewModel.onAmount(2, "0")
        viewModel.save()
        assertEquals(RecordCollectionError.InvalidAmount, viewModel.state.value.error)
        assertFalse(viewModel.state.value.saved)
        viewModel.onAmount(2, "200")
        viewModel.save()
        assertEquals(RecordCollectionError.AboveOutstanding, viewModel.state.value.error)
        assertEquals(0, fixture.collections.recordCalls)
        fixture.record(CollectionDraft(3, day(2026, 3, 10), 1, "UTR9", listOf(CollectionLineDraft(2, "10"))))
        viewModel.onAmount(2, "10")
        viewModel.onReference("UTR9")
        viewModel.save()
        assertEquals(RecordCollectionError.DuplicateReference, viewModel.state.value.error)
        assertFalse(viewModel.state.value.saved)
    }

    @Test
    fun newPaymentModeIsStored() {
        val fixture = fixture()
        val viewModel = AddPaymentModeViewModel(AddPaymentModeUseCase(fixture.collections))
        viewModel.onName("Cheque")
        viewModel.save()
        assertTrue(viewModel.state.value.saved)
        assertTrue(fixture.collections.modes.any { it.name == "Cheque" })
    }

    @Test
    fun historyShowsAdvanceAndReversedCollection() = runBlocking {
        val fixture = fixture()
        fixture.customers.customers += Customer(4, "Ravi", null, "9000000001", null, null, true)
        fixture.accounts.accounts += RdAccount(6, 4, "Ravi", "RD6", 15050, null, null, null, RdAccountStatus.Active)
        fixture.installments.installments += Installment(
            7, 6, "RD6", "Ravi", 1, day(2026, 3, 10), 15050, InstallmentStatus.Pending,
        )
        val saved = fixture.record(
            CollectionDraft(3, day(2026, 3, 10), 1, "ADV-1", listOf(CollectionLineDraft(3, "10"))),
        ) as RecordCollectionResult.Saved
        val other = fixture.record(
            CollectionDraft(4, day(2026, 3, 10), 1, "OTHER", listOf(CollectionLineDraft(7, "10"))),
        ) as RecordCollectionResult.Saved
        ReverseCustomerCollectionUseCase(fixture.collections).collection(saved.id, day(2026, 3, 12))
        val history = CollectionHistoryViewModel(
            SavedStateHandle(mapOf("customerId" to 3L)),
            ListCustomerCollectionsUseCase(fixture.collections),
        )
        val collection = history.state.value.rows.single()
        assertTrue(collection.allocations.single().isAdvance(collection.collectedOnEpochDay))
        assertEquals(saved.id, collection.id)
        assertEquals("ADV-1", collection.referenceNumber)
        assertTrue(history.state.value.rows.none { it.customerId == 4L })
        val otherHistory = CollectionHistoryViewModel(
            SavedStateHandle(mapOf("customerId" to 4L)),
            ListCustomerCollectionsUseCase(fixture.collections),
        )
        assertEquals(other.id, otherHistory.state.value.rows.single().id)
        assertEquals("OTHER", otherHistory.state.value.rows.single().referenceNumber)
        val open = fixture.record(
            CollectionDraft(3, day(2026, 3, 10), 1, "R2", listOf(CollectionLineDraft(2, "10"))),
        ) as RecordCollectionResult.Saved
        val openCollection = fixture.collections.find(open.id)!!
        val correct = CorrectCollectionViewModel(
            SavedStateHandle(mapOf("collectionId" to open.id)),
            GetCustomerCollectionUseCase(fixture.collections),
            ListPaymentModesUseCase(fixture.collections),
            CorrectCustomerCollectionUseCase(fixture.installments, fixture.collections),
        )
        correct.onAmount(openCollection.allocations.single().id, "999")
        correct.save()
        assertEquals(RecordCollectionError.AboveOutstanding, correct.state.value.error)
        assertFalse(correct.state.value.saved)
        assertTrue(fixture.collections.audits(open.id).isEmpty())
    }

    private fun recordViewModel(fixture: Fixture): RecordCollectionViewModel {
        return RecordCollectionViewModel(
            SearchCustomersUseCase(fixture.customers),
            ListPaymentModesUseCase(fixture.collections),
            ListOutstandingInstallmentsUseCase(fixture.collections),
            fixture.record,
        )
    }

    private class Fixture(
        val customers: FakeCustomerRepository,
        val accounts: FakeRdAccountRepository,
        val installments: FakeInstallmentRepository,
        val collections: FakeCustomerCollectionRepository,
        val record: RecordCustomerCollectionUseCase,
    )

    private fun fixture(): Fixture {
        val customers = FakeCustomerRepository()
        customers.customers += Customer(3, "Meena", null, "9000000000", null, null, true)
        val accounts = FakeRdAccountRepository()
        accounts.accounts += RdAccount(5, 3, "Meena", "RD5", 15050, null, null, null, RdAccountStatus.Active)
        val installments = FakeInstallmentRepository()
        installments.installments += Installment(2, 5, "RD5", "Meena", 1, day(2026, 3, 10), 15050, InstallmentStatus.Pending)
        installments.installments += Installment(3, 5, "RD5", "Meena", 2, day(2026, 4, 30), 15050, InstallmentStatus.Pending)
        val collections = FakeCustomerCollectionRepository(installments, accounts)
        return Fixture(
            customers,
            accounts,
            installments,
            collections,
            RecordCustomerCollectionUseCase(customers, accounts, installments, collections),
        )
    }

    private fun day(year: Int, month: Int, day: Int): Long = LocalDate.of(year, month, day).toEpochDay()
}
