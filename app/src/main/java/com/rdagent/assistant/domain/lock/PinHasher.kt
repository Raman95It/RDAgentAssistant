package com.rdagent.assistant.domain.lock

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class StoredPin(
    val salt: String,
    val hash: String,
) {
    fun encoded(): String = "$salt:$hash"
}

class PinHasher(
    private val random: SecureRandom = SecureRandom(),
) {
    fun protect(pin: String): StoredPin {
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)
        return StoredPin(
            salt = Base64.getEncoder().encodeToString(salt),
            hash = hash(pin, salt),
        )
    }

    fun matches(pin: String, stored: StoredPin): Boolean {
        val salt = Base64.getDecoder().decode(stored.salt)
        return hash(pin, salt) == stored.hash
    }

    private fun hash(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
        val encoded = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        return Base64.getEncoder().encodeToString(encoded)
    }

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val ITERATIONS = 120_000
        const val KEY_BITS = 256
        const val SALT_BYTES = 16
    }
}
