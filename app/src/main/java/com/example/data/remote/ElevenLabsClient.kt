package com.example.data.remote

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.ElevenLabsVoiceOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class ElevenLabsConnectionResult(
    val success: Boolean,
    val statusMessage: String,
    val voices: List<ElevenLabsVoiceOption> = emptyList(),
    val characterCount: Int? = null,
    val characterLimit: Int? = null
)

class ElevenLabsClient(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private var mediaPlayer: MediaPlayer? = null

    suspend fun testConnectionAndLoadVoices(
        backendProxyUrl: String,
        sessionApiKey: String
    ): ElevenLabsConnectionResult = withContext(Dispatchers.IO) {
        val cleanProxy = backendProxyUrl.trim().trimEnd('/')
        val cleanKey = sessionApiKey.trim()

        if (cleanProxy.isEmpty() && cleanKey.isEmpty()) {
            return@withContext ElevenLabsConnectionResult(
                success = false,
                statusMessage = "Configure your HTTPS Voice Proxy URL or enter a session API key to test connection. Native Android TTS remains active offline."
            )
        }

        if (cleanProxy.isNotEmpty() && !isValidEndpointUrl(cleanProxy)) {
            return@withContext ElevenLabsConnectionResult(
                success = false,
                statusMessage = "Invalid Proxy URL. Must start with https:// (or http://10.0.2.2 for local emulator dev)."
            )
        }

        try {
            val voicesUrl = if (cleanProxy.isNotEmpty()) "$cleanProxy/v1/voices" else "https://api.elevenlabs.io/v1/voices"
            val reqBuilder = Request.Builder().url(voicesUrl).get()
            if (cleanKey.isNotEmpty()) {
                reqBuilder.addHeader("xi-api-key", cleanKey)
            }

            client.newCall(reqBuilder.build()).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val detail = parseElevenLabsError(bodyStr)
                    return@withContext ElevenLabsConnectionResult(
                        success = false,
                        statusMessage = "HTTP ${response.code}: $detail"
                    )
                }

                val voices = parseVoicesJson(bodyStr)
                val usage = fetchSubscriptionUsage(cleanProxy, cleanKey)
                val quotaText = if (usage.first != null && usage.second != null) {
                    " • Quota ${usage.first}/${usage.second} chars"
                } else ""

                ElevenLabsConnectionResult(
                    success = true,
                    statusMessage = "Connected • ${voices.size} voices available$quotaText",
                    voices = voices,
                    characterCount = usage.first,
                    characterLimit = usage.second
                )
            }
        } catch (e: Exception) {
            ElevenLabsConnectionResult(
                success = false,
                statusMessage = "Connection failed: ${e.message ?: "Network error"}"
            )
        }
    }

    private fun fetchSubscriptionUsage(cleanProxy: String, cleanKey: String): Pair<Int?, Int?> {
        return try {
            val usageUrl = if (cleanProxy.isNotEmpty()) "$cleanProxy/v1/user/subscription" else "https://api.elevenlabs.io/v1/user/subscription"
            val reqBuilder = Request.Builder().url(usageUrl).get()
            if (cleanKey.isNotEmpty()) reqBuilder.addHeader("xi-api-key", cleanKey)

            client.newCall(reqBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) return Pair(null, null)
                val json = JSONObject(response.body?.string().orEmpty())
                val count = if (json.has("character_count")) json.getInt("character_count") else null
                val limit = if (json.has("character_limit")) json.getInt("character_limit") else null
                Pair(count, limit)
            }
        } catch (_: Exception) {
            Pair(null, null)
        }
    }

    suspend fun synthesizeSpeech(
        text: String,
        voiceId: String,
        speed: Float,
        stability: Float,
        similarity: Float,
        backendProxyUrl: String,
        sessionApiKey: String
    ): Result<File> = withContext(Dispatchers.IO) {
        val cleanProxy = backendProxyUrl.trim().trimEnd('/')
        val cleanKey = sessionApiKey.trim()
        val cleanVoice = voiceId.trim().ifBlank { "21m00Tcm4TlvDq8ikWAM" }

        if (cleanProxy.isEmpty() && cleanKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("ElevenLabs proxy URL or session key not configured"))
        }
        if (cleanProxy.isNotEmpty() && !isValidEndpointUrl(cleanProxy)) {
            return@withContext Result.failure(IllegalArgumentException("Invalid HTTPS proxy URL"))
        }

        try {
            val ttsUrl = if (cleanProxy.isNotEmpty()) {
                "$cleanProxy/v1/text-to-speech/$cleanVoice"
            } else {
                "https://api.elevenlabs.io/v1/text-to-speech/$cleanVoice"
            }

            val payload = JSONObject().apply {
                put("text", text)
                put("model_id", "eleven_multilingual_v2")
                put("voice_settings", JSONObject().apply {
                    put("stability", stability.toDouble().coerceIn(0.0, 1.0))
                    put("similarity_boost", similarity.toDouble().coerceIn(0.0, 1.0))
                    put("speed", speed.toDouble().coerceIn(0.5, 1.5))
                })
            }

            val reqBuilder = Request.Builder()
                .url(ttsUrl)
                .addHeader("Accept", "audio/mpeg")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))

            if (cleanKey.isNotEmpty()) {
                reqBuilder.addHeader("xi-api-key", cleanKey)
            }

            client.newCall(reqBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    val err = parseElevenLabsError(response.body?.string().orEmpty())
                    return@withContext Result.failure(IllegalStateException("HTTP ${response.code}: $err"))
                }
                val bytes = response.body?.bytes()
                    ?: return@withContext Result.failure(IllegalStateException("Empty audio response"))

                val outFile = File(context.cacheDir, "talkmate_elevenlabs_speech.mp3")
                outFile.writeBytes(bytes)
                Result.success(outFile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun playAudioFile(
        file: File,
        onStarted: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        stopPlayback()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    onStarted()
                    mp.start()
                }
                setOnCompletionListener {
                    stopPlayback()
                    onCompleted()
                }
                setOnErrorListener { _, what, extra ->
                    stopPlayback()
                    onError("MediaPlayer error ($what/$extra)")
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            stopPlayback()
            onError(e.message ?: "Unable to play audio")
        }
    }

    fun stopPlayback() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    companion object {
        fun isValidEndpointUrl(url: String): Boolean {
            val trimmed = url.trim()
            return trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("http://10.0.2.2", ignoreCase = true) ||
                trimmed.startsWith("http://127.0.0.1", ignoreCase = true)
        }

        fun parseVoicesJson(rawJson: String): List<ElevenLabsVoiceOption> {
            return runCatching {
                val root = JSONObject(rawJson)
                val arr: JSONArray = root.optJSONArray("voices") ?: return emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("voice_id")
                        val name = obj.optString("name")
                        if (id.isNotBlank() && name.isNotBlank()) {
                            add(
                                ElevenLabsVoiceOption(
                                    voiceId = id,
                                    name = name,
                                    category = obj.optString("category", ""),
                                    previewUrl = obj.optString("preview_url").takeIf { it.isNotBlank() }
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }

        private fun parseElevenLabsError(rawJson: String): String {
            return runCatching {
                val json = JSONObject(rawJson)
                val detail = json.opt("detail")
                when (detail) {
                    is JSONObject -> detail.optString("message", rawJson.take(140))
                    is String -> detail
                    else -> json.optString("message", rawJson.take(140))
                }
            }.getOrElse { rawJson.take(140).ifBlank { "Request rejected" } }
        }
    }
}
