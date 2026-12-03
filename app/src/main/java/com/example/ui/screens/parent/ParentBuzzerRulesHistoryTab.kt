package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.DefaultSymbolLedMapper
import com.example.bluetooth.HardwareLedColor
import com.example.data.local.ParentSettingsEntity
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.SymbolSmsMessageBuilder
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTalkMatePalette
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.TalkMateUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentBuzzerRulesHistoryTab(
    uiState: TalkMateUiState,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onToggleCategoryBuzzer: (String, Boolean) -> Unit,
    onToggleSymbolBuzzer: (ConfigurableSmsSymbol, Boolean) -> Unit,
    onUpdateSymbolPattern: (ConfigurableSmsSymbol, String) -> Unit,
    onUpdateSymbolLedOverride: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onUpdateSymbolBuzzerMode: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onUpdateSymbolTargetDevice: (ConfigurableSmsSymbol, String) -> Unit = { _, _ -> },
    onClearBuzzerHistory: () -> Unit
) {
    val palette = LocalTalkMatePalette.current
    val settings = uiState.settings
    var searchQuery by remember { mutableStateOf("") }

    val allSymbols = remember(uiState.customVocab, uiState.myWorldCards) {
        uiState.configurableSmsSymbols()
    }
    val filteredSymbols = remember(allSymbols, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allSymbols
        else allSymbols.filter {
            it.label.contains(q, ignoreCase = true) ||
                it.categoryTitle.contains(q, ignoreCase = true)
        }
    }

    val targetCandidates = remember(uiState.buzzerConnectionState.deviceAddress, uiState.savedExternalDevices) {
        buildList {
            add("")
            val connectedAddr = uiState.buzzerConnectionState.deviceAddress.trim()
            if (connectedAddr.isNotBlank()) add(connectedAddr)
            uiState.savedExternalDevices.forEach { dev ->
                if (dev.address.isNotBlank() && none { it.equals(dev.address, ignoreCase = true) }) {
                    add(dev.address)
                }
            }
        }
    }

    val timeFormat = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_buzzer_rules_history"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = ElectricCyan,
                accentEnd = SoftViolet,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Alert for All Symbols",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (settings.buzzerAllSymbolsEnabled) {
                                    "Active for all built-in & custom symbols. Turn OFF to pick specific categories or symbols."
                                } else {
                                    "Custom filter active — only enabled categories and symbols trigger the buzzer."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.buzzerAllSymbolsEnabled,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(buzzerAllSymbolsEnabled = checked) }
                            },
                            modifier = Modifier.testTag("buzzer_all_symbols_switch")
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SoftViolet,
                accentEnd = RadiantPink,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = SoftViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Category Buzzer Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    SymbolSmsMessageBuilder.allSmsCategories.forEachIndexed { idx, cat ->
                        val catEnabled = uiState.isCategoryBuzzerEnabled(cat.key)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = if (settings.buzzerAllSymbolsEnabled) true else catEnabled,
                                onCheckedChange = { enabled ->
                                    onToggleCategoryBuzzer(cat.key, enabled)
                                },
                                modifier = Modifier.testTag("buzzer_cat_switch_${cat.key.lowercase()}")
                            )
                        }
                        if (idx < SymbolSmsMessageBuilder.allSmsCategories.lastIndex) {
                            HorizontalDivider(color = palette.borderSubtle.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = SunnyAmber,
                accentEnd = ElectricCyan,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Symbol Rules & LEDs",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Tap pills to customize each symbol's LED, buzzer mode, pattern, or target.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        label = { Text("Search symbols or categories") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buzzer_symbol_search")
                    )
                }
            }
        }

        items(filteredSymbols, key = { it.symbolId }) { symbol ->
            val rule = uiState.symbolBuzzerRuleFor(symbol.symbolId)
            val overrideKey = rule?.patternOverride.orEmpty()
            val patternLabel = if (overrideKey.isBlank()) {
                "Default (${BuzzerAlertPattern.fromKey(settings.buzzerDefaultPattern).label})"
            } else {
                BuzzerAlertPattern.fromKey(overrideKey).label
            }
            val ledOverrideKey = rule?.ledOverride.orEmpty()
            val effectiveLed = if (ledOverrideKey.isBlank()) {
                DefaultSymbolLedMapper.defaultLedFor(symbol.symbolId, symbol.categoryKey)
            } else {
                HardwareLedColor.fromKey(ledOverrideKey)
            }
            val ledLabel = if (ledOverrideKey.isBlank()) "Auto (${effectiveLed.label})" else effectiveLed.label
            val ledTint = ledDisplayColor(effectiveLed)
            val buzzerMode = rule?.buzzerMode?.ifBlank { "AUTO" } ?: "AUTO"

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surfaceCard,
                border = BorderStroke(1.dp, palette.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = symbol.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = symbol.categoryTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = {
                                    val ledKeys = listOf("", "YELLOW", "GREEN", "BLUE", "RED", "ALL", "NONE")
                                    val idx = ledKeys.indexOf(ledOverrideKey).coerceAtLeast(0)
                                    onUpdateSymbolLedOverride(symbol, ledKeys[(idx + 1) % ledKeys.size])
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = ledTint.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ledTint.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("buzzer_symbol_led_${symbol.symbolId}")
                            ) {
                                Text(
                                    text = "LED: $ledLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                onClick = {
                                    val modes = listOf("AUTO", "ON", "OFF")
                                    val idx = modes.indexOf(buzzerMode).coerceAtLeast(0)
                                    onUpdateSymbolBuzzerMode(symbol, modes[(idx + 1) % modes.size])
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("buzzer_symbol_mode_${symbol.symbolId}")
                            ) {
                                Text(
                                    text = "Buzzer: $buzzerMode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        val targetAddr = rule?.targetDeviceAddress.orEmpty().trim()
                        val targetLabel = if (targetAddr.isBlank()) {
                            "Default"
                        } else {
                            uiState.savedExternalDevices.firstOrNull { it.address.equals(targetAddr, ignoreCase = true) }?.name
                                ?: uiState.buzzerConnectionState.deviceName.takeIf {
                                    uiState.buzzerConnectionState.deviceAddress.equals(targetAddr, ignoreCase = true) && it.isNotBlank()
                                }
                                ?: targetAddr.takeLast(8)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = {
                                    val keys = listOf("") + BuzzerAlertPattern.entries.map { it.key }
                                    val currentIdx = keys.indexOf(overrideKey).coerceAtLeast(0)
                                    val nextKey = keys[(currentIdx + 1) % keys.size]
                                    onUpdateSymbolPattern(symbol, nextKey)
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, palette.borderSubtle),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Pattern: $patternLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                onClick = {
                                    val idx = targetCandidates.indexOfFirst { it.equals(targetAddr, ignoreCase = true) }.coerceAtLeast(0)
                                    val nextAddr = targetCandidates[(idx + 1) % targetCandidates.size]
                                    onUpdateSymbolTargetDevice(symbol, nextAddr)
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("buzzer_symbol_target_${symbol.symbolId}")
                            ) {
                                Text(
                                    text = "Target: $targetLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = if (settings.buzzerAllSymbolsEnabled) true else (rule?.enabled ?: true),
                        onCheckedChange = { enabled -> onToggleSymbolBuzzer(symbol, enabled) },
                        modifier = Modifier.testTag("buzzer_symbol_switch_${symbol.symbolId}")
                    )
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentStart = RadiantPink,
                accentEnd = ElectricCyan,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = RadiantPink,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Alert History (${uiState.buzzerAlertLogs.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.buzzerAlertLogs.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onClearBuzzerHistory,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("buzzer_clear_history_button")
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear")
                            }
                        }
                    }

                    if (uiState.buzzerAlertLogs.isEmpty()) {
                        Text(
                            text = "No buzzer alert events recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    } else {
                        uiState.buzzerAlertLogs.take(30).forEach { log ->
                            val (badgeColor, icon) = when (log.status) {
                                "TRIGGERED" -> EmeraldBright to Icons.Rounded.CheckCircle
                                "TEST_TRIGGERED" -> ElectricCyan to Icons.Rounded.NotificationsActive
                                "QUIET_HOURS" -> SunnyAmber to Icons.Rounded.NotificationsOff
                                "SKIPPED_DISCONNECTED" -> palette.textSecondary to Icons.Rounded.NotificationsOff
                                else -> WarmRose to Icons.Rounded.ErrorOutline
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surfaceCardElevated,
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = badgeColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${log.symbolLabel} • ${log.status}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "${log.pattern}${if (log.deviceName.isNotBlank()) " • ${log.deviceName}" else ""} • ${timeFormat.format(Date(log.createdAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                        if (log.detail.isNotBlank()) {
                                            Text(
                                                text = log.detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
