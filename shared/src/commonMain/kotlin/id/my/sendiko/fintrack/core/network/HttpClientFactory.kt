package id.my.sendiko.fintrack.core.network

import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json

object HttpClientFactory {

    const val API_ORIGIN = "https://fintrack.sendiko.dev"
    const val BASE_URL = "$API_ORIGIN/api/"

    fun resolveProfilePhotoUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else if (trimmed.startsWith("/")) {
            "$API_ORIGIN$trimmed"
        } else {
            "$API_ORIGIN/$trimmed"
        }
    }

    fun create(
        engine: HttpClientEngine,
        preferences: PreferenceRepository
    ): HttpClient {
        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(
                    json = Json {
                        ignoreUnknownKeys = true
                    }
                )
            }
            install(HttpTimeout) {
                socketTimeoutMillis = 20_000L
                requestTimeoutMillis = 20_000L
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        println(message)
                    }
                }
                level = LogLevel.ALL
            }
            install(Auth) {
                bearer {
                    loadTokens {
                        val token = preferences.getToken().firstOrNull()
                        if (!token.isNullOrBlank()) BearerTokens(token, "") else null
                    }
                    sendWithoutRequest { true }
                }
            }
            defaultRequest {
                contentType(ContentType.Application.Json)
                url(BASE_URL)
            }
            HttpResponseValidator {
                validateResponse { response ->
                    if (response.status.value == 401) {
                        preferences.setToken("")
                        preferences.setUserId("")
                        preferences.setUsername("")
                        preferences.setProfilePhotoUrl(null)
                        preferences.setOnboardingPending(false)
                    }
                }
            }
        }
    }

}