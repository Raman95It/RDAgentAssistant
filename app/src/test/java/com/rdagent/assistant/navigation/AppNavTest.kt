package com.rdagent.assistant.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavTest {
    @Test
    fun graphStartsAtLockAndRemovesItAfterUnlock() {
        assertEquals("lock", AppNav.startDestination)
        assertTrue(AppNav.destinations.contains("home"))
        assertTrue(AppNav.destinations.contains("customers"))
        assertTrue(AppNav.destinations.contains(AppNav.RD_ACCOUNTS))
        assertTrue(AppNav.destinations.contains(AppNav.INSTALLMENTS))
        assertTrue(AppNav.destinations.contains(AppNav.INSTALLMENTS_BULK))
        assertTrue(AppNav.destinations.contains(AppNav.COLLECTIONS))
        assertTrue(AppNav.removeLockFromBackStack)
        val createAt = AppNav.destinations.indexOf(AppNav.RD_ACCOUNT_NEW)
        val createForCustomerAt = AppNav.destinations.indexOf(AppNav.RD_ACCOUNT_NEW_FOR_CUSTOMER)
        val detailAt = AppNav.destinations.indexOf(AppNav.RD_ACCOUNT_DETAIL)
        assertTrue(createAt < detailAt)
        assertTrue(createForCustomerAt < detailAt)
        val generateAt = AppNav.destinations.indexOf(AppNav.INSTALLMENT_GENERATE)
        val installmentDetailAt = AppNav.destinations.indexOf(AppNav.INSTALLMENT_DETAIL)
        val correctAt = AppNav.destinations.indexOf(AppNav.INSTALLMENT_CORRECT)
        assertTrue(generateAt < installmentDetailAt)
        assertTrue(generateAt < correctAt)
        val collectionNewAt = AppNav.destinations.indexOf(AppNav.COLLECTIONS_NEW)
        val collectionModeAt = AppNav.destinations.indexOf(AppNav.COLLECTIONS_MODE_NEW)
        val collectionDetailAt = AppNav.destinations.indexOf(AppNav.COLLECTIONS_DETAIL)
        val collectionCorrectAt = AppNav.destinations.indexOf(AppNav.COLLECTIONS_CORRECT)
        assertTrue(collectionNewAt < collectionDetailAt)
        assertTrue(collectionModeAt < collectionDetailAt)
        assertTrue(collectionCorrectAt < collectionDetailAt)
        assertTrue(AppNav.destinations.contains(AppNav.AGENT_FUNDS))
        val fundNewAt = AppNav.destinations.indexOf(AppNav.AGENT_FUNDS_NEW)
        val fundRecoverAt = AppNav.destinations.indexOf(AppNav.AGENT_FUNDS_RECOVER)
        val fundSummaryAt = AppNav.destinations.indexOf(AppNav.AGENT_FUNDS_SUMMARY)
        val fundCustomersAt = AppNav.destinations.indexOf(AppNav.AGENT_FUNDS_CUSTOMERS)
        val fundDetailAt = AppNav.destinations.indexOf(AppNav.AGENT_FUNDS_DETAIL)
        assertTrue(fundNewAt < fundDetailAt)
        assertTrue(fundRecoverAt < fundDetailAt)
        assertTrue(fundSummaryAt < fundDetailAt)
        assertTrue(fundCustomersAt < fundDetailAt)
        assertFalse(AppNav.destinations.any { it.contains("remittance") })
    }
}
