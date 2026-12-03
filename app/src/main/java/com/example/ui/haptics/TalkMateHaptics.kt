package com.example.ui.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlin.math.roundToInt

enum class HapticStrength(
    val key: String,
    val label: String,
    val defaultLevel: Float
) {
    OFF("OFF", "Off", 0f),
    GENTLE("GENTLE", "Gentle", 0.25f),
    MEDIUM("MEDIUM", "Medium", 0.55f),
    STRONG("STRONG", "Strong", 0.90f);

    companion object {
        fun fromKey(key: String?): HapticStrength =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MEDIUM

        fun fromLevel(level: Float): HapticStrength = when {
            level <= 0.02f -> OFF
            level < 0.40f -> GENTLE
            level < 0.72f -> MEDIUM
            else -> STRONG
        }
    }
}

enum class HapticEventKind {
    BUTTON,
    SYMBOL,
    NAVIGATION,
    TOGGLE,
    ALERT
}

data class HapticPulseSpec(
    val amplitude: Int,
    val durationMs: Long,
    val isDoublePulse: Boolean = false
)

fun resolveHapticPulseSpec(
    enabled: Boolean,
    strength: HapticStrength,
    level: Float,
    kind: HapticEventKind
): HapticPulseSpec? {
    if (!enabled || strength == HapticStrength.OFF || level <= 0.02f) {
        return null
    }
    val effective = level.coerceIn(0.08f, 1.0f)
    return when (kind) {
        HapticEventKind.BUTTON -> HapticPulseSpec(
            amplitude = (40f + 190f * effective).roundToInt().coerceIn(1, 255),
            durationMs = (14f + 22f * effective).roundToInt().toLong()
        )
        HapticEventKind.SYMBOL -> HapticPulseSpec(
            amplitude = (55f + 200f * effective).roundToInt().coerceIn(1, 255),
            durationMs = (20f + 28f * effective).roundToInt().toLong()
        )
        HapticEventKind.NAVIGATION -> HapticPulseSpec(
            amplitude = (35f + 170f * effective).roundToInt().coerceIn(1, 255),
            durationMs = (12f + 16f * effective).roundToInt().toLong()
        )
        HapticEventKind.TOGGLE -> HapticPulseSpec(
            amplitude = (40f + 180f * effective).roundToInt().coerceIn(1, 255),
            durationMs = (14f + 18f * effective).roundToInt().toLong()
        )
        HapticEventKind.ALERT -> HapticPulseSpec(
            amplitude = (80f + 175f * effective).roundToInt().coerceIn(1, 255),
            durationMs = (28f + 32f * effective).roundToInt().toLong(),
            isDoublePulse = true
        )
    }
}

interface TalkMateHapticPerformer {
    val isEnabled: Boolean
    val strength: HapticStrength
    val level: Float

    fun perform(kind: HapticEventKind = HapticEventKind.BUTTON)

    fun performPreview(
        strengthOverride: HapticStrength,
        levelOverride: Float,
        kind: HapticEventKind = HapticEventKind.ALERT
    )

    fun performButton() = perform(HapticEventKind.BUTTON)
    fun performSymbol() = perform(HapticEventKind.SYMBOL)
    fun performNavigation() = perform(HapticEventKind.NAVIGATION)
    fun performToggle() = perform(HapticEventKind.TOGGLE)
    fun performAlert() = perform(HapticEventKind.ALERT)
}

object NoOpTalkMateHapticPerformer : TalkMateHapticPerformer {
    override val isEnabled: Boolean = false
    override val strength: HapticStrength = HapticStrength.OFF
    override val level: Float = 0f

    override fun perform(kind: HapticEventKind) = Unit

    override fun performPreview(
        strengthOverride: HapticStrength,
        levelOverride: Float,
        kind: HapticEventKind
    ) = Unit
}

class AndroidTalkMateHapticController(
    context: Context?
) : TalkMateHapticPerformer {

    private val vibrator: Vibrator? = runCatching {
        val appContext = context?.applicationContext ?: return@runCatching null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    override var isEnabled: Boolean = true
    override var strength: HapticStrength = HapticStrength.MEDIUM
    override var level: Float = HapticStrength.MEDIUM.defaultLevel

    var lastTriggeredSpec: HapticPulseSpec? = null
        private set
    var triggerCount: Int = 0
        private set

    fun updateConfig(enabled: Boolean, strength: HapticStrength, level: Float) {
        this.isEnabled = enabled
        this.strength = strength
        this.level = level.coerceIn(0f, 1f)
    }

    override fun perform(kind: HapticEventKind) {
        val spec = resolveHapticPulseSpec(
            enabled = isEnabled,
            strength = strength,
            level = level,
            kind = kind
        ) ?: return
        dispatchSpec(spec)
    }

    override fun performPreview(
        strengthOverride: HapticStrength,
        levelOverride: Float,
        kind: HapticEventKind
    ) {
        val spec = resolveHapticPulseSpec(
            enabled = strengthOverride != HapticStrength.OFF,
            strength = strengthOverride,
            level = levelOverride,
            kind = kind
        ) ?: return
        dispatchSpec(spec)
    }

    private fun dispatchSpec(spec: HapticPulseSpec) {
        lastTriggeredSpec = spec
        triggerCount += 1

        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return@runCatching
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val hasAmp = runCatching { vib.hasAmplitudeControl() }.getOrDefault(false)
                val effect = if (spec.isDoublePulse) {
                    val secondAmp = if (hasAmp) (spec.amplitude * 0.85f).roundToInt().coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
                    val firstAmp = if (hasAmp) spec.amplitude else VibrationEffect.DEFAULT_AMPLITUDE
                    VibrationEffect.createWaveform(
                        longArrayOf(0L, spec.durationMs, 48L, spec.durationMs),
                        intArrayOf(0, firstAmp, 0, secondAmp),
                        -1
                    )
                } else {
                    VibrationEffect.createOneShot(
                        spec.durationMs,
                        if (hasAmp) spec.amplitude else VibrationEffect.DEFAULT_AMPLITUDE
                    )
                }
                vib.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(spec.durationMs)
            }
        }
    }
}

val LocalTalkMateHaptics = staticCompositionLocalOf<TalkMateHapticPerformer> {
    NoOpTalkMateHapticPerformer
}

@Composable
fun rememberTalkMateHapticController(
    enabled: Boolean,
    strength: HapticStrength,
    level: Float
): AndroidTalkMateHapticController {
    val context = LocalContext.current
    val controller = remember(context) {
        AndroidTalkMateHapticController(context)
    }
    controller.updateConfig(enabled = enabled, strength = strength, level = level)
    return controller
}
