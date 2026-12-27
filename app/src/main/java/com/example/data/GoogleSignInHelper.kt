package com.example.data

import android.content.Context
import java.net.URLEncoder
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

sealed class GoogleAuthOutcome {
    data class Success(val firebaseIdToken: String, val displayName: String) : GoogleAuthOutcome()
    data object Cancelled : GoogleAuthOutcome()
    data class Error(val message: String) : GoogleAuthOutcome()
}

/**
 * Native Android Google Sign-In via Credential Manager targeting the existing
 * YouLearn web OAuth client ID so accounts match the web platform 1:1.
 */
object GoogleSignInHelper {

    suspend fun signIn(activityContext: Context): GoogleAuthOutcome {
        return try {
            val credentialManager = CredentialManager.create(activityContext)
            val googleOption = GetSignInWithGoogleOption.Builder(YouLearnApiConfig.WEB_OAUTH_CLIENT_ID)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val googleIdToken = googleCred.idToken
                when (val exchanged = YouLearnApiClient.exchangeGoogleIdTokenForFirebase(googleIdToken)) {
                    is ApiResult.Success -> {
                        val (firebaseToken, fbName) = exchanged.data
                        GoogleAuthOutcome.Success(
                            firebaseIdToken = firebaseToken,
                            displayName = googleCred.displayName?.takeIf { it.isNotBlank() } ?: fbName
                        )
                    }
                    is ApiResult.Error -> GoogleAuthOutcome.Error(exchanged.message)
                    is ApiResult.Unauthorized -> GoogleAuthOutcome.Error(exchanged.message)
                }
            } else {
                GoogleAuthOutcome.Error("نوع بيانات الدخول غير مدعوم.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleAuthOutcome.Cancelled
        } catch (e: GetCredentialException) {
            val msg = e.message.orEmpty()
            if ("DEVELOPER_ERROR" in msg || "10" in msg || "configuration" in msg.lowercase()) {
                GoogleAuthOutcome.Error(
                    "تسجيل الدخول بـ Google يحتاج إضافة بصمة SHA-1 للتطبيق في إعدادات Firebase أولاً."
                )
            } else {
                GoogleAuthOutcome.Error("تعذر إكمال تسجيل الدخول بـ Google: ${e.message ?: "حاول مرة أخرى"}")
            }
        } catch (e: Exception) {
            GoogleAuthOutcome.Error("تعذر فتح نافذة تسجيل الدخول بـ Google.")
        }
    }

    fun encodeQuery(value: String): String =
        URLEncoder.encode(value.trim(), "UTF-8")
}
