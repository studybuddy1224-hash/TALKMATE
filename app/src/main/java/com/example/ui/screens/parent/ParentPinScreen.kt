package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CosmicBackground
import com.example.ui.components.FloatingIconOrbButton
import com.example.ui.components.GlassCard
import com.example.ui.components.rememberFloatingPressScale
import com.example.ui.components.rememberTalkMateTapAction
import com.example.ui.components.trackRootTapCoordinates
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.WarmRose

@Composable
fun ParentPinScreen(
    pinEnabled: Boolean,
    isDefaultPin: Boolean,
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pinEnabled) {
        if (!pinEnabled) {
            onUnlocked()
        }
    }

    fun appendDigit(digit: String) {
        if (enteredPin.length >= 4) return
        errorMessage = null
        val updated = enteredPin + digit
        enteredPin = updated
        if (updated.length == 4) {
            if (onVerifyPin(updated)) {
                onUnlocked()
            } else {
                errorMessage = "Incorrect PIN. Please try again."
                enteredPin = ""
            }
        }
    }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingIconOrbButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(id = R.string.cd_back),
                    onClick = onBack,
                    accentColor = SoftViolet,
                    modifier = Modifier.testTag("pin_back_button")
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("parent_pin_card"),
                accentStart = SoftViolet,
                accentEnd = RadiantPink,
                cornerRadius = 28.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .shadow(12.dp, CircleShape, ambientColor = SoftViolet, spotColor = RadiantPink)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoyalViolet, RadiantPink))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Parent PIN Lock",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Parent Mode Lock",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Enter 4-digit Parent PIN to manage settings",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { index ->
                            val filled = index < enteredPin.length
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) Brush.linearGradient(listOf(ElectricCyan, RadiantPink))
                                        else Brush.linearGradient(listOf(palette.surfaceCardElevated, palette.surfaceCardElevated))
                                    )
                                    .border(
                                        width = 1.6.dp,
                                        color = if (filled) palette.accentPrimary else palette.borderSubtle,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmRose,
                            modifier = Modifier.testTag("pin_error_text")
                        )
                    } else if (isDefaultPin) {
                        Text(
                            text = stringResource(id = R.string.parent_default_pin_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary,
                            textAlign = TextAlign.Center
                        )
                    }

                    val keypadRows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("C", "0", "DEL")
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        keypadRows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                row.forEach { key ->
                                    PinKeyButton(
                                        label = key,
                                        onClick = {
                                            when (key) {
                                                "C" -> {
                                                    enteredPin = ""
                                                    errorMessage = null
                                                }
                                                "DEL" -> {
                                                    if (enteredPin.isNotEmpty()) {
                                                        enteredPin = enteredPin.dropLast(1)
                                                    }
                                                }
                                                else -> appendDigit(key)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    onClick: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberFloatingPressScale(interactionSource = interactionSource, pressedScale = 0.90f)
    val (tapHolder, wrappedOnClick) = rememberTalkMateTapAction(
        kind = HapticEventKind.BUTTON,
        startColor = if (label == "C") RadiantPink else SoftViolet,
        endColor = ElectricCyan,
        onClick = onClick
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .size(68.dp)
            .shadow(8.dp, CircleShape, ambientColor = SoftViolet.copy(alpha = 0.25f), spotColor = ElectricCyan.copy(alpha = 0.25f))
            .clip(CircleShape)
            .background(palette.surfaceCardElevated.copy(alpha = 0.94f))
            .border(1.2.dp, palette.borderSubtle, CircleShape)
            .trackRootTapCoordinates(tapHolder)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = SoftViolet),
                onClick = wrappedOnClick
            )
            .testTag("pin_key_$label"),
        contentAlignment = Alignment.Center
    ) {
        if (label == "DEL") {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Delete digit",
                tint = palette.textPrimary,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (label == "C") RadiantPink else palette.textPrimary
            )
        }
    }
}
