package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AudioSourceOption
import com.example.model.ScreenOrientationOption
import com.example.model.ThemeMode
import com.example.model.VideoQuality
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.RecordingRed
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val cacheSize by viewModel.cacheSize.collectAsStateWithLifecycle()

    val showPrivacyDialog by viewModel.showPrivacyDialog.collectAsStateWithLifecycle()
    val showHelpDialog by viewModel.showHelpDialog.collectAsStateWithLifecycle()
    val showAboutDialog by viewModel.showAboutDialog.collectAsStateWithLifecycle()

    var showQualityDialog by remember { mutableStateOf(false) }
    var showFpsDialog by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var showOrientationDialog by remember { mutableStateOf(false) }
    var showCountdownDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Recording Settings",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("settings_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECTION 1: VIDEO SETTINGS
            item {
                SettingsSectionHeader(title = "VIDEO CONFIGURATION")
            }

            item {
                GlassmorphicCard {
                    Column {
                        // Video Quality Setting
                        SettingClickableRow(
                            icon = Icons.Default.HighQuality,
                            iconColor = CyanAccent,
                            title = "Video Quality",
                            subtitle = settings.videoQuality.label,
                            onClick = { showQualityDialog = true },
                            tag = "setting_quality"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // FPS Setting
                        SettingClickableRow(
                            icon = Icons.Default.Speed,
                            iconColor = CyanAccent,
                            title = "Frame Rate (FPS)",
                            subtitle = "${settings.fps} FPS",
                            onClick = { showFpsDialog = true },
                            tag = "setting_fps"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Orientation Setting
                        SettingClickableRow(
                            icon = Icons.Default.ScreenRotation,
                            iconColor = CyanAccent,
                            title = "Screen Orientation",
                            subtitle = settings.orientation.label,
                            onClick = { showOrientationDialog = true },
                            tag = "setting_orientation"
                        )
                    }
                }
            }

            // SECTION 2: AUDIO SETTINGS
            item {
                SettingsSectionHeader(title = "AUDIO & CONTROLS")
            }

            item {
                GlassmorphicCard {
                    Column {
                        // Audio Source Setting
                        SettingClickableRow(
                            icon = Icons.Default.Mic,
                            iconColor = EmeraldGreen,
                            title = "Audio Source",
                            subtitle = settings.audioSource.label,
                            onClick = { showAudioDialog = true },
                            tag = "setting_audio"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Countdown Timer Setting
                        SettingClickableRow(
                            icon = Icons.Default.Timer,
                            iconColor = EmeraldGreen,
                            title = "Countdown Before Start",
                            subtitle = if (settings.countdownSeconds == 0) "Disabled (0s)" else "${settings.countdownSeconds} Seconds",
                            onClick = { showCountdownDialog = true },
                            tag = "setting_countdown"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Floating Controls Switch
                        SettingSwitchRow(
                            icon = Icons.Default.PictureInPicture,
                            iconColor = EmeraldGreen,
                            title = "Floating Controls Bar",
                            subtitle = "Show handy draggable control overlay during recording",
                            checked = settings.floatingControlsEnabled,
                            onCheckedChange = { viewModel.updateFloatingControls(it) },
                            tag = "setting_floating_switch"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Touch Indicators Switch
                        SettingSwitchRow(
                            icon = Icons.Default.Gesture,
                            iconColor = EmeraldGreen,
                            title = "Show Touches / Taps",
                            subtitle = "Show visual touch indicator feedback",
                            checked = settings.showTouchIndicators,
                            onCheckedChange = { viewModel.updateTouchIndicators(it) },
                            tag = "setting_touches_switch"
                        )
                    }
                }
            }

            // SECTION 3: STORAGE & SYSTEM
            item {
                SettingsSectionHeader(title = "STORAGE & PREFERENCES")
            }

            item {
                GlassmorphicCard {
                    Column {
                        // Auto Save Setting
                        SettingSwitchRow(
                            icon = Icons.Default.Save,
                            iconColor = Color(0xFFF59E0B),
                            title = "Auto Save Recordings",
                            subtitle = "Automatically save and index videos when stopped",
                            checked = settings.autoSave,
                            onCheckedChange = { viewModel.updateAutoSave(it) },
                            tag = "setting_autosave_switch"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Save Location Info
                        SettingClickableRow(
                            icon = Icons.Default.Folder,
                            iconColor = Color(0xFFF59E0B),
                            title = "Save Folder",
                            subtitle = settings.saveLocation,
                            onClick = {
                                Toast.makeText(context, "Saved to ${settings.saveLocation}", Toast.LENGTH_SHORT).show()
                            },
                            tag = "setting_folder"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Notifications Setting
                        SettingSwitchRow(
                            icon = Icons.Default.Notifications,
                            iconColor = Color(0xFFF59E0B),
                            title = "Notification Controls",
                            subtitle = "Show persistent pause/stop buttons in status bar",
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { viewModel.updateNotifications(it) },
                            tag = "setting_notifications_switch"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Theme Mode Setting
                        SettingClickableRow(
                            icon = Icons.Default.DarkMode,
                            iconColor = Color(0xFFF59E0B),
                            title = "App Theme",
                            subtitle = settings.themeMode.label,
                            onClick = { showThemeDialog = true },
                            tag = "setting_theme"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Clear Thumbnail Cache
                        SettingClickableRow(
                            icon = Icons.Default.CleaningServices,
                            iconColor = RecordingRed,
                            title = "Clear Thumbnail Cache",
                            subtitle = "Current cache: $cacheSize",
                            onClick = {
                                viewModel.clearThumbnailCache()
                                Toast.makeText(context, "Cache cleared successfully", Toast.LENGTH_SHORT).show()
                            },
                            tag = "setting_clear_cache"
                        )
                    }
                }
            }

            // SECTION 4: ABOUT & SUPPORT
            item {
                SettingsSectionHeader(title = "ABOUT & PRIVACY")
            }

            item {
                GlassmorphicCard {
                    Column {
                        // Privacy Policy
                        SettingClickableRow(
                            icon = Icons.Default.Security,
                            iconColor = CyanAccent,
                            title = "Privacy Policy",
                            subtitle = "100% on-device processing • Zero telemetry",
                            onClick = { viewModel.setPrivacyDialogVisible(true) },
                            tag = "setting_privacy"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // Help & Support
                        SettingClickableRow(
                            icon = Icons.Default.HelpOutline,
                            iconColor = CyanAccent,
                            title = "Help & FAQ",
                            subtitle = "Tips for crystal clear recordings & troubleshooting",
                            onClick = { viewModel.setHelpDialogVisible(true) },
                            tag = "setting_help"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        // About Screen Recorder Pro
                        SettingClickableRow(
                            icon = Icons.Default.Info,
                            iconColor = RecordingRed,
                            title = "About Screen Recorder Pro",
                            subtitle = "Version 1.0 Pro • Play Store Edition",
                            onClick = { viewModel.setAboutDialogVisible(true) },
                            tag = "setting_about"
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Dialog: Quality Selection
        if (showQualityDialog) {
            AlertDialog(
                onDismissRequest = { showQualityDialog = false },
                icon = { Icon(Icons.Default.HighQuality, contentDescription = null, tint = CyanAccent) },
                title = { Text("Select Video Quality") },
                text = {
                    Column {
                        VideoQuality.values().forEach { quality ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateQuality(quality)
                                        showQualityDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.videoQuality == quality,
                                    onClick = {
                                        viewModel.updateQuality(quality)
                                        showQualityDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = CyanAccent)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = quality.label,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${quality.width}x${quality.height} • ~${quality.bitrateKbps / 1000} Mbps",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showQualityDialog = false }) { Text("Done") }
                }
            )
        }

        // Dialog: FPS Selection
        if (showFpsDialog) {
            AlertDialog(
                onDismissRequest = { showFpsDialog = false },
                icon = { Icon(Icons.Default.Speed, contentDescription = null, tint = CyanAccent) },
                title = { Text("Select Frame Rate") },
                text = {
                    Column {
                        listOf(24, 30, 60).forEach { fps ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateFps(fps)
                                        showFpsDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.fps == fps,
                                    onClick = {
                                        viewModel.updateFps(fps)
                                        showFpsDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = CyanAccent)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (fps) {
                                        60 -> "60 FPS (Ultra Smooth & Gaming)"
                                        30 -> "30 FPS (Standard & Recommended)"
                                        else -> "24 FPS (Cinematic)"
                                    },
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showFpsDialog = false }) { Text("Done") }
                }
            )
        }

        // Dialog: Audio Selection
        if (showAudioDialog) {
            AlertDialog(
                onDismissRequest = { showAudioDialog = false },
                icon = { Icon(Icons.Default.Mic, contentDescription = null, tint = EmeraldGreen) },
                title = { Text("Select Audio Source") },
                text = {
                    Column {
                        AudioSourceOption.values().forEach { audio ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateAudioSource(audio)
                                        showAudioDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.audioSource == audio,
                                    onClick = {
                                        viewModel.updateAudioSource(audio)
                                        showAudioDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = EmeraldGreen)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = audio.label,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = audio.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAudioDialog = false }) { Text("Done") }
                }
            )
        }

        // Dialog: Orientation Selection
        if (showOrientationDialog) {
            AlertDialog(
                onDismissRequest = { showOrientationDialog = false },
                icon = { Icon(Icons.Default.ScreenRotation, contentDescription = null, tint = CyanAccent) },
                title = { Text("Screen Orientation") },
                text = {
                    Column {
                        ScreenOrientationOption.values().forEach { orient ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateOrientation(orient)
                                        showOrientationDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.orientation == orient,
                                    onClick = {
                                        viewModel.updateOrientation(orient)
                                        showOrientationDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = CyanAccent)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = orient.label,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showOrientationDialog = false }) { Text("Done") }
                }
            )
        }

        // Dialog: Countdown Selection
        if (showCountdownDialog) {
            AlertDialog(
                onDismissRequest = { showCountdownDialog = false },
                icon = { Icon(Icons.Default.Timer, contentDescription = null, tint = EmeraldGreen) },
                title = { Text("Countdown Timer") },
                text = {
                    Column {
                        listOf(0, 3, 5, 10).forEach { sec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateCountdown(sec)
                                        showCountdownDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.countdownSeconds == sec,
                                    onClick = {
                                        viewModel.updateCountdown(sec)
                                        showCountdownDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = EmeraldGreen)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (sec == 0) "No Countdown (Instant)" else "$sec Seconds",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showCountdownDialog = false }) { Text("Done") }
                }
            )
        }

        // Dialog: Theme Selection
        if (showThemeDialog) {
            AlertDialog(
                onDismissRequest = { showThemeDialog = false },
                icon = { Icon(Icons.Default.DarkMode, contentDescription = null, tint = Color(0xFFF59E0B)) },
                title = { Text("Choose Theme") },
                text = {
                    Column {
                        ThemeMode.values().forEach { mode ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateThemeMode(mode)
                                        showThemeDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.themeMode == mode,
                                    onClick = {
                                        viewModel.updateThemeMode(mode)
                                        showThemeDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFF59E0B))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = mode.label,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showThemeDialog = false }) { Text("Done") }
                }
            )
        }

        // Privacy Policy Dialog
        if (showPrivacyDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setPrivacyDialogVisible(false) },
                icon = { Icon(Icons.Default.Security, contentDescription = null, tint = CyanAccent) },
                title = { Text("Privacy Policy") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Screen Recorder Pro values your privacy above all else:",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("• 100% On-Device: All recordings and audio are encoded and saved entirely on your local device storage.")
                        Text("• No Cloud Uploads: Your videos are never transmitted or uploaded to external servers.")
                        Text("• Minimal Permissions: We only access microphone and screen capture when you explicitly press Record.")
                        Text("• Zero Tracking: No telemetry or ad tracking libraries are included.")
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.setPrivacyDialogVisible(false) }) { Text("Got It") }
                }
            )
        }

        // Help & FAQ Dialog
        if (showHelpDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setHelpDialogVisible(false) },
                icon = { Icon(Icons.Default.HelpOutline, contentDescription = null, tint = CyanAccent) },
                title = { Text("Help & FAQ") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Q: How do I pause a recording?", fontWeight = FontWeight.Bold)
                        Text("A: Tap the Pause button in the top status bar notification or in the in-app floating overlay.")
                        Text("Q: How can I change resolution?", fontWeight = FontWeight.Bold)
                        Text("A: Select Video Quality in Settings to toggle between 480p, 720p, 1080p, or 1440p.")
                        Text("Q: Where are my videos stored?", fontWeight = FontWeight.Bold)
                        Text("A: Under Movies/ScreenRecorderPro in your device's storage directory.")
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.setHelpDialogVisible(false) }) { Text("Close") }
                }
            )
        }

        // About Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setAboutDialogVisible(false) },
                icon = { Icon(Icons.Default.Info, contentDescription = null, tint = RecordingRed) },
                title = { Text("Screen Recorder Pro") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Version: 1.0.0 Pro Edition", fontWeight = FontWeight.Bold)
                        Text("A modern, high-performance screen recording suite built with Jetpack Compose & MediaProjection.")
                        Text("Features:")
                        Text("✔ Up to 1440p 60FPS Video Capture")
                        Text("✔ Microphone & Internal Audio Support")
                        Text("✔ Built-in Scrubbable Player with Speed Controls")
                        Text("✔ Floating Controls & Status Bar Actions")
                        Text("✔ Room Database Recording Library")
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.setAboutDialogVisible(false) }) { Text("Awesome") }
                }
            )
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
            color = CyanAccent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        ),
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp, top = 4.dp)
    )
}

@Composable
fun SettingClickableRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(10.dp),
            color = iconColor.copy(alpha = 0.15f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun SettingSwitchRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(10.dp),
            color = iconColor.copy(alpha = 0.15f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = iconColor
            )
        )
    }
}
