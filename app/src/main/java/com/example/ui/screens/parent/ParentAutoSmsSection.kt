package com.example.ui.screens.parent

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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.SymbolSmsMessageBuilder
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import kotlin.math.roundToInt

@Composable
fun ParentAutoSmsRulesTab(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onToggleContactAutoSms: (EmergencyContactEntity, Boolean) -> Unit,
    onToggleCategoryAutoSms: (String, Boolean) -> Unit,
    onToggleSymbolAutoSms: (ConfigurableSmsSymbol, Boolean) -> Unit,
    onUpdateSymbolCustomMessage: (ConfigurableSmsSymbol, String) -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }
    var editingSymbol by remember { mutableStateOf<ConfigurableSmsSymbol?>(null) }
    var draftCustomMsg by remember { mutableStateOf("") }

    val allSymbols = remember(uiState.customVocab, uiState.myWorldCards) {
        uiState.configurableSmsSymbols()
    }
    val filteredSymbols = remember(allSymbols, searchQuery, selectedCategoryFilter) {
        allSymbols.filter { sym ->
            val matchesCat = selectedCategoryFilter == "ALL" || sym.categoryKey == selectedCategoryFilter
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                sym.label.contains(q, ignoreCase = true) ||
                sym.spokenEn.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_auto_sms_rules_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = RoyalViolet,
                cornerRadius = 24.dp,
                isHighlighted = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Symbol-Triggered Automatic SMS",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = "When active, tapping an enabled symbol in Child Mode speaks immediately AND sends an automatic SMS via your configured HTTPS SMS gateway.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )

                    if (settings.smsBackendUrl.isBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SunnyAmber.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = SunnyAmber, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Configure your HTTPS SMS gateway URL in the 'Send & Gateway' tab to dispatch real carrier SMS.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }

                    SettingsToggleRow(
                        title = "Enable Automatic SMS on Symbol Tap",
                        subtitle = "Dispatches SMS for enabled symbols without interrupting speech",
                        checked = settings.autoSmsOnSymbolTapEnabled,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(autoSmsOnSymbolTapEnabled = it) } }
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Duplicate-Tap Cooldown", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("${settings.autoSmsCooldownSeconds} seconds", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    }
                    Slider(
                        value = settings.autoSmsCooldownSeconds.toFloat(),
                        onValueChange = { v ->
                            onUpdateSettings { s -> s.copy(autoSmsCooldownSeconds = v.roundToInt().coerceIn(5, 300)) }
                        },
                        valueRange = 5f..180f
                    )
                    Text(
                        text = "Prevents accidental repeated taps on the same symbol from sending duplicate SMS within ${settings.autoSmsCooldownSeconds}s.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Recipient Selection (Verified contacts only)
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = EmeraldBright,
                accentEnd = ElectricBlue,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("RECIPIENT CONTACTS (${uiState.autoSmsRecipients.size} active)", style = MaterialTheme.typography.labelMedium, color = EmeraldBright)
                    if (uiState.emergencyContacts.isEmpty()) {
                        Text(
                            text = "No contacts added yet. Add and verify phone numbers in Emergency Contacts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    } else {
                        uiState.emergencyContacts.forEach { contact ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(contact.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        if (contact.verified) {
                                            Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = EmeraldBright, modifier = Modifier.size(15.dp))
                                        } else {
                                            Text("Verify in Contacts", style = MaterialTheme.typography.labelSmall, color = WarmRose)
                                        }
                                    }
                                    Text(contact.fullPhoneNumber, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                                Switch(
                                    checked = contact.verified && contact.receiveAutoSms,
                                    enabled = contact.verified,
                                    onCheckedChange = { checked -> onToggleContactAutoSms(contact, checked) },
                                    modifier = Modifier.testTag("contact_autosms_switch_${contact.id}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Toggles
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = RadiantPink,
                accentEnd = SunnyAmber,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("CATEGORY AUTO-SMS TOGGLES", style = MaterialTheme.typography.labelMedium, color = RadiantPink)
                    Text(
                        text = "Turn off an entire category to pause automatic SMS for all symbols inside it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    SymbolSmsMessageBuilder.allSmsCategories.forEach { cat ->
                        val catEnabled = uiState.isCategoryAutoSmsEnabled(cat.key)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = catEnabled,
                                onCheckedChange = { onToggleCategoryAutoSms(cat.key, it) },
                                modifier = Modifier.testTag("category_autosms_switch_${cat.key.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Symbol Filter & Search
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "INDIVIDUAL SYMBOL RULES & CUSTOM MESSAGES",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary
                )
                TalkMateTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search symbols (e.g., hungry, water, hurt, happy)",
                    testTag = "symbol_sms_search_input"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val selected = selectedCategoryFilter == "ALL"
                        Surface(
                            onClick = { selectedCategoryFilter = "ALL" },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                            border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.borderSubtle)
                        ) {
                            Text("All", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                    items(SymbolSmsMessageBuilder.allSmsCategories) { cat ->
                        val selected = selectedCategoryFilter == cat.key
                        Surface(
                            onClick = { selectedCategoryFilter = cat.key },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) palette.accentPrimary.copy(alpha = 0.24f) else palette.surfaceCard,
                            border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.borderSubtle)
                        ) {
                            Text(cat.title, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                }
            }
        }

        items(filteredSymbols, key = { it.symbolId }) { sym ->
            val categoryEnabled = uiState.isCategoryAutoSmsEnabled(sym.categoryKey)
            val symbolEnabled = uiState.isSymbolIndividuallyEnabled(sym.symbolId)
            val previewMessage = uiState.resolvedSymbolSmsMessage(sym.symbolId, sym.label, sym.spokenEn)
            val hasCustom = uiState.symbolSmsRuleFor(sym.symbolId)?.customMessage?.isNotBlank() == true

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = if (symbolEnabled && categoryEnabled) ElectricCyan else palette.borderSubtle,
                accentEnd = RoyalViolet,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sym.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text(
                                text = if (categoryEnabled) sym.categoryTitle else "${sym.categoryTitle} (Category paused)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (categoryEnabled) palette.accentPrimary else SunnyAmber
                            )
                        }
                        IconButton(
                            onClick = {
                                editingSymbol = sym
                                draftCustomMsg = uiState.symbolSmsRuleFor(sym.symbolId)?.customMessage.orEmpty()
                            },
                            modifier = Modifier.testTag("edit_symbol_sms_${sym.symbolId}")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit custom message", tint = palette.accentPrimary)
                        }
                        Switch(
                            checked = symbolEnabled,
                            onCheckedChange = { onToggleSymbolAutoSms(sym, it) },
                            modifier = Modifier.testTag("symbol_autosms_switch_${sym.symbolId}")
                        )
                    }
                    Text(
                        text = if (hasCustom) "Custom SMS: \"$previewMessage\"" else "Auto SMS: \"$previewMessage\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }

    editingSymbol?.let { sym ->
        AlertDialog(
            onDismissRequest = { editingSymbol = null },
            containerColor = palette.surfaceDialog,
            title = { Text("Custom SMS for ${sym.label}", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Leave blank to use the smart default message. Use {childName} to insert ${uiState.profile.name} automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    TalkMateTextField(
                        value = draftCustomMsg,
                        onValueChange = { draftCustomMsg = it },
                        label = "Custom SMS text (e.g., {childName} needs water now)",
                        singleLine = false,
                        testTag = "symbol_custom_sms_input"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateSymbolCustomMessage(sym, draftCustomMsg)
                        editingSymbol = null
                    },
                    modifier = Modifier.testTag("save_symbol_custom_sms_button")
                ) { Text("Save", color = palette.accentPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { editingSymbol = null }) {
                    Text("Cancel", color = WarmRose)
                }
            }
        )
    }
}
