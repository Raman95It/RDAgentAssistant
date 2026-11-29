package com.rdagent.assistant.navigation

object AppNav {
    const val LOCK = "lock"
    const val HOME = "home"
    const val CUSTOMERS = "customers"
    const val CUSTOMER_NEW = "customer/new"
    const val CUSTOMER_PROFILE = "customer/{customerId}"
    const val CUSTOMER_EDIT = "customer/{customerId}/edit"
    const val RD_ACCOUNTS = "rd-accounts"
    const val RD_ACCOUNT_NEW = "rd-account/new"
    const val RD_ACCOUNT_NEW_FOR_CUSTOMER = "rd-account/new/{customerId}"
    const val RD_ACCOUNT_DETAIL = "rd-account/{accountId}"
    const val RD_ACCOUNT_EDIT = "rd-account/{accountId}/edit"
    const val INSTALLMENTS = "installments"
    const val INSTALLMENTS_BULK = "installments/bulk"
    const val INSTALLMENT_GENERATE = "rd-account/{accountId}/installments/generate"
    const val INSTALLMENT_HISTORY = "rd-account/{accountId}/installments"
    const val INSTALLMENT_DETAIL = "installment/{installmentId}"
    const val INSTALLMENT_CORRECT = "installment/{installmentId}/correct"
    const val COLLECTIONS = "collections"
    const val COLLECTIONS_NEW = "collections/new"
    const val COLLECTIONS_MODE_NEW = "collections/modes/new"
    const val COLLECTIONS_SUMMARY = "collections/summary"
    const val COLLECTIONS_CUSTOMERS = "collections/customers"
    const val COLLECTIONS_HISTORY = "collections/customer/{customerId}"
    const val COLLECTIONS_CORRECT = "collections/{collectionId}/correct"
    const val COLLECTIONS_DETAIL = "collections/{collectionId}"
    const val AGENT_FUNDS = "agent-funds"
    const val AGENT_FUNDS_NEW = "agent-funds/new"
    const val AGENT_FUNDS_RECOVER = "agent-funds/recover"
    const val AGENT_FUNDS_SUMMARY = "agent-funds/summary"
    const val AGENT_FUNDS_CUSTOMERS = "agent-funds/customers"
    const val AGENT_FUNDS_HISTORY = "agent-funds/customer/{customerId}"
    const val AGENT_FUNDS_RECOVERY_CORRECT = "agent-funds/recovery/{recoveryId}/correct"
    const val AGENT_FUNDS_RECOVERY_DETAIL = "agent-funds/recovery/{recoveryId}"
    const val AGENT_FUNDS_CORRECT = "agent-funds/{fundingId}/correct"
    const val AGENT_FUNDS_DETAIL = "agent-funds/{fundingId}"
    val destinations: List<String> = listOf(
        LOCK,
        HOME,
        CUSTOMERS,
        CUSTOMER_NEW,
        CUSTOMER_PROFILE,
        CUSTOMER_EDIT,
        RD_ACCOUNTS,
        RD_ACCOUNT_NEW,
        RD_ACCOUNT_NEW_FOR_CUSTOMER,
        RD_ACCOUNT_DETAIL,
        RD_ACCOUNT_EDIT,
        INSTALLMENTS,
        INSTALLMENTS_BULK,
        INSTALLMENT_GENERATE,
        INSTALLMENT_HISTORY,
        INSTALLMENT_DETAIL,
        INSTALLMENT_CORRECT,
        COLLECTIONS,
        COLLECTIONS_NEW,
        COLLECTIONS_MODE_NEW,
        COLLECTIONS_SUMMARY,
        COLLECTIONS_CUSTOMERS,
        COLLECTIONS_HISTORY,
        COLLECTIONS_CORRECT,
        COLLECTIONS_DETAIL,
        AGENT_FUNDS,
        AGENT_FUNDS_NEW,
        AGENT_FUNDS_RECOVER,
        AGENT_FUNDS_SUMMARY,
        AGENT_FUNDS_CUSTOMERS,
        AGENT_FUNDS_HISTORY,
        AGENT_FUNDS_RECOVERY_CORRECT,
        AGENT_FUNDS_RECOVERY_DETAIL,
        AGENT_FUNDS_CORRECT,
        AGENT_FUNDS_DETAIL,
    )
    const val startDestination: String = LOCK
    const val removeLockFromBackStack: Boolean = true

    fun customerProfile(id: Long): String = "customer/$id"

    fun customerEdit(id: Long): String = "customer/$id/edit"

    fun rdAccountNewForCustomer(customerId: Long): String = "rd-account/new/$customerId"

    fun rdAccountDetail(id: Long): String = "rd-account/$id"

    fun rdAccountEdit(id: Long): String = "rd-account/$id/edit"

    fun installmentHistory(accountId: Long): String = "rd-account/$accountId/installments"

    fun installmentGenerate(accountId: Long): String = "rd-account/$accountId/installments/generate"

    fun installmentDetail(id: Long): String = "installment/$id"

    fun installmentCorrect(id: Long): String = "installment/$id/correct"

    fun collectionHistory(customerId: Long): String = "collections/customer/$customerId"

    fun collectionDetail(id: Long): String = "collections/$id"

    fun collectionCorrect(id: Long): String = "collections/$id/correct"

    fun agentFundHistory(customerId: Long): String = "agent-funds/customer/$customerId"

    fun agentFundDetail(id: Long): String = "agent-funds/$id"

    fun agentFundCorrect(id: Long): String = "agent-funds/$id/correct"

    fun agentRecoveryDetail(id: Long): String = "agent-funds/recovery/$id"

    fun agentRecoveryCorrect(id: Long): String = "agent-funds/recovery/$id/correct"
}
