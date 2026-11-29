package com.rdagent.assistant.data.account

import com.rdagent.assistant.data.db.CustomerDao
import com.rdagent.assistant.data.db.RdAccountDao
import com.rdagent.assistant.data.db.RdAccountEntity
import com.rdagent.assistant.data.db.RdAccountRow
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountRepository
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.RdAccountWrite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRdAccountRepository @Inject constructor(
    private val accounts: RdAccountDao,
    private val customers: CustomerDao,
) : RdAccountRepository {
    override suspend fun findById(id: Long): RdAccount? = withContext(Dispatchers.IO) {
        accounts.findById(id)?.toAccount()
    }

    override suspend fun findByAccountNumber(accountNumber: String): RdAccount? = withContext(Dispatchers.IO) {
        accounts.findByAccountNumber(accountNumber)?.toAccount()
    }

    override suspend fun save(write: RdAccountWrite): Long = withContext(Dispatchers.IO) {
        customers.findById(write.customerId) ?: error("Customer ${write.customerId} was not found")
        val existing = write.id?.let { accounts.findById(it) }
        val entity = RdAccountEntity(
            id = existing?.id ?: write.id ?: 0,
            customerId = existing?.customerId ?: write.customerId,
            accountNumber = write.accountNumber,
            installmentPaise = write.installmentPaise,
            openingEpochDay = write.openingEpochDay,
            maturityEpochDay = write.maturityEpochDay,
            interestRate = write.interestRate,
            status = write.status.stored(),
        )
        if (existing == null) {
            accounts.insert(entity)
        } else {
            accounts.update(entity)
            existing.id
        }
    }

    override suspend fun search(query: String, status: RdAccountStatus?): List<RdAccount> {
        return withContext(Dispatchers.IO) {
            accounts.search(query, status?.stored().orEmpty()).map { it.toAccount() }
        }
    }

    override suspend fun listForCustomer(customerId: Long): List<RdAccount> = withContext(Dispatchers.IO) {
        accounts.listForCustomer(customerId).map { it.toAccount() }
    }
}

private fun RdAccountRow.toAccount(): RdAccount {
    return RdAccount(
        id = id,
        customerId = customerId,
        customerName = customerName,
        accountNumber = accountNumber,
        installmentPaise = installmentPaise,
        openingEpochDay = openingEpochDay,
        maturityEpochDay = maturityEpochDay,
        interestRate = interestRate,
        status = RdAccountStatus.fromStored(status),
    )
}
