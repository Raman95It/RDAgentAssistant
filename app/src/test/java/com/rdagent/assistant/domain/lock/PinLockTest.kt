package com.rdagent.assistant.domain.lock

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    @Test
    fun storedValueIsNotThePinAndMatchesOnlyThatPin() {
        val hasher = PinHasher()
        val stored = hasher.protect("1234")

        assertNotEquals("1234", stored.encoded())
        assertFalse(stored.salt == "1234")
        assertFalse(stored.hash == "1234")
        assertTrue(hasher.matches("1234", stored))
        assertFalse(hasher.matches("9999", stored))
    }
}

class PinRulesTest {
    @Test
    fun acceptsOnlyFourDigits() {
        assertFalse(PinRules.isFourDigit("123"))
        assertFalse(PinRules.isFourDigit("12345"))
        assertFalse(PinRules.isFourDigit("12a4"))
        assertTrue(PinRules.isFourDigit("1234"))
    }
}

class PinUseCaseTest {
    @Test
    fun createUnlocksOnlyAValidPin() = runBlocking {
        val repository = FakePinRepository()
        val createPin = CreatePinUseCase(repository)

        assertEquals(PinOutcome.InvalidFormat, createPin("12"))
        assertEquals(PinOutcome.Unlocked, createPin("1234"))
        assertTrue(repository.saved == "1234")
    }

    @Test
    fun checkStaysLockedForTheWrongPin() = runBlocking {
        val repository = FakePinRepository(existing = "1234")
        val checkPin = CheckPinUseCase(repository)

        assertEquals(PinOutcome.Wrong, checkPin("9999"))
        assertEquals(PinOutcome.Unlocked, checkPin("1234"))
    }

    @Test
    fun biometricUnlockIsRecordedThroughTheRepository() = runBlocking {
        val repository = FakePinRepository(existing = "1234")
        val record = RecordBiometricUnlockUseCase(repository)

        assertEquals(PinOutcome.Unlocked, record())
        assertTrue(repository.biometricRecorded)
    }
}

private class FakePinRepository(
    existing: String? = null,
) : PinRepository {
    var saved: String? = existing
    var biometricRecorded: Boolean = false

    override suspend fun hasPin(): Boolean = saved != null

    override suspend fun save(pin: String) {
        saved = pin
    }

    override suspend fun matches(pin: String): Boolean = pin == saved

    override suspend fun recordBiometricUnlock(): Boolean {
        biometricRecorded = true
        return true
    }
}
