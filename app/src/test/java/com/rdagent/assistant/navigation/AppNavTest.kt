package com.rdagent.assistant.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavTest {
    @Test
    fun graphStartsAtLockAndRemovesItAfterUnlock() {
        assertEquals("lock", AppNav.startDestination)
        assertEquals(listOf("lock", "home"), AppNav.destinations)
        assertTrue(AppNav.removeLockFromBackStack)
        assertFalse(AppNav.destinations.any { it.contains("customer") || it.contains("account") })
    }
}
