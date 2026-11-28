package com.rdagent.assistant.domain.customer

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveCustomerUseCaseTest {
    @Test
    fun rejectsMissingNameMissingMobileAndANumberUsedBySomeoneElse() = runBlocking {
        val repository = FakeCustomerRepository()
        repository.customers += customer(id = 4, mobileNumber = "9000000001")
        val save = SaveCustomerUseCase(repository)
        val base = draft(name = "Ravi", mobileNumber = "9000000002")

        assertEquals(SaveCustomerResult.MissingName, save(base.copy(name = "  ")))
        assertEquals(SaveCustomerResult.MissingMobile, save(base.copy(mobileNumber = " ")))
        assertEquals(
            SaveCustomerResult.MobileAlreadyUsed,
            save(base.copy(mobileNumber = "9000000001")),
        )
        assertEquals(0, repository.saveCalls)
    }

    @Test
    fun keepsTheCustomersOwnNumberAndTrimsTheStoredFields() = runBlocking {
        val repository = FakeCustomerRepository()
        repository.customers += customer(id = 4, name = "Ravi", mobileNumber = "9000000001")
        val save = SaveCustomerUseCase(repository)

        val result = save(
            draft(id = 4, name = " Ravi ", mobileNumber = " 9000000001 ", aliasName = " R "),
        )

        assertEquals(SaveCustomerResult.Saved(4), result)
        assertEquals("Ravi", repository.findById(4)?.name)
        assertEquals("9000000001", repository.findById(4)?.mobileNumber)
        assertEquals("R", repository.findById(4)?.aliasName)
    }

    @Test
    fun createDoesNotAcceptATypedId() = runBlocking {
        val repository = FakeCustomerRepository()
        val save = SaveCustomerUseCase(repository)

        val result = save(draft(id = null, name = "Meena", mobileNumber = "9000000003"))

        val saved = result as SaveCustomerResult.Saved
        assertTrue(saved.id > 0L)
        assertNull(repository.lastDraft?.id)
        assertEquals(saved.id, repository.customers.single().id)
    }
}

class SetCustomerActiveUseCaseTest {
    @Test
    fun activationKeepsTheSameCustomer() = runBlocking {
        val repository = FakeCustomerRepository()
        repository.customers += customer(id = 8, active = true)
        val setActive = SetCustomerActiveUseCase(repository)

        val inactive = setActive(8, false)
        val active = setActive(8, true)

        assertEquals(8L, inactive.id)
        assertEquals(8L, active.id)
        assertTrue(active.active)
        assertEquals(8L, repository.findById(8)?.id)
    }
}
