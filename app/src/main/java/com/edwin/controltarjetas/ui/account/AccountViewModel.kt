package com.edwin.controltarjetas.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.data.auth.AuthRepository
import com.edwin.controltarjetas.data.remote.ApiException
import com.edwin.controltarjetas.data.sync.SyncRepository
import com.edwin.controltarjetas.data.sync.SyncStatus
import com.edwin.controltarjetas.ui.common.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountUiState(
    val email: String = "",
    val pendingChanges: Int = 0,
    val sync: SyncStatus = SyncStatus(),
)

class AccountViewModel(
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
) : ViewModel() {

    val state: StateFlow<AccountUiState> = combine(
        authRepository.session,
        syncRepository.pendingCount,
        syncRepository.status,
    ) { session, pending, sync ->
        AccountUiState(email = session?.email.orEmpty(), pendingChanges = pending, sync = sync)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())

    fun syncNow() = viewModelScope.launch {
        try {
            syncRepository.sync()
        } catch (e: ApiException) {
            if (e is ApiException.Http && e.isUnauthorized) authRepository.onUnauthorized()
        }
    }

    fun logout() = viewModelScope.launch { authRepository.logout() }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                AccountViewModel(container.authRepository, container.syncRepository)
            }
        }
    }
}
