package com.example.ui.screens.parent

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.SmsDeliveryStatus
import com.example.data.model.TalkMateExtendedCatalog
import com.example.data.remote.SmsBackendClient
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.VisualStatusChip
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState

private enum class SmsSectionTab(val label: String) {
    AUTO_RULES("Auto-SMS Rules"),
    MANUAL_GATEWAY("Gateway & Send"),
    HISTORY("History")
}

@Composable
fun ParentEmergencyContactsSection(
    uiState: TalkMateUiState,
    onSaveContact: (EmergencyContactEntity) -> Unit,
    onVerifyContact: (EmergencyContactEntity) -> Unit,
    onToggleAutoSmsRecipient: (EmergencyContactEntity, Boolean) -> Unit,
    onDeleteContact: (Int) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    var editingId by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("+91") }
    var phone by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("Parent") }
    var isPrimary by remember { mutableStateOf(uiState.emergencyContacts.isEmpty()) }
    var receiveAutoSms by remember { mutableStateOf(true) }
    var pendingDeleteContact by remember { mutableStateOf<EmergencyContactEntity?>(null) }

    fun resetForm() {
        editingId = 0
        name = ""
        countryCode = "+91"
        phone = ""
        relationship = "Parent"
        isPrimary = false
        receiveAutoSms = true
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_emergency_contacts_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SunnyAmber,
                accentEnd = WarmRose,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (editingId == 0) "Add Trusted Emergency Contact" else "Edit Emergency Contact",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    Text("COUNTRY CODE", style = MaterialTheme.typography.labelSmall, color = SunnyAmber)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TalkMateExtendedCatalog.countryCodes) { cc ->
                            val selected = cc.dialCode == countryCode
                            Surface(
                                onClick = { countryCode = cc.dialCode },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.borderSubtle)
                            ) {
                                Text(
                                    text = "${cc.flagLabel} ${cc.dialCode}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    TalkMateTextField(name, { name = it }, "Contact Name (e.g., Mom, Dad, School Nurse)", testTag = "contact_name_input")
                    TalkMateTextField(phone, { phone = it }, "Phone Number (digits only)", testTag = "contact_phone_input")
                    TalkMateTextField(relationship, { relationship = it }, "Relationship (Parent, Caregiver, Doctor)")
                    SettingsToggleRow(
                        title = "Primary Emergency Contact",
                        subtitle = "Used first by SOS alerts and Communication Passport",
                        checked = isPrimary,
                        onCheckedChange = { isPrimary = it }
                    )
                    SettingsToggleRow(
                        title = "Receive Symbol-Triggered Auto-SMS",
                        subtitle = "Dispatches automatic alerts when enabled symbols are tapped",
                        checked = receiveAutoSms,
                        onCheckedChange = { receiveAutoSms = it }
                    )

                    val validFormat = SmsBackendClient.isValidPhoneFormat(countryCode, phone)
                    GradientActionButton(
                        text = if (editingId == 0) "Save Emergency Contact" else "Update Contact",
                        icon = Icons.Rounded.Add,
                        enabled = name.isNotBlank() && validFormat,
                        onClick = {
                            onSaveContact(
                                EmergencyContactEntity(
                                    id = editingId,
                                    name = name.trim(),
                                    countryCode = countryCode,
                                    phoneNumber = phone.filter { it.isDigit() },
                                    relationship = relationship.trim().ifBlank { "Caregiver" },
                                    primaryContact = isPrimary,
                                    verified = validFormat,
                                    receiveAutoSms = receiveAutoSms
                                )
                            )
                            resetForm()
                        },
                        gradientColors = listOf(SunnyAmber, WarmRose),
                        cornerRadius = 999.dp,
                        modifier = Modifier.fillMaxWidth().testTag("save_contact_button")
                    )
                }
            }
        }

        item {
            Text("SAVED TRUSTED CONTACTS (${uiState.emergencyContacts.size})", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary)
        }

        items(uiState.emergencyContacts, key = { it.id }) { contact ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = if (contact.primaryContact) EmeraldBright else SunnyAmber,
                accentEnd = ElectricBlue,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(contact.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                if (contact.primaryContact) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Rounded.Star, contentDescription = "Primary", tint = SunnyAmber, modifier = Modifier.size(16.dp))
                                }
                                if (contact.verified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = EmeraldBright, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("${contact.fullPhoneNumber} • ${contact.relationship}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        TextButton(
                            onClick = { onVerifyContact(contact) },
                            modifier = Modifier.testTag("verify_contact_${contact.id}")
                        ) {
                            Text(if (contact.verified) "Re-verify" else "Verify", color = if (contact.verified) EmeraldBright else SunnyAmber)
                        }
                        IconButton(onClick = {
                            editingId = contact.id
                            name = contact.name
                            countryCode = contact.countryCode
                            phone = contact.phoneNumber
                            relationship = contact.relationship
                            isPrimary = contact.primaryContact
                            receiveAutoSms = contact.receiveAutoSms
                        }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit contact", tint = palette.accentPrimary) }
                        IconButton(
                            onClick = { pendingDeleteContact = contact },
                            modifier = Modifier.testTag("delete_contact_${contact.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete contact", tint = WarmRose)
                        }
                    }
                    SettingsToggleRow(
                        title = "Auto-SMS Recipient",
                        subtitle = if (contact.verified) "Receives symbol-triggered SMS alerts" else "Verify phone number before enabling",
                        checked = contact.verified && contact.receiveAutoSms,
                        onCheckedChange = { enabled -> if (contact.verified) onToggleAutoSmsRecipient(contact, enabled) }
                    )
                }
            }
        }
    }

    pendingDeleteContact?.let { contact ->
        AlertDialog(
            onDismissRequest = { pendingDeleteContact = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Delete Emergency Contact?", color = palette.textPrimary) },
            text = {
                Text(
                    "Remove ${contact.name} (${contact.fullPhoneNumber}) from trusted SOS and Auto-SMS contacts?",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteContact = null
                        onDeleteContact(contact.id)
                    },
                    modifier = Modifier.testTag("confirm_delete_contact_button")
                ) { Text("Delete", color = WarmRose) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteContact = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
fun ParentSmsNotificationSection(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onSendSms: (EmergencyContactEntity, String, Boolean) -> Unit,
    onToggleContactAutoSms: (EmergencyContactEntity, Boolean) -> Unit,
    onToggleCategoryAutoSms: (String, Boolean) -> Unit,
    onToggleSymbolAutoSms: (ConfigurableSmsSymbol, Boolean) -> Unit,
    onUpdateSymbolCustomMessage: (ConfigurableSmsSymbol, String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val context = LocalContext.current
    val settings = uiState.settings
    var activeTab by rememberSaveable { mutableStateOf(SmsSectionTab.AUTO_RULES) }
    var webhookUrl by remember { mutableStateOf(settings.smsBackendUrl) }
    LaunchedEffect(settings.smsBackendUrl) {
        if (webhookUrl != settings.smsBackendUrl) webhookUrl = settings.smsBackendUrl
    }

    var selectedContact by remember(uiState.emergencyContacts) {
        mutableStateOf(uiState.primaryEmergencyContact ?: uiState.emergencyContacts.firstOrNull())
    }
    var smsMessage by remember { mutableStateOf("Emergency alert: Your child needs assistance. Please contact the parent immediately.") }
    var pendingConfirmSms by remember { mutableStateOf<Pair<EmergencyContactEntity, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_sms_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmsSectionTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    onClick = { activeTab = tab },
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCard,
                    border = BorderStroke(1.2.dp, if (selected) palette.accentPrimary else palette.borderSubtle),
                    shadowElevation = if (selected) 6.dp else 0.dp,
                    modifier = Modifier.weight(1f).testTag("sms_tab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) palette.textPrimary else palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                    )
                }
            }
        }

        when (activeTab) {
            SmsSectionTab.AUTO_RULES -> ParentAutoSmsRulesTab(
                uiState = uiState,
                onUpdateSettings = onUpdateSettings,
                onToggleContactAutoSms = onToggleContactAutoSms,
                onToggleCategoryAutoSms = onToggleCategoryAutoSms,
                onToggleSymbolAutoSms = onToggleSymbolAutoSms,
                onUpdateSymbolCustomMessage = onUpdateSymbolCustomMessage
            )

            SmsSectionTab.MANUAL_GATEWAY -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentStart = ElectricCyan,
                        accentEnd = ElectricBlue,
                        cornerRadius = 24.dp,
                        isHighlighted = true,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("SMS Gateway & Manual Alert", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)

                            TalkMateTextField(
                                value = webhookUrl,
                                onValueChange = {
                                    webhookUrl = it
                                    onUpdateSettings { s -> s.copy(smsBackendUrl = it.trim()) }
                                },
                                label = "HTTPS SMS Gateway Webhook URL (Server-Side Twilio / Provider)",
                                testTag = "sms_webhook_input"
                            )

                            SettingsToggleRow(
                                title = "Include Coarse Location in Alerts",
                                subtitle = "Requires granted Approximate Location permission",
                                checked = settings.smsIncludeLocation,
                                onCheckedChange = { c -> onUpdateSettings { it.copy(smsIncludeLocation = c) } }
                            )

                            if (uiState.emergencyContacts.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(uiState.emergencyContacts) { contact ->
                                        val selected = selectedContact?.id == contact.id
                                        Surface(
                                            onClick = { selectedContact = contact },
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCardElevated,
                                            border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.borderSubtle)
                                        ) {
                                            Text(
                                                text = "${contact.name} (${contact.fullPhoneNumber})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.textPrimary,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            TalkMateTextField(smsMessage, { smsMessage = it }, "Notification Message", singleLine = false, testTag = "sms_message_input")

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                GradientActionButton(
                                    text = "Send via Gateway",
                                    icon = Icons.AutoMirrored.Rounded.Send,
                                    enabled = selectedContact != null && smsMessage.isNotBlank(),
                                    onClick = { selectedContact?.let { pendingConfirmSms = Pair(it, smsMessage.trim()) } },
                                    gradientColors = listOf(ElectricCyan, ElectricBlue),
                                    cornerRadius = 999.dp,
                                    modifier = Modifier.weight(1f).testTag("send_gateway_sms_button")
                                )
                                GradientActionButton(
                                    text = "Open SMS App",
                                    icon = Icons.Rounded.Sms,
                                    enabled = selectedContact != null,
                                    onClick = {
                                        selectedContact?.let { target ->
                                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${target.fullPhoneNumber}")).apply {
                                                putExtra("sms_body", smsMessage.trim())
                                            }
                                            runCatching { context.startActivity(intent) }
                                        }
                                    },
                                    gradientColors = listOf(SunnyAmber, RadiantPink),
                                    cornerRadius = 999.dp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            SmsSectionTab.HISTORY -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("sms_history_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "NOTIFICATION DELIVERY HISTORY (${uiState.smsLogs.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentPrimary
                    )
                }
                if (uiState.smsLogs.isEmpty()) {
                    item {
                        Text(
                            "No SMS dispatches logged yet. Tapping enabled symbols in Child Mode or sending alerts here records full delivery logs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
                items(uiState.smsLogs, key = { it.id }) { log ->
                    val st = SmsDeliveryStatus.fromKey(log.deliveryStatus)
                    val badgeColor = when (st) {
                        SmsDeliveryStatus.DELIVERED -> EmeraldBright
                        SmsDeliveryStatus.SENT -> ElectricCyan
                        SmsDeliveryStatus.PENDING -> SunnyAmber
                        SmsDeliveryStatus.FAILED -> WarmRose
                    }
                    val originTag = when {
                        log.emergency -> "SOS"
                        log.autoTriggered -> "AUTO"
                        else -> "MANUAL"
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth(), accentStart = badgeColor, accentEnd = palette.borderSubtle, cornerRadius = 22.dp, contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("[$originTag] ${log.contactName} (${log.phoneNumber})", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                Spacer(modifier = Modifier.width(8.dp))
                                VisualStatusChip(label = st.label.uppercase(), color = badgeColor)
                            }
                            if (log.symbolLabel.isNotBlank()) {
                                Text("Symbol: ${log.symbolLabel}", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                            }
                            Text(log.message, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            if (log.providerMessageId.isNotBlank()) {
                                Text("Provider ID: ${log.providerMessageId}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            }
                            if (log.providerResponse.isNotBlank()) {
                                Text("Provider: ${log.providerResponse}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingConfirmSms?.let { (target, msg) ->
        AlertDialog(
            onDismissRequest = { pendingConfirmSms = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Confirm SMS Notification?", color = palette.textPrimary) },
            text = { Text("Send notification to ${target.name} (${target.fullPhoneNumber}) via configured HTTPS SMS gateway?", color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    pendingConfirmSms = null
                    onSendSms(target, msg, false)
                }) { Text("Send", color = palette.accentPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirmSms = null }) { Text("Cancel", color = WarmRose) }
            }
        )
    }
}
