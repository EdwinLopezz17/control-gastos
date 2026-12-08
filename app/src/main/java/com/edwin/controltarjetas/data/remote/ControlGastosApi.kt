package com.edwin.controltarjetas.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class ControlGastosApi(
    private val baseUrl: String,
    private val tokenProvider: () -> String?,
) {
    suspend fun register(body: RegisterRequest): AuthResponse =
        post("auth/register", body, RegisterRequest.serializer(), AuthResponse.serializer(), authenticated = false)

    suspend fun login(body: LoginRequest): AuthResponse =
        post("auth/login", body, LoginRequest.serializer(), AuthResponse.serializer(), authenticated = false)

    suspend fun sync(body: SyncRequest): SyncResponse =
        post("sync", body, SyncRequest.serializer(), SyncResponse.serializer(), authenticated = true)

    private suspend fun <B, R> post(
        path: String,
        body: B,
        bodySerializer: KSerializer<B>,
        responseSerializer: KSerializer<R>,
        authenticated: Boolean,
    ): R = withContext(Dispatchers.IO) {
        val connection = try {
            (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = SYNC_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                if (authenticated) tokenProvider()?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
        } catch (e: IOException) {
            throw ApiException.Network(e)
        }
        try {
            connection.outputStream.use { it.write(ApiJson.encodeToString(bodySerializer, body).toByteArray()) }
            val code = connection.responseCode
            if (code in 200..299) {
                val text = connection.inputStream.bufferedReader().use { it.readText() }
                ApiJson.decodeFromString(responseSerializer, text)
            } else {
                val text = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                val error = try {
                    ApiJson.decodeFromString(ApiErrorDto.serializer(), text)
                } catch (_: SerializationException) {
                    null
                } catch (_: IllegalArgumentException) {
                    null
                }
                throw ApiException.Http(code, error)
            }
        } catch (e: IOException) {
            throw ApiException.Network(e)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
        const val SYNC_TIMEOUT_MS = 60_000
    }
}
