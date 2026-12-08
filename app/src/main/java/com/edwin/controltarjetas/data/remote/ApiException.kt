package com.edwin.controltarjetas.data.remote

sealed class ApiException(message: String) : Exception(message) {
    class Http(val code: Int, val error: ApiErrorDto?) :
        ApiException(error?.error ?: "Error del servidor ($code)") {
        val isUnauthorized: Boolean get() = code == 401
        val isServerError: Boolean get() = code >= 500
        fun fieldError(path: String): String? = error?.details?.firstOrNull { it.path == path }?.message
    }

    class Network(cause: Throwable) : ApiException("Sin conexión con el servidor") {
        init {
            initCause(cause)
        }
    }
}
