package com.edwin.controltarjetas.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val release: AppRelease) : UpdateState
    data class Downloading(val release: AppRelease, val progress: Float) : UpdateState
    data class ReadyToInstall(val release: AppRelease, val apk: File) : UpdateState
    data class Failed(val message: String) : UpdateState
}

class UpdateViewModel(private val updater: AppUpdater) : ViewModel() {

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    val currentVersion: String get() = updater.currentVersionName

    init {
        check(silent = true)
    }

    fun check(silent: Boolean = false) {
        if (_state.value is UpdateState.Checking || _state.value is UpdateState.Downloading) return
        viewModelScope.launch {
            if (!silent) _state.value = UpdateState.Checking
            _state.value = runCatching { updater.fetchLatest() }.fold(
                onSuccess = { release ->
                    when {
                        updater.isNewer(release) -> UpdateState.Available(release)
                        silent -> UpdateState.Idle
                        else -> UpdateState.UpToDate
                    }
                },
                onFailure = { error ->
                    if (silent) UpdateState.Idle else UpdateState.Failed(error.message ?: "No se pudo conectar")
                },
            )
        }
    }

    fun download(release: AppRelease) = viewModelScope.launch {
        _state.value = UpdateState.Downloading(release, 0f)
        _state.value = runCatching {
            updater.download(release) { progress -> _state.value = UpdateState.Downloading(release, progress) }
        }.fold(
            onSuccess = { apk -> UpdateState.ReadyToInstall(release, apk).also { install(it) } },
            onFailure = { UpdateState.Failed("La descarga falló. Revisa tu conexión.") },
        )
    }

    fun install(ready: UpdateState.ReadyToInstall) {
        if (updater.canInstall()) updater.install(ready.apk) else updater.openInstallPermissionSettings()
    }

    fun dismiss() {
        if (_state.value !is UpdateState.Downloading) _state.value = UpdateState.Idle
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { UpdateViewModel(AppUpdater(checkNotNull(this[APPLICATION_KEY]))) }
        }
    }
}
