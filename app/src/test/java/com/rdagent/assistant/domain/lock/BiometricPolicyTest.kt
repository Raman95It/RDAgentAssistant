package com.rdagent.assistant.domain.lock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BiometricPolicyTest {
    @Test
    fun promptIsOfferedOnlyWhenBiometricsCanAuthenticate() {
        assertTrue(shouldOfferBiometric(BiometricAvailability.Available))
        assertFalse(shouldOfferBiometric(BiometricAvailability.Missing))
        assertFalse(shouldOfferBiometric(BiometricAvailability.NotEnrolled))
        assertFalse(shouldOfferBiometric(BiometricAvailability.Cancelled))
    }

    @Test
    fun pinEntryStaysAvailableForEveryBiometricOutcome() {
        BiometricAvailability.entries.forEach { availability ->
            assertTrue(pinEntryRemainsAvailable(availability))
        }
    }
}
