package com.rdagent.assistant.domain.account

class FakeRdAccountRepository : RdAccountRepository {
    val accounts = mutableListOf<RdAccount>()
    var saveCalls = 0
    var lastWrite: RdAccountWrite? = null

    override suspend fun findById(id: Long): RdAccount? = accounts.find { it.id == id }

    override suspend fun findByAccountNumber(accountNumber: String): RdAccount? {
        return accounts.find { it.accountNumber == accountNumber }
    }

    override suspend fun save(write: RdAccountWrite): Long {
        saveCalls += 1
        lastWrite = write
        val id = write.id ?: (accounts.maxOfOrNull { it.id }?.plus(1) ?: 1L)
        val existing = accounts.find { it.id == id }
        val account = RdAccount(
            id = id,
            customerId = write.customerId,
            customerName = existing?.customerName ?: "Customer ${write.customerId}",
            accountNumber = write.accountNumber,
            installmentPaise = write.installmentPaise,
            openingEpochDay = write.openingEpochDay,
            maturityEpochDay = write.maturityEpochDay,
            interestRate = write.interestRate,
            status = write.status,
        )
        accounts.removeAll { it.id == id }
        accounts += account
        return id
    }

    override suspend fun search(query: String, status: RdAccountStatus?): List<RdAccount> {
        return accounts.filter { RdAccountQuery.matches(it, query, status) }
    }

    override suspend fun listForCustomer(customerId: Long): List<RdAccount> {
        return accounts.filter { it.customerId == customerId }
    }
}
