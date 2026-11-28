package com.rdagent.assistant.domain.customer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomerQueryTest {
    private val active = customer(id = 12, name = "Meena", mobileNumber = "9811111111")
    private val inactive = customer(id = 15, name = "Arun", mobileNumber = "9822222222", active = false)

    @Test
    fun emptyQueryMatchesEveryCustomer() {
        assertTrue(CustomerQuery.matches(active, "  "))
        assertTrue(CustomerQuery.matches(inactive, ""))
    }

    @Test
    fun matchesNameMobileOrDisplayedId() {
        assertTrue(CustomerQuery.matches(active, "mee"))
        assertTrue(CustomerQuery.matches(active, "98111"))
        assertTrue(CustomerQuery.matches(active, "12"))
        assertFalse(CustomerQuery.matches(active, "nobody"))
    }

    @Test
    fun inactiveCustomerStillMatches() {
        val matches = listOf(active, inactive).filter { CustomerQuery.matches(it, "arun") }
        assertEquals(listOf(inactive.id), matches.map { it.id })
        assertFalse(matches.single().active)
    }
}
