package com.rdagent.assistant.ui.customer

import androidx.lifecycle.SavedStateHandle
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import com.rdagent.assistant.domain.customer.GetCustomerUseCase
import com.rdagent.assistant.domain.customer.SaveCustomerUseCase
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import com.rdagent.assistant.domain.customer.SetCustomerActiveUseCase
import com.rdagent.assistant.domain.customer.customer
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
class CustomerViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun listShowsEveryoneUntilTheSearchNarrowsThem() {
        val repository = FakeCustomerRepository()
        repository.customers += customer(id = 1, name = "Meena", mobileNumber = "9811111111")
        repository.customers += customer(id = 2, name = "Arun", mobileNumber = "9822222222", active = false)
        val viewModel = CustomerListViewModel(
            SearchCustomersUseCase(repository),
            GetCustomerUseCase(repository),
        )

        assertEquals(listOf(1L, 2L), viewModel.customers.value.map { it.id })

        viewModel.onQueryChange("arun")

        assertEquals(listOf(2L), viewModel.customers.value.map { it.id })
        assertFalse(viewModel.customers.value.single().active)

        viewModel.onQueryChange("nobody")

        assertTrue(viewModel.customers.value.isEmpty())
    }

    @Test
    fun profileShowsTheRecordAndKeepsTheIdWhenActivationChanges() {
        val repository = FakeCustomerRepository()
        repository.customers += customer(
            id = 9,
            name = "Meena",
            aliasName = "M",
            mobileNumber = "9811111111",
            address = "Chennai",
        )
        val viewModel = CustomerProfileViewModel(
            SavedStateHandle(mapOf("customerId" to 9L)),
            GetCustomerUseCase(repository),
            SetCustomerActiveUseCase(repository),
        )

        val shown = viewModel.state.value.customer
        assertEquals(9L, shown?.id)
        assertEquals("Meena", shown?.name)
        assertEquals("M", shown?.aliasName)
        assertEquals("9811111111", shown?.mobileNumber)
        assertEquals("Chennai", shown?.address)
        assertFalse(viewModel.state.value.accountsAssociated)
        assertFalse(viewModel.state.value.canManageAccounts)

        viewModel.setActive(false)

        assertEquals(9L, viewModel.state.value.customer?.id)
        assertFalse(viewModel.state.value.customer?.active ?: true)
    }

    @Test
    fun editorStaysOpenUntilAValidCreateReturnsTheAssignedId() {
        val repository = FakeCustomerRepository()
        repository.customers += customer(id = 3, mobileNumber = "9000000001")
        val viewModel = CustomerEditorViewModel(
            SavedStateHandle(),
            GetCustomerUseCase(repository),
            SaveCustomerUseCase(repository),
        )

        assertNull(viewModel.state.value.customerId)
        assertFalse(viewModel.state.value.showsReadOnlyId)

        viewModel.save()
        assertEquals(EditorError.MissingName, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)

        viewModel.onNameChange("Ravi")
        viewModel.save()
        assertEquals(EditorError.MissingMobile, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)

        viewModel.onMobileChange("9000000001")
        viewModel.save()
        assertEquals(EditorError.DuplicateMobile, viewModel.state.value.error)
        assertNull(viewModel.state.value.savedId)

        viewModel.onMobileChange("9000000008")
        viewModel.save()
        assertNull(viewModel.state.value.error)
        assertEquals(4L, viewModel.state.value.savedId)
    }

    @Test
    fun editShowsTheExistingIdAndDoesNotOfferANewOne() {
        val repository = FakeCustomerRepository()
        repository.customers += customer(id = 6, name = "Meena", mobileNumber = "9811111111")
        val viewModel = CustomerEditorViewModel(
            SavedStateHandle(mapOf("customerId" to 6L)),
            GetCustomerUseCase(repository),
            SaveCustomerUseCase(repository),
        )

        assertEquals(6L, viewModel.state.value.customerId)
        assertTrue(viewModel.state.value.showsReadOnlyId)
        assertEquals("Meena", viewModel.state.value.name)
    }
}
