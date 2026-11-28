package com.rdagent.assistant.domain.customer

class SaveCustomerUseCase(
    private val repository: CustomerRepository,
) {
    suspend operator fun invoke(draft: CustomerDraft): SaveCustomerResult {
        val name = draft.name.trim()
        val mobileNumber = draft.mobileNumber.trim()
        if (name.isEmpty()) {
            return SaveCustomerResult.MissingName
        }
        if (mobileNumber.isEmpty()) {
            return SaveCustomerResult.MissingMobile
        }
        val existing = repository.findByMobile(mobileNumber)
        if (existing != null && existing.id != draft.id) {
            return SaveCustomerResult.MobileAlreadyUsed
        }
        val id = repository.save(
            draft.copy(
                name = name,
                aliasName = draft.aliasName.trim(),
                mobileNumber = mobileNumber,
                address = draft.address.trim(),
            ),
        )
        return SaveCustomerResult.Saved(id)
    }
}

class SetCustomerActiveUseCase(
    private val repository: CustomerRepository,
) {
    suspend operator fun invoke(id: Long, active: Boolean): Customer {
        return repository.setActive(id, active)
    }
}

class GetCustomerUseCase(
    private val repository: CustomerRepository,
) {
    suspend operator fun invoke(id: Long): Customer? = repository.findById(id)

    suspend fun photoPath(fileName: String): String? = repository.photoPath(fileName)
}

class SearchCustomersUseCase(
    private val repository: CustomerRepository,
) {
    suspend operator fun invoke(query: String): List<Customer> = repository.search(query)
}
