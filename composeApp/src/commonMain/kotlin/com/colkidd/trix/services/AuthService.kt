// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix.services

import com.colkidd.trix.Config
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause)

object AuthService {

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private const val minUsernameLength = 3
    private const val minPasswordLength = 6

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val isConfigured: Boolean =
        Config.SUPABASE_URL.startsWith("https://") &&
            !Config.SUPABASE_URL.contains("MY_") &&
            Config.SUPABASE_ANON_KEY.isNotBlank() &&
            !Config.SUPABASE_ANON_KEY.contains("MY_")

    private val client: SupabaseClient? = if (isConfigured) {
        createSupabaseClient(Config.SUPABASE_URL, Config.SUPABASE_ANON_KEY) {
            install(Auth)
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    } else {
        null
    }

    private val _session = MutableStateFlow(client?.auth?.currentSessionOrNull())
    val sessionFlow: StateFlow<UserSession?> = _session.asStateFlow()

    init {
        val supabase = client
        if (supabase != null) {
            scope.launch {
                supabase.auth.sessionStatus.collect { status ->
                    _session.value = (status as? SessionStatus.Authenticated)?.session
                }
            }
        }
    }

    fun usernameError(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> "Введите ник"
            trimmed.length < minUsernameLength -> "Ник должен быть не короче $minUsernameLength символов"
            else -> null
        }
    }

    fun emailError(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> "Введите email"
            !emailRegex.matches(trimmed) -> "Некорректный email"
            else -> null
        }
    }

    fun passwordError(value: String): String? {
        return when {
            value.isEmpty() -> "Введите пароль"
            value.length < minPasswordLength -> "Пароль должен быть не короче $minPasswordLength символов"
            else -> null
        }
    }

    suspend fun signIn(email: String, password: String) {
        validateEmail(email)
        validatePassword(password)
        val supabase = requireClient()
        try {
            supabase.auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
        } catch (t: Throwable) {
            if (t is AuthException) throw t
            throw AuthException(mapError(t), t)
        }
    }

    suspend fun signUp(username: String, email: String, password: String): Boolean {
        validateUsername(username)
        validateEmail(email)
        validatePassword(password)
        val supabase = requireClient()
        try {
            supabase.auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            val session = supabase.auth.currentSessionOrNull() ?: return false
            val userId = session.user?.id
                ?: throw AuthException("Не удалось получить данные пользователя")
            try {
                supabase.postgrest["profiles"].update({
                    set("username", username.trim())
                }) {
                    filter { eq("id", userId) }
                }
                supabase.auth.updateUser {
                    data = buildJsonObject { put("username", username.trim()) }
                }
            } catch (t: Throwable) {
                if (isUsernameTaken(t)) {
                    runCatching { supabase.auth.signOut() }
                    throw AuthException("Ник занят", t)
                }
                throw t
            }
            return true
        } catch (t: Throwable) {
            if (t is AuthException) throw t
            throw AuthException(mapError(t), t)
        }
    }

    suspend fun signOut() {
        val supabase = client ?: return
        try {
            supabase.auth.signOut()
        } catch (t: Throwable) {
            runCatching { supabase.auth.clearSession() }
            if (t is AuthException) throw t
            throw AuthException(mapError(t), t)
        }
    }

    private fun validateUsername(value: String) {
        usernameError(value)?.let { throw AuthException(it) }
    }

    private fun validateEmail(value: String) {
        emailError(value)?.let { throw AuthException(it) }
    }

    private fun validatePassword(value: String) {
        passwordError(value)?.let { throw AuthException(it) }
    }

    private fun requireClient(): SupabaseClient {
        return client ?: throw AuthException(
            "Supabase не настроен. Укажите URL и anon-ключ в Config.kt",
        )
    }

    private fun isUsernameTaken(t: Throwable): Boolean {
        val text = errorText(t)
        return "profiles_username_key" in text ||
            ("username" in text && ("duplicate" in text || "unique" in text || "already" in text))
    }

    private fun mapError(t: Throwable): String {
        if (t is AuthException) return t.message ?: "Неизвестная ошибка"
        if (t is HttpRequestException || t is HttpRequestTimeoutException) {
            return "Нет интернета. Проверьте подключение и попробуйте снова"
        }
        val text = errorText(t)
        return when {
            "unresolvedaddress" in text ||
                "unknownhost" in text ||
                "connectexception" in text ||
                "sockettimeout" in text ||
                "httprequestexception" in text ||
                "httprequesttimeoutexception" in text ||
                "timeout" in text ||
                "failed to connect" in text ||
                "unable to resolve host" in text ||
                "connection refused" in text ||
                "connection reset" in text ||
                "network" in text -> "Нет интернета. Проверьте подключение и попробуйте снова"

            "invalid login credentials" in text ||
                "invalid_credentials" in text -> "Неверный пароль"

            "user not found" in text ||
                "user_not_found" in text -> "Пользователь не найден"

            "profiles_username_key" in text ||
                ("username" in text && ("duplicate" in text || "unique" in text || "already" in text)) -> "Ник занят"

            "invalid email" in text ||
                "email address" in text ||
                "email_address_invalid" in text ||
                "validation_failed" in text -> "Некорректный email"

            "user already registered" in text ||
                "already registered" in text -> "Пользователь с таким email уже зарегистрирован"

            "weak password" in text ||
                "password should be at least" in text -> "Слишком слабый пароль"

            else -> "Не удалось выполнить запрос. Попробуйте ещё раз"
        }
    }

    private fun errorText(t: Throwable): String {
        val builder = StringBuilder()
        var current: Throwable? = t
        var depth = 0
        while (current != null && depth < 6) {
            builder.append(current::class.simpleName.orEmpty())
            builder.append(' ')
            builder.append(current.message.orEmpty())
            builder.append(' ')
            current = current.cause
            depth++
        }
        return builder.toString().lowercase()
    }
}
