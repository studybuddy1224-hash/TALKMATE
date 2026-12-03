package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.EmergencyContactEntity
import com.example.ui.haptics.HapticEventKind
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.SosSessionState

@Composable
fun SosEmergencyModal(
    sosState: SosSessionState,
    primaryContact: EmergencyContactEntity?,
    defaultMessage: String,
    onCancelCountdown: () -> Unit,
    onSendNow: () -> Unit,
    onDismissOutcome: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val context = LocalContext.current

    if (!sosState.isCountdownActive && !sosState.isSending && sosState.lastOutcome == null) return

    Dialog(onDismissRequest = {
        if (sosState.isCountdownActive) onCancelCountdown() else onDismissOutcome()
    }) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sos_modal_dialog"),
            accentStart = WarmRose,
            accentEnd = SoftCoral,
            cornerRadius = 28.dp,
            isHighlighted = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    TalkMateRadarPulse(
                        active = sosState.isCountdownActive,
                        color = WarmRose,
                        size = 86.dp
                    )
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(WarmRose, SoftCoral))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.sos_countdown_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmRose,
                    textAlign = TextAlign.Center
                )

                if (sosState.isCountdownActive) {
                    Text(
                        text = "Sending alert in ${sosState.secondsRemaining}s",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = primaryContact?.let { "Recipient: ${it.name} (${it.fullPhoneNumber})" }
                            ?: "No primary emergency contact configured yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    val (cancelHolder, wrappedCancelClick) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = EmeraldSuccess,
                        endColor = ElectricCyan,
                        onClick = onCancelCountdown
                    )
                    Button(
                        onClick = wrappedCancelClick,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .trackRootTapCoordinates(cancelHolder)
                            .testTag("sos_cancel_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.sos_cancel_button),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    val (sendNowHolder, wrappedSendNowClick) = rememberTalkMateTapAction(
                        kind = HapticEventKind.ALERT,
                        startColor = WarmRose,
                        endColor = SoftCoral,
                        onClick = onSendNow
                    )
                    OutlinedButton(
                        onClick = wrappedSendNowClick,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, WarmRose),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .trackRootTapCoordinates(sendNowHolder)
                            .testTag("sos_send_now_button")
                    ) {
                        Text("Send Immediately", color = WarmRose, style = MaterialTheme.typography.labelLarge)
                    }
                } else if (sosState.isSending) {
                    CircularProgressIndicator(color = WarmRose)
                    Text(
                        text = "Contacting emergency gateway…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textPrimary
                    )
                } else if (sosState.lastOutcome != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceCardElevated,
                        border = BorderStroke(1.dp, palette.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = sosState.lastOutcome,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(14.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (primaryContact != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GradientActionButton(
                                text = "Call ${primaryContact.name}",
                                icon = Icons.Rounded.Call,
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${primaryContact.fullPhoneNumber}"))
                                    runCatching { context.startActivity(dialIntent) }
                                },
                                gradientColors = listOf(WarmRose, SoftCoral),
                                modifier = Modifier.weight(1f)
                            )
                            GradientActionButton(
                                text = "SMS App",
                                icon = Icons.Rounded.Sms,
                                onClick = {
                                    val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${primaryContact.fullPhoneNumber}")).apply {
                                        putExtra("sms_body", defaultMessage)
                                    }
                                    runCatching { context.startActivity(smsIntent) }
                                },
                                gradientColors = listOf(ElectricCyan, EmeraldSuccess),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val (doneHolder, wrappedDoneClick) = rememberTalkMateTapAction(
                        kind = HapticEventKind.BUTTON,
                        startColor = ElectricCyan,
                        endColor = EmeraldSuccess,
                        onClick = onDismissOutcome
                    )
                    Button(
                        onClick = wrappedDoneClick,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .trackRootTapCoordinates(doneHolder)
                            .testTag("sos_done_button")
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
