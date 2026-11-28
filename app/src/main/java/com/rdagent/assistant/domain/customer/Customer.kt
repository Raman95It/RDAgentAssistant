package com.rdagent.assistant.domain.customer

data class Customer(
    val id: Long,
    val name: String,
    val aliasName: String?,
    val mobileNumber: String,
    val address: String?,
    val photoFileName: String?,
    val active: Boolean,
)

sealed interface PhotoChange {
    data object Keep : PhotoChange

    data object Clear : PhotoChange

    data class Replace(val bytes: ByteArray) : PhotoChange
}

data class CustomerDraft(
    val id: Long?,
    val name: String,
    val aliasName: String,
    val mobileNumber: String,
    val address: String,
    val photo: PhotoChange,
)

sealed interface SaveCustomerResult {
    data class Saved(val id: Long) : SaveCustomerResult

    data object MissingName : SaveCustomerResult

    data object MissingMobile : SaveCustomerResult

    data object MobileAlreadyUsed : SaveCustomerResult
}
