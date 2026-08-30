package com.example.model

enum class VideoQuality(val label: String, val width: Int, val height: Int, val bitrateKbps: Int) {
    SD_480P("480p (SD)", 854, 480, 2500),
    HD_720P("720p (HD)", 1280, 720, 6000),
    FHD_1080P("1080p (Full HD)", 1920, 1080, 12000),
    QHD_1440P("1440p (2K Ultra)", 2560, 1440, 18000)
}

enum class AudioSourceOption(val label: String, val description: String) {
    NO_AUDIO("No Audio", "Mute recording, capture video only"),
    MICROPHONE("Microphone", "Record external mic audio and voice"),
    DEVICE_AUDIO("Device Audio (Internal)", "Record system sounds where supported")
}

enum class ScreenOrientationOption(val label: String) {
    AUTO("Auto (Follow Screen)"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    DARK("Dark Theme"),
    LIGHT("Light Theme")
}

data class RecordingSettings(
    val videoQuality: VideoQuality = VideoQuality.FHD_1080P,
    val fps: Int = 60,
    val audioSource: AudioSourceOption = AudioSourceOption.MICROPHONE,
    val orientation: ScreenOrientationOption = ScreenOrientationOption.AUTO,
    val showTouchIndicators: Boolean = false,
    val countdownSeconds: Int = 3,
    val saveLocation: String = "Movies/ScreenRecorderPro",
    val autoSave: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val floatingControlsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK
)
