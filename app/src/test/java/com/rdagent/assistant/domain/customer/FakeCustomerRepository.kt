package com.rdagent.assistant.domain.customer

class FakeCustomerRepository : CustomerRepository {
    val customers = mutableListOf<Customer>()
    var saveCalls = 0
    var lastDraft: CustomerDraft? = null

    override suspend fun findById(id: Long): Customer? = customers.find { it.id == id }

    override suspend fun findByMobile(mobileNumber: String): Customer? {
        return customers.find { it.mobileNumber == mobileNumber }
    }

    override suspend fun save(draft: CustomerDraft): Long {
        saveCalls += 1
        lastDraft = draft
        val id = draft.id ?: (customers.maxOfOrNull { it.id }?.plus(1) ?: 1L)
        val customer = Customer(
            id = id,
            name = draft.name,
            aliasName = draft.aliasName.ifEmpty { null },
            mobileNumber = draft.mobileNumber,
            address = draft.address.ifEmpty { null },
            photoFileName = null,
            active = customers.find { it.id == id }?.active ?: true,
        )
        customers.removeAll { it.id == id }
        customers += customer
        return id
    }

    override suspend fun setActive(id: Long, active: Boolean): Customer {
        val existing = customers.first { it.id == id }
        val updated = existing.copy(active = active)
        customers.removeAll { it.id == id }
        customers += updated
        return updated
    }

    override suspend fun search(query: String): List<Customer> {
        return customers.filter { CustomerQuery.matches(it, query) }
    }

    override suspend fun photoPath(fileName: String): String? = null
}
