package com.edwin.controltarjetas.ui

import com.edwin.controltarjetas.ui.auth.AuthFormState
import com.edwin.controltarjetas.ui.auth.AuthMode
import com.edwin.controltarjetas.ui.auth.AuthViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `register requires valid email, 8 char password and matching confirmation`() {
        val result = AuthViewModel.validate(
            AuthFormState(mode = AuthMode.REGISTER, email = "ana@", password = "corta", confirmPassword = "otra"),
        )
        assertEquals("Correo no válido", result.emailError)
        assertEquals("Mínimo 8 caracteres", result.passwordError)
        assertEquals("Las contraseñas no coinciden", result.confirmError)
    }

    @Test
    fun `login accepts any non empty password and trims the email`() {
        val result = AuthViewModel.validate(AuthFormState(email = " ana@correo.com ", password = "x"))
        assertNull(result.emailError)
        assertNull(result.passwordError)
        assertNull(result.confirmError)
    }
}
