package com.wordsonly.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wordsonly.core.AppTheme
import com.wordsonly.core.GameSettings
import com.wordsonly.core.Language

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: GameSettings,
    strings: AppStrings,
    onBack: () -> Unit,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                title = { Text(strings.settingsTitle, fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // UI Language
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.uiLanguage,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (lang in Language.entries) {
                        FilterChip(
                            selected = settings.uiLanguage == lang,
                            onClick = { onUpdateSettings { it.copy(uiLanguage = lang) } },
                            label = { Text(strings.languageName(lang)) }
                        )
                    }
                }
            }

            // Default puzzle language
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.puzzleLanguage,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (lang in Language.entries) {
                        FilterChip(
                            selected = settings.puzzleLanguage == lang,
                            onClick = { onUpdateSettings { it.copy(puzzleLanguage = lang) } },
                            label = { Text(strings.languageName(lang)) }
                        )
                    }
                }
            }

            // Color Theme
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.theme,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (theme in AppTheme.entries) {
                        FilterChip(
                            selected = settings.theme == theme,
                            onClick = { onUpdateSettings { it.copy(theme = theme) } },
                            label = { Text(strings.themeName(theme)) }
                        )
                    }
                }
            }

            HorizontalDivider()

            SettingToggleRow(
                label = strings.showTimer,
                checked = settings.showTimer,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(showTimer = checked) } }
            )
            SettingToggleRow(
                label = strings.colorfulHighlights,
                checked = settings.colorfulHighlights,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(colorfulHighlights = checked) } }
            )
            SettingToggleRow(
                label = strings.hapticFeedback,
                checked = settings.hapticFeedback,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(hapticFeedback = checked) } }
            )
            SettingToggleRow(
                label = strings.keepScreenOn,
                checked = settings.keepScreenOn,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(keepScreenOn = checked) } }
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
