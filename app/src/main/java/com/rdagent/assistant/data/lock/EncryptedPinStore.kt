package com.rdagent.assistant.data.lock

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.rdagent.assistant.domain.lock.PinHasher
import com.rdagent.assistant.domain.lock.PinRepository
import com.rdagent.assistant.domain.lock.StoredPin
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptedPinStore @Inject constructor(
    @ApplicationContext context: Context,
    private val hasher: PinHasher,
) : PinRepository {
    private val preferences: SharedPreferences = createPreferences(context)

    override suspend fun hasPin(): Boolean {
        return preferences.contains(KEY_SALT) && preferences.contains(KEY_HASH)
    }

    override suspend fun save(pin: String) {
        val stored = hasher.protect(pin)
        preferences.edit()
            .putString(KEY_SALT, stored.salt)
            .putString(KEY_HASH, stored.hash)
            .apply()
    }

    override suspend fun matches(pin: String): Boolean {
        val salt = preferences.getString(KEY_SALT, null) ?: return false
        val hash = preferences.getString(KEY_HASH, null) ?: return false
        return hasher.matches(pin, StoredPin(salt, hash))
    }

    override suspend fun recordBiometricUnlock(): Boolean = true

    private companion object {
        const val FILE_NAME = "pin_store"
        const val KEY_SALT = "pin_salt"
        const val KEY_HASH = "pin_hash"

        fun createPreferences(context: Context): SharedPreferences {
            val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
            return EncryptedSharedPreferences.create(
                FILE_NAME,
                masterKeyAlias,
                context,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }
    }
}
