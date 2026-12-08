package com.edwin.controltarjetas.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.data.auth.AuthRepository
import com.edwin.controltarjetas.data.remote.ApiException
import com.edwin.controltarjetas.ui.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { LOGIN, REGISTER }

data class AuthFormState(
    val mode: AuthMode = AuthMode.LOGIN,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val generalError: String? = null,
    val isSubmitting: Boolean = false,
    val hasLocalData: Boolean = false,
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthFormState(email = authRepository.lastEmail.orEmpty()))
    val state: StateFlow<AuthFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val hasLocalData = authRepository.hasUnclaimedLocalData()
            _state.update {
                it.copy(hasLocalData = hasLocalData, mode = if (hasLocalData) AuthMode.REGISTER else it.mode)
            }
        }
    }

    fun setMode(mode: AuthMode) = _state.update {
        it.copy(mode = mode, emailError = null, passwordError = null, confirmError = null, generalError = null)
    }

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null, generalError = null) }

    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null, generalError = null) }

    fun onConfirmChange(value: String) = _state.update { it.copy(confirmPassword = value, confirmError = null) }

    fun submit() {
        val form = validate(_state.value)
        _state.value = form
        if (form.emailError != null || form.passwordError != null || form.confirmError != null || form.isSubmitting) return
        _state.update { it.copy(isSubmitting = true, generalError = null) }
        viewModelScope.launch {
            try {
                when (form.mode) {
                    AuthMode.LOGIN -> authRepository.login(form.email, form.password)
                    AuthMode.REGISTER -> authRepository.register(form.email, form.password)
                }
                _state.value = AuthFormState(email = form.email.trim())
            } catch (e: ApiException.Http) {
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        emailError = e.fieldError("email"),
                        passwordError = e.fieldError("password"),
                        generalError = if (e.fieldError("email") == null && e.fieldError("password") == null) e.message else null,
                    )
                }
            } catch (_: ApiException.Network) {
                _state.update {
                    it.copy(isSubmitting = false, generalError = "Sin conexión. Revisa tu internet e inténtalo otra vez.")
                }
            }
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        const val MIN_PASSWORD = 8
        const val MAX_PASSWORD = 72

        fun validate(form: AuthFormState): AuthFormState {
            val email = form.email.trim()
            return form.copy(
                emailError = when {
                    email.isEmpty() -> "Escribe tu correo"
                    email.length > 255 || !EMAIL_REGEX.matches(email) -> "Correo no válido"
                    else -> null
                },
                passwordError = when {
                    form.password.isEmpty() -> "Escribe tu contraseña"
                    form.mode == AuthMode.REGISTER && form.password.length < MIN_PASSWORD -> "Mínimo $MIN_PASSWORD caracteres"
                    form.password.length > MAX_PASSWORD -> "Máximo $MAX_PASSWORD caracteres"
                    else -> null
                },
                confirmError = if (form.mode == AuthMode.REGISTER && form.confirmPassword != form.password) {
                    "Las contraseñas no coinciden"
                } else {
                    null
                },
            )
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AuthViewModel(appContainer().authRepository) }
        }
    }
}
