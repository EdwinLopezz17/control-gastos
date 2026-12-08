package com.edwin.controltarjetas.data.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Session(val userId: String, val email: String, val token: String, val expiresAt: Long) {
    fun isExpired(now: Long = System.currentTimeMillis()) = now >= expiresAt
}

class SessionStore(context: Context) {
    private val prefs: SharedPreferences = openEncryptedPrefs(context)

    private val _session = MutableStateFlow(readSession()?.takeUnless { it.isExpired() })
    val session: StateFlow<Session?> = _session.asStateFlow()

    val token: String? get() = _session.value?.token

    val dataOwnerId: String? get() = prefs.getString(KEY_DATA_OWNER, null)

    val lastEmail: String? get() = prefs.getString(KEY_EMAIL, null)

    var lastSyncAt: Long?
        get() = prefs.getLong(KEY_LAST_SYNC, NO_SYNC).takeIf { it != NO_SYNC }
        set(value) = prefs.edit { if (value == null) remove(KEY_LAST_SYNC) else putLong(KEY_LAST_SYNC, value) }

    fun save(session: Session) {
        prefs.edit {
            putString(KEY_USER_ID, session.userId)
            putString(KEY_EMAIL, session.email)
            putString(KEY_TOKEN, session.token)
            putLong(KEY_EXPIRES_AT, session.expiresAt)
            putString(KEY_DATA_OWNER, session.userId)
        }
        _session.value = session
    }

    fun clearToken() {
        prefs.edit { remove(KEY_TOKEN); remove(KEY_EXPIRES_AT) }
        _session.value = null
    }

    fun clearAll() {
        prefs.edit { clear() }
        _session.value = null
    }

    private fun readSession(): Session? {
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        return Session(
            userId = prefs.getString(KEY_USER_ID, null) ?: return null,
            email = prefs.getString(KEY_EMAIL, null).orEmpty(),
            token = token,
            expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0),
        )
    }

    private companion object {
        const val FILE_NAME = "session_secure"
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_TOKEN = "token"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_DATA_OWNER = "data_owner"
        const val KEY_LAST_SYNC = "last_sync_at"
        const val NO_SYNC = -1L

        fun openEncryptedPrefs(context: Context): SharedPreferences {
            fun open() = EncryptedSharedPreferences.create(
                context,
                FILE_NAME,
                MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
            return try {
                open()
            } catch (e: Exception) {
                // The Keystore key can be lost (e.g. restored backup on a new device); start a clean session file.
                context.deleteSharedPreferences(FILE_NAME)
                open()
            }
        }
    }
}
