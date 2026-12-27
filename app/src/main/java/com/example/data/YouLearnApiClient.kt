package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Unauthorized(val message: String = "يرجى تسجيل الدخول للمتابعة") : ApiResult<Nothing>()
    data class Error(val message: String, val code: Int = -1) : ApiResult<Nothing>()
}

object YouLearnApiConfig {
    const val BASE_URL = "https://you-learn.ai.studio"
    const val WEB_OAUTH_CLIENT_ID = "108836543966-0k18153sn7js2kc9c7vlqv6pv42simlu.apps.googleusercontent.com"
    const val FIREBASE_AUTH_API_KEY = "AIzaSyBsupOFoPlOWoaW789G4Wp10Gm-MthbHJU"
}

/**
 * Lightweight HTTP client talking directly to the live production YouLearn Express server.
 * Zero extra dependencies; runs strictly on Dispatchers.IO with safe timeouts.
 */
object YouLearnApiClient {
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 22_000

    fun resolveMediaUrl(raw: String?): String {
        val clean = raw?.trim().orEmpty()
        if (clean.isEmpty()) return ""
        return when {
            clean.startsWith("http://") || clean.startsWith("https://") -> clean
            clean.startsWith("/") -> YouLearnApiConfig.BASE_URL + clean
            else -> clean
        }
    }

    suspend fun get(path: String, token: String? = null): ApiResult<String> =
        request(method = "GET", path = path, body = null, token = token)

    suspend fun post(path: String, body: JSONObject? = null, token: String? = null): ApiResult<String> =
        request(method = "POST", path = path, body = body, token = token)

    suspend fun patch(path: String, body: JSONObject? = null, token: String? = null): ApiResult<String> =
        request(method = "PATCH", path = path, body = body, token = token)

    suspend fun delete(path: String, token: String? = null): ApiResult<String> =
        request(method = "DELETE", path = path, body = null, token = token)

    private suspend fun request(
        method: String,
        path: String,
        body: JSONObject?,
        token: String?
    ): ApiResult<String> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val fullUrl = if (path.startsWith("http")) path else YouLearnApiConfig.BASE_URL + path
            conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "YouLearnAndroid/1.0")
                if (!token.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $token")
                }
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    outputStream.use { os ->
                        os.write(body.toString().toByteArray(Charsets.UTF_8))
                    }
                }
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader -> reader.readText() }
            }.orEmpty()

            when {
                code in 200..299 -> ApiResult.Success(text)
                code == 401 -> ApiResult.Unauthorized(parseErrorMessage(text, "انتهت الجلسة، يرجى تسجيل الدخول."))
                else -> ApiResult.Error(parseErrorMessage(text, "تعذر الاتصال بالخادم ($code)"), code)
            }
        } catch (e: Exception) {
            ApiResult.Error("لا يوجد اتصال بالإنترنت حالياً", -1)
        } finally {
            conn?.disconnect()
        }
    }

    /**
     * Exchanges a native Android Google ID Token with the web app's existing Firebase Auth project
     * so POST /api/auth/sync receives a genuine Firebase ID Token for the exact same user account.
     * No separate Firebase database is created or accessed.
     */
    suspend fun exchangeGoogleIdTokenForFirebase(
        googleIdToken: String
    ): ApiResult<Pair<String, String>> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=${YouLearnApiConfig.FIREBASE_AUTH_API_KEY}"
            val payload = JSONObject().apply {
                put("postBody", "id_token=$googleIdToken&providerId=google.com")
                put("requestUri", YouLearnApiConfig.BASE_URL)
                put("returnIdpCredential", true)
                put("returnSecureToken", true)
            }
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                outputStream.use { os -> os.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() }
            }.orEmpty()
            if (code in 200..299) {
                val obj = JSONObject(text)
                val firebaseToken = obj.optString("idToken")
                val displayName = obj.optString("displayName")
                if (firebaseToken.isNotBlank()) {
                    ApiResult.Success(firebaseToken to displayName)
                } else {
                    ApiResult.Error("لم يتم استلام رمز الجلسة من Google.")
                }
            } else {
                ApiResult.Error(parseErrorMessage(text, "تعذر توثيق حساب Google ($code)"), code)
            }
        } catch (e: Exception) {
            ApiResult.Error("تعذر الاتصال بخدمة التحقق من Google.")
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseErrorMessage(raw: String, fallback: String): String {
        return runCatching {
            val obj = JSONObject(raw)
            obj.optString("error").takeIf { it.isNotBlank() }
                ?: obj.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: obj.optString("message").takeIf { it.isNotBlank() }
                ?: fallback
        }.getOrDefault(fallback)
    }
}
