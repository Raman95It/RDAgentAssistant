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
        assertTrue(AppNav.removeLockFromBackStack)
        assertFalse(
            AppNav.destinations.any {
                it.contains("account") || it.contains("collection") || it.contains("financial")
            },
        )
    }
}
