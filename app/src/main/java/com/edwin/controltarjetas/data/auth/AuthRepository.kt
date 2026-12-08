package com.edwin.controltarjetas.data.auth

import com.edwin.controltarjetas.data.local.AppDatabase
import com.edwin.controltarjetas.data.remote.AuthResponse
import com.edwin.controltarjetas.data.remote.ControlGastosApi
import com.edwin.controltarjetas.data.remote.LoginRequest
import com.edwin.controltarjetas.data.remote.RegisterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class AuthRepository(
    private val api: ControlGastosApi,
    private val store: SessionStore,
    private val database: AppDatabase,
    private val onSignedIn: () -> Unit,
    private val onSignedOut: () -> Unit,
) {
    val session: StateFlow<Session?> = store.session

    val lastEmail: String? get() = store.lastEmail

    suspend fun login(email: String, password: String) =
        signIn(api.login(LoginRequest(email.trim().lowercase(), password)))

    suspend fun register(email: String, password: String) =
        signIn(api.register(RegisterRequest(email.trim().lowercase(), password)))

    suspend fun hasUnclaimedLocalData(): Boolean = withContext(Dispatchers.IO) {
        store.dataOwnerId == null &&
            (database.cardDao().countActive() + database.expenseDao().countActive() + database.incomeDao().countActive()) > 0
    }

    suspend fun logout() {
        onSignedOut()
        withContext(Dispatchers.IO) { database.clearAllTables() }
        store.clearAll()
    }

    fun onUnauthorized() = store.clearToken()

    private suspend fun signIn(response: AuthResponse) {
        val previousOwner = store.dataOwnerId
        if (previousOwner != null && previousOwner != response.user.id) {
            withContext(Dispatchers.IO) { database.clearAllTables() }
            store.lastSyncAt = null
        }
        store.save(
            Session(
                userId = response.user.id,
                email = response.user.email,
                token = response.token,
                expiresAt = response.expiresAt,
            ),
        )
        onSignedIn()
    }
}
