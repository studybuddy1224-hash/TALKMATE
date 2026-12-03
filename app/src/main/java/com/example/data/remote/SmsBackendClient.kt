package com.example.data.remote

import com.example.data.model.SmsDeliveryStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SmsDispatchResult(
    val status: SmsDeliveryStatus,
    val providerResponse: String,
    val providerMessageId: String = "",
    val isRateLimited: Boolean = false
)

data class PhoneVerificationResult(
    val verified: Boolean,
    val message: String
)

class SmsBackendClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun sendSmsNotification(
        backendUrl: String,
        firebaseIdToken: String?,
        contactName: String,
        countryCode: String,
        phoneNumber: String,
        message: String,
        isEmergency: Boolean,
        childName: String,
        locationSummary: String?,
        symbolId: String? = null,
        symbolLabel: String? = null
    ): SmsDispatchResult = withContext(ioDispatcher) {
        val cleanUrl = backendUrl.trim()
        if (cleanUrl.isEmpty()) {
            return@withContext SmsDispatchResult(
                status = SmsDeliveryStatus.FAILED,
                providerResponse = "SMS gateway not configured. Set HTTPS backend URL in Parent Mode."
            )
        }
        if (!ElevenLabsClient.isValidEndpointUrl(cleanUrl)) {
            return@withContext SmsDispatchResult(
                status = SmsDeliveryStatus.FAILED,
                providerResponse = "SMS backend URL must use https:// for credential safety."
            )
        }

        val fullE164 = formatE164(countryCode, phoneNumber)
        if (!isValidPhoneFormat(countryCode, phoneNumber)) {
            return@withContext SmsDispatchResult(
                status = SmsDeliveryStatus.FAILED,
                providerResponse = "Invalid phone number format: $fullE164"
            )
        }

        val cleanMessage = message.trim()
        if (cleanMessage.isEmpty()) {
            return@withContext SmsDispatchResult(
                status = SmsDeliveryStatus.FAILED,
                providerResponse = "Message content cannot be empty."
            )
        }

        try {
            val payload = JSONObject().apply {
                put("to", fullE164)
                put("countryCode", countryCode.trim())
                put("phoneNumber", phoneNumber.filter { it.isDigit() })
                put("contactName", contactName)
                put("message", cleanMessage)
                put("isEmergency", isEmergency)
                put("childName", childName)
                if (!symbolId.isNullOrBlank()) {
                    put("symbolId", symbolId)
                }
                if (!symbolLabel.isNullOrBlank()) {
                    put("symbolLabel", symbolLabel)
                }
                if (!locationSummary.isNullOrBlank()) {
                    put("location", locationSummary)
                }
            }

            val reqBuilder = Request.Builder()
                .url(cleanUrl)
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))

            if (!firebaseIdToken.isNullOrBlank()) {
                reqBuilder.addHeader("Authorization", "Bearer $firebaseIdToken")
            }

            client.newCall(reqBuilder.build()).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (response.code == 429) {
                    return@withContext SmsDispatchResult(
                        status = SmsDeliveryStatus.FAILED,
                        providerResponse = "Rate limited by SMS gateway (HTTP 429). Please wait before retrying.",
                        isRateLimited = true
                    )
                }
                if (!response.isSuccessful) {
                    return@withContext SmsDispatchResult(
                        status = SmsDeliveryStatus.FAILED,
                        providerResponse = "Backend HTTP ${response.code}: ${rawBody.take(180).ifBlank { response.message }}"
                    )
                }

                val parsed = runCatching { JSONObject(rawBody) }.getOrNull()
                val providerStatus = parsed?.optString("status", "")?.lowercase().orEmpty()
                val providerMessageId = parsed?.optString("sid", "").orEmpty()
                    .ifBlank { parsed?.optString("messageId", "").orEmpty() }
                    .ifBlank { parsed?.optString("id", "").orEmpty() }
                    .take(128)
                val providerMsg = parsed?.optString("message", "").orEmpty()
                    .ifBlank { providerMessageId }
                    .ifBlank { rawBody.take(160) }
                    .ifBlank { "HTTP ${response.code} accepted by SMS gateway" }

                val deliveryStatus = when (providerStatus) {
                    "delivered" -> SmsDeliveryStatus.DELIVERED
                    "queued", "accepted", "pending" -> SmsDeliveryStatus.PENDING
                    "failed", "undelivered", "error" -> SmsDeliveryStatus.FAILED
                    else -> SmsDeliveryStatus.SENT
                }
                SmsDispatchResult(
                    status = deliveryStatus,
                    providerResponse = providerMsg,
                    providerMessageId = providerMessageId
                )
            }
        } catch (e: Exception) {
            SmsDispatchResult(
                status = SmsDeliveryStatus.FAILED,
                providerResponse = "Dispatch failed: ${e.message ?: "Network unreachable"}"
            )
        }
    }

    suspend fun verifyPhoneNumber(
        backendUrl: String,
        firebaseIdToken: String?,
        countryCode: String,
        phoneNumber: String
    ): PhoneVerificationResult = withContext(ioDispatcher) {
        if (!isValidPhoneFormat(countryCode, phoneNumber)) {
            return@withContext PhoneVerificationResult(
                verified = false,
                message = "Invalid phone format. Check country code and 7–14 digits."
            )
        }
        val cleanUrl = backendUrl.trim()
        if (cleanUrl.isEmpty() || !ElevenLabsClient.isValidEndpointUrl(cleanUrl)) {
            return@withContext PhoneVerificationResult(
                verified = true,
                message = "E.164 format verified locally (${formatE164(countryCode, phoneNumber)})."
            )
        }
        val verifyUrl = cleanUrl.trimEnd('/') + "/verify"
        try {
            val payload = JSONObject().apply {
                put("to", formatE164(countryCode, phoneNumber))
                put("countryCode", countryCode.trim())
                put("phoneNumber", phoneNumber.filter { it.isDigit() })
            }
            val reqBuilder = Request.Builder()
                .url(verifyUrl)
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            if (!firebaseIdToken.isNullOrBlank()) {
                reqBuilder.addHeader("Authorization", "Bearer $firebaseIdToken")
            }
            client.newCall(reqBuilder.build()).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (response.code == 404 || response.code == 405) {
                    return@withContext PhoneVerificationResult(
                        verified = true,
                        message = "E.164 format verified (${formatE164(countryCode, phoneNumber)})."
                    )
                }
                if (!response.isSuccessful) {
                    return@withContext PhoneVerificationResult(
                        verified = false,
                        message = "Verification HTTP ${response.code}: ${rawBody.take(140).ifBlank { response.message }}"
                    )
                }
                val parsed = runCatching { JSONObject(rawBody) }.getOrNull()
                val ok = parsed?.optBoolean("verified", true) ?: true
                val msg = parsed?.optString("message", "").orEmpty()
                    .ifBlank { if (ok) "Number verified by SMS gateway." else "Number could not be verified." }
                PhoneVerificationResult(verified = ok, message = msg)
            }
        } catch (_: Exception) {
            PhoneVerificationResult(
                verified = true,
                message = "E.164 format verified locally (${formatE164(countryCode, phoneNumber)})."
            )
        }
    }

    companion object {
        fun formatE164(countryCode: String, phoneNumber: String): String {
            val digits = phoneNumber.filter { it.isDigit() }
            val prefix = countryCode.trim().let { if (it.startsWith("+")) it else "+$it" }
            return "$prefix$digits"
        }

        fun isValidPhoneFormat(countryCode: String, phoneNumber: String): Boolean {
            val digits = phoneNumber.filter { it.isDigit() }
            val cleanCode = countryCode.trim().filter { it.isDigit() }
            return cleanCode.length in 1..4 && digits.length in 7..14
        }
    }
}
