package com.example.data.auth

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.model.AuthSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

private const val TAG = "EntraAuthManager"

/**
 * Microsoft Entra ID OAuth 2.0 Authorization Code + PKCE client
 * configured with Client ID 8326f723-eb8a-4288-b346-9614eb8608c3.
 */
class EntraAuthManager {

    companion object {
        const val CLIENT_ID = AuthSession.ENTRA_CLIENT_ID
        const val REDIRECT_URI = "unisync://auth/callback"
        private const val AUTH_ENDPOINT = "https://login.microsoftonline.com/common/oauth2/v2.0/authorize"
        private const val TOKEN_ENDPOINT = "https://login.microsoftonline.com/common/oauth2/v2.0/token"
        private const val GRAPH_ME_ENDPOINT = "https://graph.microsoft.com/v1.0/me"
        private const val SCOPES = "openid profile email User.Read"
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var pendingVerifier: String? = null

    fun launchEntraSignIn(context: Context): Result<Unit> {
        return try {
            val verifier = generateCodeVerifier()
            pendingVerifier = verifier
            val challenge = generateCodeChallenge(verifier)

            val authUri = Uri.parse(AUTH_ENDPOINT).buildUpon()
                .appendQueryParameter("client_id", CLIENT_ID)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("redirect_uri", REDIRECT_URI)
                .appendQueryParameter("response_mode", "query")
                .appendQueryParameter("scope", SCOPES)
                .appendQueryParameter("code_challenge", challenge)
                .appendQueryParameter("code_challenge_method", "S256")
                .appendQueryParameter("prompt", "select_account")
                .build()

            val intent = Intent(Intent.ACTION_VIEW, authUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "No external browser found to launch Microsoft Entra ID sign-in", e)
            Result.failure(IllegalStateException("No browser available on device; you can continue directly into Preview Workspace."))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initiate Microsoft Entra ID flow", e)
            Result.failure(e)
        }
    }

    suspend fun handleAuthRedirect(uri: Uri): Result<AuthSession> = withContext(Dispatchers.IO) {
        try {
            val error = uri.getQueryParameter("error")
            if (!error.isNullOrBlank()) {
                val desc = uri.getQueryParameter("error_description") ?: error
                return@withContext Result.failure(IllegalStateException(desc))
            }

            val code = uri.getQueryParameter("code")
                ?: return@withContext Result.failure(IllegalStateException("Authorization code missing in redirect."))

            val verifier = pendingVerifier
                ?: return@withContext Result.failure(IllegalStateException("PKCE session expired. Please retry sign-in."))

            val formBody = FormBody.Builder()
                .add("client_id", CLIENT_ID)
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("redirect_uri", REDIRECT_URI)
                .add("code_verifier", verifier)
                .add("scope", SCOPES)
                .build()

            val tokenReq = Request.Builder()
                .url(TOKEN_ENDPOINT)
                .post(formBody)
                .build()

            val tokenBody = httpClient.newCall(tokenReq).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Entra token exchange failed (${response.code}): $raw")
                }
                JSONObject(raw)
            }

            val accessToken = tokenBody.optString("access_token")
            if (accessToken.isBlank()) {
                throw IllegalStateException("Entra ID did not return an access_token.")
            }

            val profileReq = Request.Builder()
                .url(GRAPH_ME_ENDPOINT)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()

            val profileJson = httpClient.newCall(profileReq).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (response.isSuccessful && raw.isNotBlank()) JSONObject(raw) else JSONObject()
            }

            val displayName = profileJson.optString("displayName")
                .ifBlank { "Microsoft Entra User" }
            val email = profileJson.optString("mail")
                .ifBlank { profileJson.optString("userPrincipalName") }

            pendingVerifier = null
            Result.success(
                AuthSession(
                    isSignedIn = true,
                    displayName = displayName,
                    email = email,
                    isEntraConnected = true,
                    clientId = CLIENT_ID,
                    statusMessage = "Authenticated via Microsoft Entra ID"
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Microsoft Entra redirect handling failed", e)
            Result.failure(e)
        }
    }

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun generateCodeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }
}
