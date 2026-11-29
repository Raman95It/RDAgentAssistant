package com.rdagent.assistant.domain.collection

import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountDraft
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.SaveRdAccountUseCase
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import com.rdagent.assistant.domain.installment.CorrectInstallmentResult
import com.rdagent.assistant.domain.installment.CorrectInstallmentUseCase
import com.rdagent.assistant.domain.installment.FakeInstallmentRepository
import com.rdagent.assistant.domain.installment.GenerateInstallmentsUseCase
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.InstallmentCorrectionDraft
import com.rdagent.assistant.domain.installment.InstallmentStatus
import com.rdagent.assistant.domain.installment.PlaceBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.PreviewBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.FakeBulkInstallmentRunRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CustomerCollectionUseCaseTest {
    @Test
    fun recordsPaiseForOneCustomerAndRejectsABadCollection() = runBlocking {
        val fixture = fixture()
        val record = fixture.record
        val day = day(2026, 3, 10)

        assertEquals(RecordCollectionResult.MissingCustomer, record(draft(customerId = null)))
        assertEquals(RecordCollectionResult.InvalidAmount, record(draft(amount = "")))
        assertEquals(RecordCollectionResult.InvalidAmount, record(draft(amount = "0")))
        assertEquals(RecordCollectionResult.InvalidAmount, record(draft(amount = "-1")))
        assertEquals(RecordCollectionResult.InvalidAmount, record(draft(amount = "1.234")))
        assertEquals(RecordCollectionResult.NoInstallment, record(draft(lines = emptyList())))
        assertEquals(
            RecordCollectionResult.WrongCustomer,
            record(draft(lines = listOf(CollectionLineDraft(99, "10")))),
        )
        fixture.installments.installments += installment(id = 8, accountId = 6, number = 1)
        fixture.accounts.accounts += account(id = 6, customerId = 4, number = "RD6")
        assertEquals(
            RecordCollectionResult.WrongCustomer,
            record(draft(lines = listOf(CollectionLineDraft(8, "10")))),
        )

        val saved = record(draft(amount = "150.50", collectedOn = day)) as RecordCollectionResult.Saved
        val stored = fixture.collections.find(saved.id)!!
        assertEquals(15050L, stored.allocations.single().amountPaise)
        assertEquals(saved.id, stored.id)

        val two = record(
            draft(
                collectedOn = day,
                lines = listOf(CollectionLineDraft(3, "10"), CollectionLineDraft(4, "20")),
            ),
        ) as RecordCollectionResult.Saved
        val both = fixture.collections.find(two.id)!!
        assertEquals(2, both.allocations.size)
        assertEquals(3000L, both.totalPaise)
        assertEquals(0, fixture.collections.recordCalls - 2)
    }

    @Test
    fun savingGeneratingOrABulkRunDoesNotCollect() = runBlocking {
        val customers = FakeCustomerRepository()
        customers.customers += Customer(3, "Meena", null, "9000000000", null, null, true)
        val accounts = FakeRdAccountRepository()
        val installments = FakeInstallmentRepository()
        val collections = FakeCustomerCollectionRepository(installments, accounts)
        SaveRdAccountUseCase(accounts, customers)(
            RdAccountDraft(null, 3, "RD9", "150", null, null, "", RdAccountStatus.Active),
        )
        accounts.accounts += account(id = 5, customerId = 3, number = "RD5")
        GenerateInstallmentsUseCase(installments, accounts)(
            com.rdagent.assistant.domain.installment.InstallmentSeriesDraft(
                accountId = 5,
                firstNumber = "1",
                count = "1",
                firstDueEpochDay = day(2026, 3, 31),
                intervalMonths = "1",
                amountRupees = "150",
            ),
        )
        val runs = FakeBulkInstallmentRunRepository(installments)
        PlaceBulkInstallmentRunUseCase(
            PreviewBulkInstallmentRunUseCase(accounts, installments, runs),
            runs,
        )(2026, 3)
        assertTrue(collections.collections.isEmpty())
        assertEquals(0, collections.recordCalls)
    }

    @Test
    fun partialFullAndAdvancePaymentsSetTheStatus() = runBlocking {
        val fixture = fixture()
        val record = fixture.record
        val collectedOn = day(2026, 3, 10)
        val future = fixture.installments.installments.first { it.id == 3L }

        val partial = record(draft(amount = "40.00", collectedOn = collectedOn)) as RecordCollectionResult.Saved
        val storedPartial = fixture.collections.find(partial.id)!!
        assertEquals(4000L, storedPartial.allocations.single().amountPaise)
        assertEquals(11050L, fixture.collections.netCollected(2).let { 15050L - it })
        assertEquals(InstallmentStatus.PartiallyPaid, fixture.installments.findById(2)!!.status)
        assertFalse(storedPartial.allocations.single().isAdvance(collectedOn))

        assertEquals(
            RecordCollectionResult.AboveOutstanding,
            record(draft(amount = "200", collectedOn = collectedOn)),
        )
        assertEquals(1, fixture.collections.collections.size)

        record(draft(amount = "110.50", collectedOn = collectedOn))
        assertEquals(InstallmentStatus.Paid, fixture.installments.findById(2)!!.status)
        assertEquals(0L, 15050L - fixture.collections.netCollected(2))
        val advance = record(
            draft(lines = listOf(CollectionLineDraft(3, "10")), collectedOn = collectedOn),
        ) as RecordCollectionResult.Saved
        val storedAdvance = fixture.collections.find(advance.id)!!.allocations.single()
        assertTrue(future.dueEpochDay > collectedOn)
        assertTrue(storedAdvance.isAdvance(collectedOn))
        assertEquals(InstallmentStatus.PartiallyPaid, fixture.installments.findById(3)!!.status)
        assertEquals(InstallmentStatus.Pending, fixture.installments.findById(4)!!.status)
        assertTrue(fixture.collections.collections.none { it.referenceNumber == "agent-funded" })
    }

    @Test
    fun modesAndReferencesFollowTheCollectionRules() = runBlocking {
        val fixture = fixture()
        val modes = fixture.collections.modes().map { it.name }
        assertEquals(listOf("Cash", "UPI", "Bank Transfer"), modes)
        val added = AddPaymentModeUseCase(fixture.collections)("Cheque") as AddPaymentModeResult.Saved
        assertEquals(AddPaymentModeResult.DuplicateName, AddPaymentModeUseCase(fixture.collections)("cash"))
        assertEquals(AddPaymentModeResult.InvalidName, AddPaymentModeUseCase(fixture.collections)("  "))
        val saved = fixture.record(
            draft(modeId = added.id, reference = "UTR1", amount = "10"),
        ) as RecordCollectionResult.Saved
        assertEquals(added.id, fixture.collections.find(saved.id)!!.modeId)
        assertEquals(
            RecordCollectionResult.DuplicateReference,
            fixture.record(draft(reference = "UTR1", amount = "10", lines = listOf(CollectionLineDraft(3, "10")))),
        )
        val firstCash = fixture.record(draft(reference = "  ", amount = "10", lines = listOf(CollectionLineDraft(3, "10"))))
        val secondCash = fixture.record(draft(reference = "", amount = "10", lines = listOf(CollectionLineDraft(4, "10"))))
        assertTrue(firstCash is RecordCollectionResult.Saved)
        assertTrue(secondCash is RecordCollectionResult.Saved)
    }

    @Test
    fun correctionAndReversalKeepAnAuditAndRestoreTheBalance() = runBlocking {
        val fixture = fixture()
        val saved = fixture.record(draft(amount = "50", reference = "R1")) as RecordCollectionResult.Saved
        val collection = fixture.collections.find(saved.id)!!
        val allocationId = collection.allocations.single().id
        val corrected = CorrectCustomerCollectionUseCase(fixture.installments, fixture.collections)(
            CollectionCorrectionDraft(
                collectionId = saved.id,
                collectedOnEpochDay = collection.collectedOnEpochDay,
                modeId = collection.modeId,
                reference = "R1",
                amounts = mapOf(allocationId to "40.00"),
            ),
            changedAtEpochMillis = 50L,
        )
        assertTrue(corrected is CorrectCollectionResult.Saved)
        assertEquals(4000L, fixture.collections.find(saved.id)!!.allocations.single().amountPaise)
        assertEquals(InstallmentStatus.PartiallyPaid, fixture.installments.findById(2)!!.status)
        val audit = ListCollectionAuditsUseCase(fixture.collections)(saved.id).single()
        assertEquals(5000L, audit.previousAmountPaise)
        assertEquals(50L, audit.changedAtEpochMillis)
        val beforeOpen = fixture.collections.find(saved.id)
        ListCollectionAuditsUseCase(fixture.collections)(saved.id)
        assertEquals(beforeOpen, fixture.collections.find(saved.id))

        val rejected = CorrectCustomerCollectionUseCase(fixture.installments, fixture.collections)(
            CollectionCorrectionDraft(
                collectionId = saved.id,
                collectedOnEpochDay = collection.collectedOnEpochDay,
                modeId = collection.modeId,
                reference = "R1",
                amounts = mapOf(allocationId to "999"),
            ),
        )
        assertEquals(CorrectCollectionResult.AboveOutstanding, rejected)
        assertEquals(4000L, fixture.collections.find(saved.id)!!.allocations.single().amountPaise)
        assertEquals(1, fixture.collections.audits(saved.id).size)

        val reverse = ReverseCustomerCollectionUseCase(fixture.collections)
        val reversed = reverse.allocation(allocationId, day(2026, 3, 12), 60L)
        assertTrue(reversed is ReverseCollectionResult.Saved)
        assertEquals(0L, fixture.collections.netCollected(2))
        assertEquals(InstallmentStatus.Pending, fixture.installments.findById(2)!!.status)
        assertEquals(saved.id, fixture.collections.find(saved.id)!!.id)

        val both = fixture.record(
            draft(lines = listOf(CollectionLineDraft(2, "10"), CollectionLineDraft(3, "10"))),
        ) as RecordCollectionResult.Saved
        reverse.collection(both.id, day(2026, 3, 13), 70L)
        assertEquals(0L, fixture.collections.netCollected(2))
        assertEquals(0L, fixture.collections.netCollected(3))
        assertEquals(InstallmentStatus.Pending, fixture.installments.findById(2)!!.status)
        assertEquals(InstallmentStatus.Pending, fixture.installments.findById(3)!!.status)
        assertEquals(both.id, fixture.collections.find(both.id)!!.id)
    }

    @Test
    fun installmentAmountStaysFixedAfterACollection() = runBlocking {
        val fixture = fixture()
        fixture.record(draft(amount = "10"))
        val correct = CorrectInstallmentUseCase(fixture.installments, fixture.collections)
        val due = fixture.installments.findById(2)!!.dueEpochDay
        val refused = correct(InstallmentCorrectionDraft(2, "1", due, "200"))
        assertEquals(CorrectInstallmentResult.CollectedAmount, refused)
        assertEquals(15050L, fixture.installments.findById(2)!!.amountPaise)
        assertEquals(InstallmentStatus.PartiallyPaid, fixture.installments.findById(2)!!.status)
        val nextDue = day(2026, 4, 2)
        val saved = correct(InstallmentCorrectionDraft(2, "1", nextDue, "150.50"))
        assertTrue(saved is CorrectInstallmentResult.Saved)
        assertEquals(nextDue, fixture.installments.findById(2)!!.dueEpochDay)
        assertEquals(InstallmentStatus.PartiallyPaid, fixture.installments.findById(2)!!.status)
        assertNull(fixture.collections.collections.single().reversedOnEpochDay)
    }

    private class Fixture(
        val customers: FakeCustomerRepository,
        val accounts: FakeRdAccountRepository,
        val installments: FakeInstallmentRepository,
        val collections: FakeCustomerCollectionRepository,
    ) {
        val record = RecordCustomerCollectionUseCase(customers, accounts, installments, collections)
    }

    private fun fixture(): Fixture {
        val customers = FakeCustomerRepository()
        customers.customers += Customer(3, "Meena", null, "9000000000", null, null, true)
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 5, customerId = 3, number = "RD5")
        val installments = FakeInstallmentRepository()
        installments.installments += installment(id = 2, accountId = 5, number = 1, due = day(2026, 3, 10))
        installments.installments += installment(id = 3, accountId = 5, number = 2, due = day(2026, 4, 30))
        installments.installments += installment(id = 4, accountId = 5, number = 3, due = day(2026, 2, 28))
        val collections = FakeCustomerCollectionRepository(installments, accounts)
        return Fixture(customers, accounts, installments, collections)
    }

    private fun draft(
        customerId: Long? = 3,
        collectedOn: Long? = day(2026, 3, 10),
        modeId: Long? = 1,
        reference: String = "",
        amount: String = "10",
        lines: List<CollectionLineDraft>? = null,
    ): CollectionDraft {
        return CollectionDraft(
            customerId = customerId,
            collectedOnEpochDay = collectedOn,
            modeId = modeId,
            reference = reference,
            lines = lines ?: listOf(CollectionLineDraft(2, amount)),
        )
    }

    private fun account(id: Long, customerId: Long, number: String): RdAccount {
        return RdAccount(id, customerId, "Meena", number, 15050, null, null, null, RdAccountStatus.Active)
    }

    private fun installment(id: Long, accountId: Long, number: Int, due: Long = day(2026, 3, 31)): Installment {
        return Installment(id, accountId, "RD$accountId", "Meena", number, due, 15050, InstallmentStatus.Pending)
    }

    private fun day(year: Int, month: Int, day: Int): Long = LocalDate.of(year, month, day).toEpochDay()
}
