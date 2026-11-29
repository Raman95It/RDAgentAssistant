package com.rdagent.assistant.domain.account

import com.rdagent.assistant.domain.customer.CustomerRepository

class SaveRdAccountUseCase(
    private val accounts: RdAccountRepository,
    private val customers: CustomerRepository,
) {
    suspend operator fun invoke(draft: RdAccountDraft): SaveRdAccountResult {
        val accountNumber = draft.accountNumber.trim()
        if (accountNumber.isEmpty()) {
            return SaveRdAccountResult.MissingAccountNumber
        }
        val installmentPaise = RdInstallment.parseRupeesToPaise(draft.installmentRupees)
            ?: return SaveRdAccountResult.InvalidInstallment
        val existing = draft.id?.let { accounts.findById(it) }
        val customerId = existing?.customerId ?: draft.customerId
        if (customerId == null || customers.findById(customerId) == null) {
            return SaveRdAccountResult.MissingCustomer
        }
        val other = accounts.findByAccountNumber(accountNumber)
        if (other != null && other.id != draft.id) {
            return SaveRdAccountResult.AccountNumberAlreadyUsed
        }
        val interestRate = draft.interestRate.trim().ifEmpty { null }
        val id = accounts.save(
            RdAccountWrite(
                id = draft.id,
                customerId = customerId,
                accountNumber = accountNumber,
                installmentPaise = installmentPaise,
                openingEpochDay = draft.openingEpochDay,
                maturityEpochDay = draft.maturityEpochDay,
                interestRate = interestRate,
                status = draft.status,
            ),
        )
        return SaveRdAccountResult.Saved(id)
    }
}

class GetRdAccountUseCase(
    private val accounts: RdAccountRepository,
) {
    suspend operator fun invoke(id: Long): RdAccount? = accounts.findById(id)
}

class SearchRdAccountsUseCase(
    private val accounts: RdAccountRepository,
) {
    suspend operator fun invoke(query: String, filter: RdAccountStatusFilter): List<RdAccount> {
        return accounts.search(query, filter.toStatus())
    }
}

class ListRdAccountsForCustomerUseCase(
    private val accounts: RdAccountRepository,
) {
    suspend operator fun invoke(customerId: Long): List<RdAccount> {
        return accounts.listForCustomer(customerId)
    }
}

private fun RdAccountStatusFilter.toStatus(): RdAccountStatus? {
    return when (this) {
        RdAccountStatusFilter.All -> null
        RdAccountStatusFilter.Active -> RdAccountStatus.Active
        RdAccountStatusFilter.Matured -> RdAccountStatus.Matured
        RdAccountStatusFilter.Closed -> RdAccountStatus.Closed
        RdAccountStatusFilter.Inactive -> RdAccountStatus.Inactive
    }
}
