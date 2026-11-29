package com.rdagent.assistant.domain.account

import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.FakeCustomerRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RdAccountUseCaseTest {
    @Test
    fun saveRejectsABlankNumberADuplicateAMissingCustomerAndABadInstallment() = runBlocking {
        val customers = FakeCustomerRepository()
        customers.customers += customer(id = 3, name = "Meena")
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 8, customerId = 3, accountNumber = "RD100")
        val save = SaveRdAccountUseCase(accounts, customers)

        assertEquals(SaveRdAccountResult.MissingAccountNumber, save(draft(accountNumber = "  ")))
        assertEquals(0, accounts.saveCalls)

        assertEquals(SaveRdAccountResult.AccountNumberAlreadyUsed, save(draft(accountNumber = "RD100")))
        assertEquals(SaveRdAccountResult.MissingCustomer, save(draft(customerId = 99)))
        assertEquals(SaveRdAccountResult.InvalidInstallment, save(draft(installmentRupees = "")))
        assertEquals(SaveRdAccountResult.InvalidInstallment, save(draft(installmentRupees = "0")))
        assertEquals(SaveRdAccountResult.InvalidInstallment, save(draft(installmentRupees = "-1")))
        assertEquals(SaveRdAccountResult.InvalidInstallment, save(draft(installmentRupees = "150.501")))
        assertEquals(0, accounts.saveCalls)
    }

    @Test
    fun saveStoresRupeesAsPaiseAndAssignsDifferentIds() = runBlocking {
        val customers = FakeCustomerRepository()
        customers.customers += customer(id = 3, name = "Meena")
        val accounts = FakeRdAccountRepository()
        val save = SaveRdAccountUseCase(accounts, customers)

        val first = save(draft(accountNumber = "RD1", installmentRupees = "150.50"))
        val second = save(draft(accountNumber = "RD2", installmentRupees = "10"))

        assertEquals(15050L, accounts.accounts.first { it.accountNumber == "RD1" }.installmentPaise)
        val firstId = (first as SaveRdAccountResult.Saved).id
        val secondId = (second as SaveRdAccountResult.Saved).id
        assertNotEquals(firstId, secondId)
        assertEquals(RdAccountStatus.Active, accounts.accounts.first().status)
    }

    @Test
    fun editKeepsTheOriginalCustomerAndLocalId() = runBlocking {
        val customers = FakeCustomerRepository()
        customers.customers += customer(id = 5, name = "Meena")
        customers.customers += customer(id = 9, name = "Arun")
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 4, customerId = 5, accountNumber = "RD4")
        val save = SaveRdAccountUseCase(accounts, customers)

        val result = save(
            draft(
                id = 4,
                customerId = 9,
                accountNumber = "RD4",
                installmentRupees = "20.00",
                status = RdAccountStatus.Matured,
            ),
        )

        assertEquals(SaveRdAccountResult.Saved(4), result)
        val stored = accounts.accounts.single()
        assertEquals(4L, stored.id)
        assertEquals(5L, stored.customerId)
        assertEquals(2000L, stored.installmentPaise)
        assertEquals(RdAccountStatus.Matured, stored.status)
    }

    @Test
    fun searchAndCustomerLookupKeepEveryStatus() = runBlocking {
        val accounts = FakeRdAccountRepository()
        accounts.accounts += account(id = 1, customerId = 3, customerName = "Meena", accountNumber = "RD100", status = RdAccountStatus.Active)
        accounts.accounts += account(id = 2, customerId = 4, customerName = "Arun", accountNumber = "RD200", status = RdAccountStatus.Closed)
        accounts.accounts += account(id = 3, customerId = 3, customerName = "Meena", accountNumber = "RD300", status = RdAccountStatus.Inactive)
        val search = SearchRdAccountsUseCase(accounts)
        val list = ListRdAccountsForCustomerUseCase(accounts)

        assertEquals(listOf(1L, 2L, 3L), search("", RdAccountStatusFilter.All).map { it.id })
        assertEquals(listOf(1L), search("rd100", RdAccountStatusFilter.All).map { it.id })
        assertEquals(listOf(1L, 3L), search("meena", RdAccountStatusFilter.All).map { it.id })
        assertTrue(search("nobody", RdAccountStatusFilter.All).isEmpty())
        val closed = search("RD200", RdAccountStatusFilter.All).single()
        assertEquals(RdAccountStatus.Closed, closed.status)
        assertEquals(listOf(1L), search("", RdAccountStatusFilter.Active).map { it.id })
        assertEquals(3, accounts.accounts.size)
        assertEquals(listOf(1L, 3L), list(3).map { it.id })
        assertNull(list(3).find { it.customerId != 3L })
    }

    private fun draft(
        id: Long? = null,
        customerId: Long? = 3L,
        accountNumber: String = "RD1",
        installmentRupees: String = "150.50",
        status: RdAccountStatus = RdAccountStatus.Active,
    ): RdAccountDraft {
        return RdAccountDraft(
            id = id,
            customerId = customerId,
            accountNumber = accountNumber,
            installmentRupees = installmentRupees,
            openingEpochDay = null,
            maturityEpochDay = null,
            interestRate = "",
            status = status,
        )
    }

    private fun customer(id: Long, name: String): Customer {
        return Customer(
            id = id,
            name = name,
            aliasName = null,
            mobileNumber = "900000000$id",
            address = null,
            photoFileName = null,
            active = true,
        )
    }

    private fun account(
        id: Long,
        customerId: Long,
        customerName: String = "Customer $customerId",
        accountNumber: String,
        status: RdAccountStatus = RdAccountStatus.Active,
    ): RdAccount {
        return RdAccount(
            id = id,
            customerId = customerId,
            customerName = customerName,
            accountNumber = accountNumber,
            installmentPaise = 100,
            openingEpochDay = null,
            maturityEpochDay = null,
            interestRate = null,
            status = status,
        )
    }
}
