package com.rdagent.assistant.domain.customer

interface CustomerRepository {
    suspend fun findById(id: Long): Customer?

    suspend fun findByMobile(mobileNumber: String): Customer?

    suspend fun save(draft: CustomerDraft): Long

    suspend fun setActive(id: Long, active: Boolean): Customer

    suspend fun search(query: String): List<Customer>

    suspend fun photoPath(fileName: String): String?
}

object CustomerQuery {
    fun matches(customer: Customer, query: String): Boolean {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return true
        }
        val needle = trimmed.lowercase()
        return customer.name.lowercase().contains(needle) ||
            customer.mobileNumber.lowercase().contains(needle) ||
            customer.id.toString().contains(trimmed)
    }
}
