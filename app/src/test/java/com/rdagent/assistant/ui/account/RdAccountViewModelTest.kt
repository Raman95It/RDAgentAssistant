package com.rdagent.assistant.ui.account

import androidx.lifecycle.SavedStateHandle
import com.rdagent.assistant.domain.account.FakeRdAccountRepository
import com.rdagent.assistant.domain.account.GetRdAccountUseCase
import com.rdagent.assistant.domain.account.ListRdAccountsForCustomerUseCase
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.SaveRdAccountUseCase
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import com.rdagent.assistant.domain.customer.GetCustomerUseCase
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RdAccountViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun editorStaysOpenForEachFailedSaveAndReturnsTheIdForAValidSave() {
        val customers = FakeCustomerRepository()
        customers.customers += customer(3, "Meena")
        val accounts = FakeRdAccountRepository()
        accounts.accounts += stored(id = 8, customerId = 3, accountNumber = "RD100")
        val viewModel = editor(SavedStateHandle(), customers, accounts)

        viewModel.onAccountNumberChange(" ")
        viewModel.save()
        assertEquals(RdEditorError.MissingAccountNumber, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)

        viewModel.onAccountNumberChange("RD100")
        viewModel.onInstallmentChange("10")
        viewModel.onCustomerChange(3)
        viewModel.save()
        assertEquals(RdEditorError.DuplicateAccountNumber, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)

        viewModel.onAccountNumberChange("RD8")
        viewModel.onInstallmentChange("10.125")
        viewModel.save()
        assertEquals(RdEditorError.InvalidInstallment, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)

        val missingCustomer = editor(SavedStateHandle(), customers, accounts)
        missingCustomer.onAccountNumberChange("RD9")
        missingCustomer.onInstallmentChange("10")
        missingCustomer.save()
        assertEquals(RdEditorError.MissingCustomer, missingCustomer.state.value.error)
        assertNull(missingCustomer.state.value.savedId)

        viewModel.onInstallmentChange("10")
        viewModel.save()
        assertNull(viewModel.state.value.error)
        assertEquals(9L, viewModel.state.value.savedId)
    }

    @Test
    fun editShowsTheLocalIdAndDoesNotOfferAnotherCustomer() {
        val customers = FakeCustomerRepository()
        customers.customers += customer(5, "Meena")
        customers.customers += customer(9, "Arun")
        val accounts = FakeRdAccountRepository()
        accounts.accounts += stored(id = 4, customerId = 5, accountNumber = "RD4", customerName = "Meena")
        val viewModel = editor(SavedStateHandle(mapOf("accountId" to 4L)), customers, accounts)

        assertEquals(4L, viewModel.state.value.accountId)
        assertTrue(viewModel.state.value.showsReadOnlyId)
        assertTrue(viewModel.state.value.customerFixed)
        assertEquals(5L, viewModel.state.value.customerId)
        viewModel.onCustomerChange(9)
        assertEquals(5L, viewModel.state.value.customerId)
    }

    @Test
    fun detailShowsTheStoredFields() {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += stored(
            id = 4,
            customerId = 5,
            accountNumber = "RD4",
            customerName = "Meena",
            installmentPaise = 15050,
            interestRate = "7.5",
        )
        val viewModel = RdAccountDetailViewModel(
            SavedStateHandle(mapOf("accountId" to 4L)),
            GetRdAccountUseCase(accounts),
        )

        val shown = viewModel.state.value.account
        assertEquals(4L, shown?.id)
        assertEquals("RD4", shown?.accountNumber)
        assertEquals("Meena", shown?.customerName)
        assertEquals(15050L, shown?.installmentPaise)
        assertEquals("7.5", shown?.interestRate)
    }

    @Test
    fun profileListsOnlyThatCustomersAccounts() {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += stored(id = 1, customerId = 3, accountNumber = "RD1")
        accounts.accounts += stored(id = 2, customerId = 4, accountNumber = "RD2")
        val viewModel = CustomerAccountsViewModel(
            SavedStateHandle(mapOf("customerId" to 3L)),
            ListRdAccountsForCustomerUseCase(accounts),
        )

        assertEquals(listOf(1L), viewModel.accounts.value.map { it.id })
    }

    private fun editor(
        handle: SavedStateHandle,
        customers: FakeCustomerRepository,
        accounts: FakeRdAccountRepository,
    ): RdAccountEditorViewModel {
        return RdAccountEditorViewModel(
            handle,
            GetRdAccountUseCase(accounts),
            GetCustomerUseCase(customers),
            SearchCustomersUseCase(customers),
            SaveRdAccountUseCase(accounts, customers),
        )
    }

    private fun customer(id: Long, name: String): Customer {
        return Customer(id, name, null, "900000000$id", null, null, true)
    }

    private fun stored(
        id: Long,
        customerId: Long,
        accountNumber: String,
        customerName: String = "Customer $customerId",
        installmentPaise: Long = 100,
        interestRate: String? = null,
    ): RdAccount {
        return RdAccount(
            id = id,
            customerId = customerId,
            customerName = customerName,
            accountNumber = accountNumber,
            installmentPaise = installmentPaise,
            openingEpochDay = null,
            maturityEpochDay = null,
            interestRate = interestRate,
            status = RdAccountStatus.Active,
        )
    }
}
