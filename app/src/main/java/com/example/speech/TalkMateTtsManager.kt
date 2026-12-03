package com.example.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.AppLanguage
import com.example.data.remote.ElevenLabsClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

data class ElevenLabsVoiceConfig(
    val enabled: Boolean = false,
    val backendProxyUrl: String = "",
    val sessionApiKey: String = "",
    val voiceId: String = "21m00Tcm4TlvDq8ikWAM",
    val voiceName: String = "Rachel (Default)",
    val speed: Float = 1.0f,
    val stability: Float = 0.55f,
    val similarity: Float = 0.75f
)

data class TtsStatus(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeLocaleNote: String? = null,
    val activeEngineLabel: String = "Android Offline TTS",
    val elevenLabsFallbackNote: String? = null
)

open class TalkMateTtsManager(
    context: Context,
    private val elevenLabsClient: ElevenLabsClient = ElevenLabsClient(context.applicationContext)
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeSpeechJob: Job? = null

    private val _status = MutableStateFlow(TtsStatus())
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRate: Float = 0.92f
    private var speechPitch: Float = 1.05f
    private var currentLanguage: AppLanguage = AppLanguage.ENGLISH
    private var elevenLabsConfig: ElevenLabsVoiceConfig = ElevenLabsVoiceConfig()

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { initStatus ->
                if (initStatus == TextToSpeech.SUCCESS) {
                    configureUtteranceListener()
                    applyVoiceSettings(currentLanguage, speechRate, speechPitch)
                    _status.update { it.copy(isReady = true) }
                } else {
                    _status.update {
                        it.copy(
                            isReady = false,
                            activeLocaleNote = "Device speech engine unavailable"
                        )
                    }
                }
            }
        } catch (_: Throwable) {
            _status.value = TtsStatus(
                isReady = false,
                isSpeaking = false,
                activeLocaleNote = "Speech engine unavailable in this environment"
            )
        }
    }

    private fun configureUtteranceListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _status.update { it.copy(isSpeaking = true, activeEngineLabel = "Android Offline TTS") }
            }

            override fun onDone(utteranceId: String?) {
                _status.update { it.copy(isSpeaking = false) }
            }

            @Deprecated("Deprecated in Android API")
            override fun onError(utteranceId: String?) {
                _status.update { it.copy(isSpeaking = false) }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _status.update { it.copy(isSpeaking = false) }
            }
        })
    }

    fun updateElevenLabsConfig(config: ElevenLabsVoiceConfig) {
        elevenLabsConfig = config
        if (!config.enabled) {
            _status.update {
                it.copy(
                    activeEngineLabel = "Android Offline TTS",
                    elevenLabsFallbackNote = null
                )
            }
        }
    }

    fun applyVoiceSettings(language: AppLanguage, rate: Float, pitch: Float) {
        currentLanguage = language
        speechRate = rate.coerceIn(0.4f, 1.8f)
        speechPitch = pitch.coerceIn(0.5f, 1.8f)

        val engine = tts ?: return
        engine.setSpeechRate(speechRate)
        engine.setPitch(speechPitch)

        val result = engine.setLanguage(language.ttsLocale)
        val note = when (result) {
            TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> {
                if (language != AppLanguage.ENGLISH) {
                    engine.setLanguage(Locale.US)
                    "${language.displayName} (${language.nativeName}) offline voice pack not installed on device — displaying localized text and using fallback voice."
                } else {
                    engine.setLanguage(Locale.US)
                    null
                }
            }
            else -> null
        }
        _status.update { it.copy(activeLocaleNote = note) }
    }

    open fun speak(text: String, language: AppLanguage = currentLanguage) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return

        activeSpeechJob?.cancel()
        elevenLabsClient.stopPlayback()

        val elConfig = elevenLabsConfig
        val hasElCreds = elConfig.backendProxyUrl.isNotBlank() || elConfig.sessionApiKey.isNotBlank()
        if (elConfig.enabled && hasElCreds) {
            activeSpeechJob = scope.launch {
                _status.update {
                    it.copy(
                        isSpeaking = true,
                        activeEngineLabel = "ElevenLabs (${elConfig.voiceName})",
                        elevenLabsFallbackNote = null
                    )
                }
                val result = elevenLabsClient.synthesizeSpeech(
                    text = cleaned,
                    voiceId = elConfig.voiceId,
                    speed = elConfig.speed,
                    stability = elConfig.stability,
                    similarity = elConfig.similarity,
                    backendProxyUrl = elConfig.backendProxyUrl,
                    sessionApiKey = elConfig.sessionApiKey
                )
                result.onSuccess { audioFile ->
                    elevenLabsClient.playAudioFile(
                        file = audioFile,
                        onStarted = {
                            _status.update {
                                it.copy(
                                    isSpeaking = true,
                                    activeEngineLabel = "ElevenLabs (${elConfig.voiceName})",
                                    elevenLabsFallbackNote = null
                                )
                            }
                        },
                        onCompleted = {
                            _status.update { it.copy(isSpeaking = false) }
                        },
                        onError = { err ->
                            _status.update {
                                it.copy(
                                    elevenLabsFallbackNote = "ElevenLabs playback failed ($err); using Android TTS.",
                                    activeEngineLabel = "Android Offline TTS"
                                )
                            }
                            speakViaNativeTts(cleaned, language)
                        }
                    )
                }.onFailure { err ->
                    _status.update {
                        it.copy(
                            elevenLabsFallbackNote = "ElevenLabs fallback (${err.message ?: "offline"}); using Android TTS.",
                            activeEngineLabel = "Android Offline TTS"
                        )
                    }
                    speakViaNativeTts(cleaned, language)
                }
            }
        } else {
            speakViaNativeTts(cleaned, language)
        }
    }

    private fun speakViaNativeTts(cleaned: String, language: AppLanguage) {
        val engine = tts
        if (engine == null || !_status.value.isReady) {
            _status.update { it.copy(isSpeaking = false) }
            return
        }
        if (language != currentLanguage) {
            applyVoiceSettings(language, speechRate, speechPitch)
        }
        _status.update { it.copy(activeEngineLabel = "Android Offline TTS") }
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        activeSpeechJob?.cancel()
        elevenLabsClient.stopPlayback()
        tts?.stop()
        _status.update { it.copy(isSpeaking = false) }
    }

    fun shutdown() {
        activeSpeechJob?.cancel()
        elevenLabsClient.stopPlayback()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        scope.cancel()
    }
}
