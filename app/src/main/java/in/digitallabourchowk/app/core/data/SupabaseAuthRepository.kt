package `in`.digitallabourchowk.app.core.data

import `in`.digitallabourchowk.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Supabase phone OTP transport.
 *
 * The publishable key is intended for untrusted clients; authorization is enforced by
 * Supabase Auth and Postgres RLS. Never add a service_role/secret key to this app.
 * Phone SMS delivery remains disabled until an SMS provider is configured in Supabase Auth.
 */
class SupabaseAuthRepository(
    private val http: OkHttpClient = defaultClient
) {
    suspend fun sendPhoneOtp(indianPhone: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val phone = normalizeIndianPhone(indianPhone)
            post("/auth/v1/otp", JSONObject().put("phone", phone))
            Unit
        }
    }

    suspend fun verifyPhoneOtp(indianPhone: String, sixDigitCode: String): Result<AuthSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(sixDigitCode.matches(Regex("\\d{6}"))) { "OTP must contain 6 digits." }
                val phone = normalizeIndianPhone(indianPhone)
                val response = post(
                    "/auth/v1/verify",
                    JSONObject()
                        .put("type", "sms")
                        .put("phone", phone)
                        .put("token", sixDigitCode)
                )
                AuthSession(
                    accessToken = response.getString("access_token"),
                    refreshToken = response.getString("refresh_token"),
                    userId = response.getJSONObject("user").getString("id"),
                    phone = phone
                )
            }
        }

    suspend fun refreshSession(refreshToken: String): Result<AuthSession> = withContext(Dispatchers.IO) {
        runCatching {
            val response = post(
                "/auth/v1/token?grant_type=refresh_token",
                JSONObject().put("refresh_token", refreshToken)
            )
            AuthSession(
                accessToken = response.getString("access_token"),
                refreshToken = response.getString("refresh_token"),
                userId = response.getJSONObject("user").getString("id"),
                phone = response.getJSONObject("user").optString("phone")
            )
        }
    }

    private fun normalizeIndianPhone(raw: String): String {
        val digits = raw.filter(Char::isDigit)
        val normalized = when {
            digits.length == 10 -> "+91$digits"
            digits.length == 12 && digits.startsWith("91") -> "+$digits"
            raw.trim().startsWith("+") && digits.length in 11..15 -> "+$digits"
            else -> throw IllegalArgumentException("Enter a valid mobile number with country code.")
        }
        require(normalized.length in 12..16) { "Invalid phone number." }
        return normalized
    }

    private fun post(path: String, payload: JSONObject): JSONObject {
        val body = payload.toString().toRequestBody(JSON)
        val request = Request.Builder()
            .url(BuildConfig.SUPABASE_URL.trimEnd('/') + path)
            .header("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            .header("Content-Type", "application/json")
            .post(body)
            .build()
        http.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = runCatching { JSONObject(text).optString("msg").ifBlank { JSONObject(text).optString("message") } }
                    .getOrNull().orEmpty()
                throw IOException(message.ifBlank { "Supabase request failed (HTTP ${response.code})." })
            }
            return JSONObject(text)
        }
    }

    companion object {
        private val JSON = "application/json; charset=utf-8".toMediaType()
        private val defaultClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(25, TimeUnit.SECONDS)
            .build()
    }
}

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val phone: String
)
