package com.rdagent.assistant.domain.lock

interface PinRepository {
    suspend fun hasPin(): Boolean

    suspend fun save(pin: String)

    suspend fun matches(pin: String): Boolean

    suspend fun recordBiometricUnlock(): Boolean
}
