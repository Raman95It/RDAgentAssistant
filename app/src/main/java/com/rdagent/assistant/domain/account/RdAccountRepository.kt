package com.rdagent.assistant.domain.account

interface RdAccountRepository {
    suspend fun findById(id: Long): RdAccount?

    suspend fun findByAccountNumber(accountNumber: String): RdAccount?

    suspend fun save(write: RdAccountWrite): Long

    suspend fun search(query: String, status: RdAccountStatus?): List<RdAccount>

    suspend fun listForCustomer(customerId: Long): List<RdAccount>
}
