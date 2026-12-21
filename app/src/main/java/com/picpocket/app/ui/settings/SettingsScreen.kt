package com.picpocket.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picpocket.app.BuildConfig
import com.picpocket.app.data.local.StudioPreferencesState
import com.picpocket.app.domain.SelfieTimerOption
import com.picpocket.app.ui.theme.AlabasterInk
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.ElevatedControl
import com.picpocket.app.ui.theme.MutedSteel
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.SpaceGroteskFontFamily
import com.picpocket.app.ui.theme.SubtleHairline

@Composable
fun SettingsScreen(
    preferences: StudioPreferencesState,
    onToggleAutoPilot: () -> Unit,
    onToggleAutoCapture: () -> Unit,
    onToggleGrid: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleLevelChimes: () -> Unit,
    onCycleTimer: () -> Unit,
    onToggleCloudConsent: () -> Unit,
    onOpenRoadmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPrivacyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = AlabasterInk
        )

        SectionTitle("SHOOTING")
        SettingToggleRow(
            label = "Auto-Pilot",
            description = "Auto-tune zoom & exposure",
            checked = preferences.autoPilotEnabled,
            onToggle = onToggleAutoPilot
        )
        SettingToggleRow(
            label = "Auto-Capture",
            description = "Capture automatically on green lock",
            checked = preferences.autoCaptureEnabled,
            onToggle = onToggleAutoCapture
        )
        SettingToggleRow(
            label = "Grid Overlay",
            description = "Rule-of-thirds guide lines",
            checked = preferences.gridOverlayEnabled,
            onToggle = onToggleGrid
        )
        SettingToggleRow(
            label = "Voice Coach",
            description = "Spoken coaching cues",
            checked = preferences.voiceCoachEnabled,
            onToggle = onToggleVoice
        )
        SettingToggleRow(
            label = "Level Chimes",
            description = "Audio leveling tones",
            checked = preferences.levelChimesEnabled,
            onToggle = onToggleLevelChimes
        )

        SectionTitle("TIMER")
        SettingRow(
            label = "Selfie Timer",
            trailing = {
                Text(
                    text = SelfieTimerOption.fromSeconds(preferences.timerSeconds).label,
                    color = MutedSteel,
                    fontSize = 14.sp
                )
            },
            onClick = onCycleTimer
        )

        SectionTitle("ROADMAP")
        SettingRow(
            label = "Roadmap",
            description = "Vote for upcoming photo agents",
            trailing = {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MutedSteel
                )
            },
            onClick = onOpenRoadmap
        )

        SectionTitle("PRIVACY & DATA")
        SettingToggleRow(
            label = "Cloud AI (opt-in)",
            description = "Only send photos to Firebase AI when you choose an AI feature",
            checked = preferences.cloudConsentAcknowledged,
            onToggle = onToggleCloudConsent
        )

        SectionTitle("ABOUT")
        SettingRow(
            label = "Version",
            trailing = {
                Text(text = BuildConfig.VERSION_NAME, color = MutedSteel, fontSize = 14.sp)
            }
        )
        SettingRow(
            label = "Security & Privacy",
            trailing = {
                Text(text = "›", color = MutedSteel, fontSize = 18.sp)
            },
            onClick = { showPrivacyDialog = true }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Security & Privacy") },
            text = {
                Text(
                    "Photos stay on your device. Images are only sent to Google Firebase AI " +
                        "when you explicitly opt in via Cloud AI and choose an AI feature. " +
                        "You can turn Cloud AI off anytime in Settings."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Got it", color = ElectricLime)
                }
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
        color = ElectricLime,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )
}

@Composable
private fun SettingToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    SettingRow(
        label = label,
        description = description,
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Obsidian,
                    checkedTrackColor = ElectricLime,
                    uncheckedThumbColor = MutedSteel,
                    uncheckedTrackColor = ElevatedControl
                )
            )
        }
    )
}

@Composable
private fun SettingRow(
    label: String,
    description: String? = null,
    trailing: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(clickModifier)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = AlabasterInk
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSteel,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
        trailing()
    }
    HorizontalDivider(color = SubtleHairline)
}
