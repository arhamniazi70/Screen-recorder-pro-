package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AudioSourceOption
import com.example.model.RecordingEntity
import com.example.service.RecordingStatus
import com.example.ui.components.FloatingControlsOverlay
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.RecordingRed
import com.example.ui.theme.RecordingRedGlow
import com.example.ui.viewmodel.RecorderViewModel
import com.example.util.FormatUtils
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RecorderViewModel,
    onNavigateToRecordings: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onPlayVideo: (Long) -> Unit,
    onLaunchMediaProjection: () -> Unit
) {
    val context = LocalContext.current
    val recordingStatus by viewModel.recordingStatus.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val storageInfo by viewModel.storageInfo.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalRecordingsCount.collectAsStateWithLifecycle()
    val totalSize by viewModel.totalRecordingsSize.collectAsStateWithLifecycle()
    val recentRecordings by viewModel.recentRecordings.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val showPermissionDialog by viewModel.showPermissionDialog.collectAsStateWithLifecycle()
    val showFloatingControls by viewModel.showFloatingControls.collectAsStateWithLifecycle()

    val isRecording = recordingStatus is RecordingStatus.Recording
    val isPaused = recordingStatus is RecordingStatus.Paused
    val isCountdown = recordingStatus is RecordingStatus.Countdown

    // Pulsing animation for the recording ring
    val pulseScale = remember { Animatable(1f) }
    LaunchedEffect(isRecording) {
        if (isRecording) {
            pulseScale.animateTo(
                targetValue = 1.18f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            pulseScale.snapTo(1f)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape),
                            color = Color(0xFF0F172A)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "Logo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Screen Recorder",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = RecordingRed
                        ) {
                            Text(
                                text = "PRO",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                actions = {
                    // Status Badge Pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isRecording -> RecordingRed.copy(alpha = 0.18f)
                            isPaused -> Color(0xFFF59E0B).copy(alpha = 0.18f)
                            else -> EmeraldGreen.copy(alpha = 0.15f)
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            when {
                                isRecording -> RecordingRed
                                isPaused -> Color(0xFFF59E0B)
                                else -> EmeraldGreen
                            }
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        when {
                                            isRecording -> RecordingRed
                                            isPaused -> Color(0xFFF59E0B)
                                            else -> EmeraldGreen
                                        },
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isRecording -> "Recording"
                                    isPaused -> "Paused"
                                    else -> "Ready"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    isRecording -> RecordingRed
                                    isPaused -> Color(0xFFF59E0B)
                                    else -> EmeraldGreen
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_screen_scroll"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Central Record Action Card
                item {
                    RecordHeroCard(
                        recordingStatus = recordingStatus,
                        isRecording = isRecording,
                        isPaused = isPaused,
                        pulseScale = pulseScale.value,
                        onStart = {
                            viewModel.onStartRecordingRequested(onLaunchMediaProjection)
                        },
                        onPause = { viewModel.pauseRecording() },
                        onResume = { viewModel.resumeRecording() },
                        onStop = { viewModel.stopRecording() }
                    )
                }

                // 2. Quick Recording Specs Strip
                item {
                    QuickSpecsStrip(
                        settings = settings,
                        onSettingsClick = onNavigateToSettings
                    )
                }

                // 3. Storage & Analytics Card
                item {
                    StorageInfoCard(
                        storageInfo = storageInfo,
                        totalCount = totalCount,
                        totalSize = totalSize ?: 0L,
                        onStorageClick = onNavigateToSettings
                    )
                }

                // 4. Recent Recordings Header & List
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Recordings",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        TextButton(
                            onClick = onNavigateToRecordings,
                            modifier = Modifier.testTag("view_all_recordings_button")
                        ) {
                            Text(
                                text = "View All ($totalCount)",
                                color = CyanAccent,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                if (recentRecordings.isEmpty()) {
                    item {
                        GlassmorphicCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No recordings yet",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap the big red button above to start your first capture",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        }
                    }
                } else {
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            items(recentRecordings, key = { it.id }) { recording ->
                                RecentRecordingItemCard(
                                    recording = recording,
                                    onPlay = { onPlayVideo(recording.id) }
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }

            // Countdown Overlay
            if (isCountdown) {
                val countdownStatus = recordingStatus as RecordingStatus.Countdown
                CountdownOverlay(
                    secondsRemaining = countdownStatus.secondsRemaining,
                    onCancel = { viewModel.cancelCountdown() }
                )
            }

            // In-App Floating Recording Controls
            if (showFloatingControls && (isRecording || isPaused)) {
                FloatingControlsOverlay(
                    recordingStatus = recordingStatus,
                    onPause = { viewModel.pauseRecording() },
                    onResume = { viewModel.resumeRecording() },
                    onStop = { viewModel.stopRecording() },
                    onClose = { viewModel.toggleFloatingControls() }
                )
            }

            // Error Dialog
            errorMessage?.let { error ->
                AlertDialog(
                    onDismissRequest = { viewModel.dismissError() },
                    icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = RecordingRed) },
                    title = { Text("Recording Notice") },
                    text = { Text(error) },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.dismissError() },
                            colors = ButtonDefaults.buttonColors(containerColor = RecordingRed)
                        ) {
                            Text("OK")
                        }
                    }
                )
            }

            // Permission Dialog Explanation
            if (showPermissionDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.showPermissionExplanation(false) },
                    icon = { Icon(Icons.Default.Videocam, contentDescription = null, tint = CyanAccent) },
                    title = { Text("Permissions Required") },
                    text = {
                        Text("Screen Recorder Pro requires Screen Capture and Microphone permissions to record crisp video with clear commentary.")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.showPermissionExplanation(false)
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Open App Settings")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.showPermissionExplanation(false) }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun RecordHeroCard(
    recordingStatus: RecordingStatus,
    isRecording: Boolean,
    isPaused: Boolean,
    pulseScale: Float,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    val durationMs = when (recordingStatus) {
        is RecordingStatus.Recording -> recordingStatus.durationMs
        is RecordingStatus.Paused -> recordingStatus.durationMs
        else -> 0L
    }

    GlassmorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("record_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Timer Display
            Text(
                text = if (isRecording || isPaused) FormatUtils.formatDurationWithMillis(durationMs) else "00:00:00",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = if (isRecording) RecordingRed else MaterialTheme.colorScheme.onBackground,
                letterSpacing = 1.sp
            )

            Text(
                text = when {
                    isRecording -> "● Recording In Progress"
                    isPaused -> "❚❚ Recording Paused"
                    else -> "Tap below to start screen capture"
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = when {
                        isRecording -> RecordingRed
                        isPaused -> Color(0xFFF59E0B)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main Recording Action Hub
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isRecording || isPaused) {
                    // Pause / Resume Side Button
                    Surface(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable { if (isRecording) onPause() else onResume() }
                            .testTag("hero_pause_resume_button"),
                        shape = CircleShape,
                        color = Color(0xFF1E293B),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF334155))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isRecording) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isRecording) "Pause" else "Resume",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    // Large Stop Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(96.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .scale(pulseScale)
                                .border(3.dp, RecordingRedGlow, CircleShape)
                        )
                        Surface(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .clickable { onStop() }
                                .shadow(12.dp, CircleShape)
                                .testTag("hero_stop_recording_button"),
                            shape = CircleShape,
                            color = RecordingRed
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Surface(
                                    modifier = Modifier.size(28.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White
                                ) {}
                            }
                        }
                    }
                } else {
                    // Ready to Record Big Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(108.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(
                                    2.5.dp,
                                    Brush.sweepGradient(
                                        listOf(
                                            RecordingRed,
                                            CyanAccent,
                                            RecordingRed
                                        )
                                    ),
                                    CircleShape
                                ),
                            color = Color.Transparent,
                            shape = CircleShape
                        ) {}

                        Surface(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .clickable { onStart() }
                                .shadow(16.dp, CircleShape)
                                .testTag("start_recording_button"),
                            shape = CircleShape,
                            color = RecordingRed
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.FiberManualRecord,
                                    contentDescription = "Start Recording",
                                    tint = Color.White,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isRecording || isPaused) "Tap Red Square to Finish & Save" else "START RECORDING",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isRecording) RecordingRed else CyanAccent,
                    letterSpacing = 1.sp
                )
            )
        }
    }
}

@Composable
fun QuickSpecsStrip(
    settings: com.example.model.RecordingSettings,
    onSettingsClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSettingsClick() }
            .testTag("quick_specs_strip"),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Quality Spec
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.HighQuality,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = settings.videoQuality.label.split(" ")[0],
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))

            // FPS Spec
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${settings.fps} FPS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))

            // Audio Spec
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (settings.audioSource == AudioSourceOption.NO_AUDIO) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = null,
                    tint = if (settings.audioSource == AudioSourceOption.NO_AUDIO) Color(0xFF94A3B8) else EmeraldGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = settings.audioSource.label.split(" ")[0],
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))

            // Countdown Spec
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (settings.countdownSeconds == 0) "No Delay" else "${settings.countdownSeconds}s",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun StorageInfoCard(
    storageInfo: com.example.util.StorageUtils.StorageInfo,
    totalCount: Int,
    totalSize: Long,
    onStorageClick: () -> Unit
) {
    GlassmorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onStorageClick() }
            .testTag("storage_info_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SdStorage,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Device Storage",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Text(
                    text = "${FormatUtils.formatFileSize(storageInfo.freeBytes)} Free",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = EmeraldGreen,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Storage Bar
            LinearProgressIndicator(
                progress = { (1f - storageInfo.freePercentage).coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (storageInfo.freePercentage < 0.15f) RecordingRed else EmeraldGreen,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "≈ ${storageInfo.estimatedRecordingMinutes} mins recordable",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Text(
                    text = "$totalCount Saved • ${FormatUtils.formatFileSize(totalSize)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
fun RecentRecordingItemCard(
    recording: RecordingEntity,
    onPlay: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onPlay() }
            .testTag("recent_recording_${recording.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Thumbnail container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                if (recording.thumbnailPath != null && File(recording.thumbnailPath).exists()) {
                    AsyncImage(
                        model = File(recording.thumbnailPath),
                        contentDescription = "Video Thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = null,
                        tint = Color(0xFF334155),
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Play Button Overlay
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = Color(0xCC000000)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Duration Pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xDD000000)
                ) {
                    Text(
                        text = FormatUtils.formatDuration(recording.durationMs),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = recording.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = FormatUtils.formatShortDate(recording.createdAt),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = FormatUtils.formatFileSize(recording.fileSizeBytes),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = CyanAccent
                )
            }
        }
    }
}
