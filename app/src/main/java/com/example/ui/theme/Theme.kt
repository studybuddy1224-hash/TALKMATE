package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.BubbleBurstOverlay
import com.example.ui.components.LocalBubbleBurst
import com.example.ui.components.rememberBubbleBurstController
import com.example.ui.haptics.HapticStrength
import com.example.ui.haptics.LocalTalkMateHaptics
import com.example.ui.haptics.rememberTalkMateHapticController

enum class ThemeMode(val key: String, val label: String) {
    DARK("DARK", "Dark Mode"),
    LIGHT("LIGHT", "Light Mode"),
    SYSTEM("SYSTEM", "Follow System Theme");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DARK
    }
}

enum class AnimationIntensity(val key: String, val label: String) {
    OFF("OFF", "Off"),
    SUBTLE("SUBTLE", "Subtle"),
    CINEMATIC("CINEMATIC", "Cinematic");

    companion object {
        fun fromKey(key: String?): AnimationIntensity =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: CINEMATIC
    }
}

enum class TalkMateOsStyle(val key: String, val label: String, val subtitle: String) {
    IOS(
        key = "IOS",
        label = "TalkMate iOS Style",
        subtitle = "Ultra-frosted translucent glass, fluid capsule geometry & soft specular borders"
    ),
    ANDROID(
        key = "ANDROID",
        label = "TalkMate Android Style",
        subtitle = "Material 3 Expressive tonal cards, structured corners & crisp contrast borders"
    ),
    FUSION(
        key = "FUSION",
        label = "TalkMate Fusion Style",
        subtitle = "Signature blend of iOS depth translucency and Material 3 adaptive color glow"
    );

    companion object {
        fun fromKey(key: String?): TalkMateOsStyle =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: FUSION
    }
}

enum class SymbolSizePreset(
    val key: String,
    val label: String,
    val cardHeightDp: Dp,
    val badgeSizeDp: Dp,
    val iconSizeDp: Dp
) {
    COMPACT("COMPACT", "Compact", 138.dp, 46.dp, 24.dp),
    STANDARD("STANDARD", "Standard", 156.dp, 54.dp, 28.dp),
    LARGE("LARGE", "Large", 184.dp, 64.dp, 32.dp);

    companion object {
        fun fromKey(key: String?): SymbolSizePreset =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: STANDARD
    }
}

enum class SymbolSpacingPreset(
    val key: String,
    val label: String,
    val gridSpacingDp: Dp
) {
    COMPACT("COMPACT", "Compact", 8.dp),
    STANDARD("STANDARD", "Balanced", 12.dp),
    RELAXED("RELAXED", "Spacious", 16.dp);

    companion object {
        fun fromKey(key: String?): SymbolSpacingPreset =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: STANDARD
    }
}

data class TalkMateSensoryConfig(
    val calmMode: Boolean = false,
    val largeText: Boolean = false,
    val highContrast: Boolean = false,
    val isDark: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.CINEMATIC,
    val osStyle: TalkMateOsStyle = TalkMateOsStyle.FUSION,
    val symbolSizePreset: SymbolSizePreset = SymbolSizePreset.STANDARD,
    val symbolSpacingPreset: SymbolSpacingPreset = SymbolSpacingPreset.STANDARD
) {
    val effectiveMotion: AnimationIntensity
        get() = if (calmMode) AnimationIntensity.OFF else animationIntensity
}

data class TalkMatePalette(
    val isDark: Boolean = true,
    val highContrast: Boolean = false,
    val bgTop: Color = DeepSpaceNavy,
    val bgMid: Color = MidnightNavy,
    val bgBottom: Color = CosmicPurple,
    val surfaceCard: Color = GlassSurfaceBase,
    val surfaceCardElevated: Color = GlassSurfaceElevated,
    val surfaceBar: Color = MidnightNavy,
    val surfaceDialog: Color = MidnightNavy,
    val borderSubtle: Color = GlassBorderLight,
    val textPrimary: Color = TextPrimaryLight,
    val textSecondary: Color = TextSecondaryLight,
    val accentPrimary: Color = ElectricCyan,
    val accentSecondary: Color = SoftViolet,
    val inputContainer: Color = MidnightNavy.copy(alpha = 0.65f)
)

val LocalSensoryConfig = staticCompositionLocalOf { TalkMateSensoryConfig() }
val LocalTalkMatePalette = staticCompositionLocalOf { TalkMatePalette() }

private val TalkMateDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnAccentDark,
    primaryContainer = Color(0xFF173A63),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = SoftViolet,
    onSecondary = OnAccentDark,
    secondaryContainer = Color(0xFF332366),
    onSecondaryContainer = Color(0xFFEDE9FE),
    tertiary = RadiantPink,
    onTertiary = OnAccentDark,
    tertiaryContainer = Color(0xFF561D43),
    onTertiaryContainer = Color(0xFFFCE7F3),
    background = DeepSpaceNavy,
    onBackground = TextPrimaryLight,
    surface = MidnightNavy,
    onSurface = TextPrimaryLight,
    surfaceVariant = GlassSurfaceBase,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainer = GlassSurfaceBase,
    surfaceContainerHigh = GlassSurfaceElevated,
    surfaceContainerHighest = GlassSurfaceHighlight,
    outline = GlassBorderLight,
    outlineVariant = Color(0x3394A3B8),
    error = WarmRose,
    onError = Color.White,
    errorContainer = Color(0xFF4C1427),
    onErrorContainer = Color(0xFFFFE4E6),
)

private val TalkMateLightColorScheme = lightColorScheme(
    primary = ElectricCyanDeep,
    onPrimary = Color.White,
    primaryContainer = SoftCyanMist,
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = RoyalViolet,
    onSecondary = Color.White,
    secondaryContainer = SoftLavenderMist,
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = VividMagenta,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCE7F3),
    onTertiaryContainer = Color(0xFF831843),
    background = SoftDaySky,
    onBackground = TextPrimaryDark,
    surface = LightCardSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainer = LightCardSurface,
    surfaceContainerHigh = LightCardElevated,
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = LightCardBorder,
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFBE123C),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
)

private val TalkMateShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun resolveIsDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun TalkMateTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    calmMode: Boolean = false,
    largeText: Boolean = false,
    highContrast: Boolean = false,
    animationIntensity: AnimationIntensity = AnimationIntensity.CINEMATIC,
    hapticEnabled: Boolean = true,
    hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    hapticLevel: Float = 0.55f,
    osStyle: TalkMateOsStyle = TalkMateOsStyle.FUSION,
    symbolSizePreset: SymbolSizePreset = SymbolSizePreset.STANDARD,
    symbolSpacingPreset: SymbolSpacingPreset = SymbolSpacingPreset.STANDARD,
    content: @Composable () -> Unit
) {
    val isDark = resolveIsDarkTheme(themeMode)
    val effectiveMotion = if (calmMode) AnimationIntensity.OFF else animationIntensity
    val animDuration = when (effectiveMotion) {
        AnimationIntensity.OFF -> 0
        AnimationIntensity.SUBTLE -> 180
        AnimationIntensity.CINEMATIC -> 280
    }

    val targetPalette = if (isDark) {
        TalkMatePalette(
            isDark = true,
            highContrast = highContrast,
            bgTop = if (highContrast) Color(0xFF030510) else DeepSpaceNavy,
            bgMid = if (highContrast) Color(0xFF070B1E) else MidnightNavy,
            bgBottom = if (highContrast) Color(0xFF0E0B26) else CosmicPurple,
            surfaceCard = if (highContrast) Color(0xFF101531) else GlassSurfaceBase,
            surfaceCardElevated = if (highContrast) Color(0xFF1A224A) else GlassSurfaceElevated,
            surfaceBar = if (highContrast) Color(0xFF050817) else MidnightNavy,
            surfaceDialog = MidnightNavy,
            borderSubtle = if (highContrast) Color(0x99F8FAFC) else GlassBorderLight,
            textPrimary = if (highContrast) Color.White else TextPrimaryLight,
            textSecondary = if (highContrast) Color(0xFFE2E8F0) else TextSecondaryLight,
            accentPrimary = ElectricCyan,
            accentSecondary = SoftViolet,
            inputContainer = MidnightNavy.copy(alpha = 0.72f)
        )
    } else {
        TalkMatePalette(
            isDark = false,
            highContrast = highContrast,
            bgTop = if (highContrast) Color(0xFFFFFFFF) else SoftDaySky,
            bgMid = if (highContrast) Color(0xFFF8FAFC) else SoftCyanMist,
            bgBottom = if (highContrast) Color(0xFFF1F5F9) else SoftLavenderMist,
            surfaceCard = Color.White,
            surfaceCardElevated = LightCardElevated,
            surfaceBar = Color(0xFFFFFFFF),
            surfaceDialog = Color(0xFFFFFFFF),
            borderSubtle = if (highContrast) Color(0xFF0F172A) else LightCardBorder,
            textPrimary = if (highContrast) Color.Black else TextPrimaryDark,
            textSecondary = if (highContrast) Color(0xFF0F172A) else TextSecondaryDark,
            accentPrimary = ElectricCyanDeep,
            accentSecondary = RoyalViolet,
            inputContainer = Color(0xFFF8FAFC)
        )
    }

    val bgTop by animateColorAsState(targetPalette.bgTop, tween(animDuration), label = "bg_top")
    val bgMid by animateColorAsState(targetPalette.bgMid, tween(animDuration), label = "bg_mid")
    val bgBottom by animateColorAsState(targetPalette.bgBottom, tween(animDuration), label = "bg_bottom")
    val surfaceCard by animateColorAsState(targetPalette.surfaceCard, tween(animDuration), label = "surface_card")
    val surfaceBar by animateColorAsState(targetPalette.surfaceBar, tween(animDuration), label = "surface_bar")
    val textPrimary by animateColorAsState(targetPalette.textPrimary, tween(animDuration), label = "text_primary")
    val textSecondary by animateColorAsState(targetPalette.textSecondary, tween(animDuration), label = "text_secondary")

    val animatedPalette = targetPalette.copy(
        bgTop = bgTop,
        bgMid = bgMid,
        bgBottom = bgBottom,
        surfaceCard = surfaceCard,
        surfaceBar = surfaceBar,
        textPrimary = textPrimary,
        textSecondary = textSecondary
    )

    val colorScheme = if (isDark) TalkMateDarkColorScheme else TalkMateLightColorScheme
    val hapticController = rememberTalkMateHapticController(
        enabled = hapticEnabled,
        strength = hapticStrength,
        level = hapticLevel
    )

    CompositionLocalProvider(
        LocalSensoryConfig provides TalkMateSensoryConfig(
            calmMode = calmMode,
            largeText = largeText,
            highContrast = highContrast,
            isDark = isDark,
            animationIntensity = animationIntensity,
            osStyle = osStyle,
            symbolSizePreset = symbolSizePreset,
            symbolSpacingPreset = symbolSpacingPreset
        ),
        LocalTalkMatePalette provides animatedPalette,
        LocalTalkMateHaptics provides hapticController
    ) {
        val bubbleController = rememberBubbleBurstController()
        CompositionLocalProvider(LocalBubbleBurst provides bubbleController) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = talkMateTypography(largeText = largeText),
                shapes = TalkMateShapes
            ) {
                Box {
                    content()
                    BubbleBurstOverlay(
                        controller = bubbleController,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }
    }
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    TalkMateTheme(content = content)
}
