package com.rdagent.assistant.navigation

object AppNav {
    const val LOCK = "lock"
    const val HOME = "home"
    const val CUSTOMERS = "customers"
    const val CUSTOMER_NEW = "customer/new"
    const val CUSTOMER_PROFILE = "customer/{customerId}"
    const val CUSTOMER_EDIT = "customer/{customerId}/edit"
    val destinations: List<String> = listOf(
        LOCK,
        HOME,
        CUSTOMERS,
        CUSTOMER_NEW,
        CUSTOMER_PROFILE,
        CUSTOMER_EDIT,
    )
    const val startDestination: String = LOCK
    const val removeLockFromBackStack: Boolean = true

    fun customerProfile(id: Long): String = "customer/$id"

    fun customerEdit(id: Long): String = "customer/$id/edit"
}
