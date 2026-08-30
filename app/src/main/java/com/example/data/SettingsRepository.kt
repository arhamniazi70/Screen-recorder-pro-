package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AudioSourceOption
import com.example.model.RecordingSettings
import com.example.model.ScreenOrientationOption
import com.example.model.ThemeMode
import com.example.model.VideoQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("screen_recorder_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<RecordingSettings> = _settings.asStateFlow()

    private fun loadSettings(): RecordingSettings {
        val qualityName = prefs.getString(KEY_QUALITY, VideoQuality.FHD_1080P.name)
        val videoQuality = try {
            VideoQuality.valueOf(qualityName ?: VideoQuality.FHD_1080P.name)
        } catch (e: Exception) {
            VideoQuality.FHD_1080P
        }

        val fps = prefs.getInt(KEY_FPS, 60)

        val audioName = prefs.getString(KEY_AUDIO, AudioSourceOption.MICROPHONE.name)
        val audioSource = try {
            AudioSourceOption.valueOf(audioName ?: AudioSourceOption.MICROPHONE.name)
        } catch (e: Exception) {
            AudioSourceOption.MICROPHONE
        }

        val orientationName = prefs.getString(KEY_ORIENTATION, ScreenOrientationOption.AUTO.name)
        val orientation = try {
            ScreenOrientationOption.valueOf(orientationName ?: ScreenOrientationOption.AUTO.name)
        } catch (e: Exception) {
            ScreenOrientationOption.AUTO
        }

        val touchIndicators = prefs.getBoolean(KEY_TOUCH, false)
        val countdown = prefs.getInt(KEY_COUNTDOWN, 3)
        val saveLocation = prefs.getString(KEY_SAVE_LOC, "Movies/ScreenRecorderPro") ?: "Movies/ScreenRecorderPro"
        val autoSave = prefs.getBoolean(KEY_AUTO_SAVE, true)
        val notifications = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        val floatingControls = prefs.getBoolean(KEY_FLOATING, true)

        val themeName = prefs.getString(KEY_THEME, ThemeMode.DARK.name)
        val themeMode = try {
            ThemeMode.valueOf(themeName ?: ThemeMode.DARK.name)
        } catch (e: Exception) {
            ThemeMode.DARK
        }

        return RecordingSettings(
            videoQuality = videoQuality,
            fps = fps,
            audioSource = audioSource,
            orientation = orientation,
            showTouchIndicators = touchIndicators,
            countdownSeconds = countdown,
            saveLocation = saveLocation,
            autoSave = autoSave,
            notificationsEnabled = notifications,
            floatingControlsEnabled = floatingControls,
            themeMode = themeMode
        )
    }

    fun updateQuality(quality: VideoQuality) {
        prefs.edit().putString(KEY_QUALITY, quality.name).apply()
        _settings.value = _settings.value.copy(videoQuality = quality)
    }

    fun updateFps(fps: Int) {
        prefs.edit().putInt(KEY_FPS, fps).apply()
        _settings.value = _settings.value.copy(fps = fps)
    }

    fun updateAudioSource(source: AudioSourceOption) {
        prefs.edit().putString(KEY_AUDIO, source.name).apply()
        _settings.value = _settings.value.copy(audioSource = source)
    }

    fun updateOrientation(orientation: ScreenOrientationOption) {
        prefs.edit().putString(KEY_ORIENTATION, orientation.name).apply()
        _settings.value = _settings.value.copy(orientation = orientation)
    }

    fun updateTouchIndicators(show: Boolean) {
        prefs.edit().putBoolean(KEY_TOUCH, show).apply()
        _settings.value = _settings.value.copy(showTouchIndicators = show)
    }

    fun updateCountdown(seconds: Int) {
        prefs.edit().putInt(KEY_COUNTDOWN, seconds).apply()
        _settings.value = _settings.value.copy(countdownSeconds = seconds)
    }

    fun updateSaveLocation(location: String) {
        prefs.edit().putString(KEY_SAVE_LOC, location).apply()
        _settings.value = _settings.value.copy(saveLocation = location)
    }

    fun updateAutoSave(autoSave: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SAVE, autoSave).apply()
        _settings.value = _settings.value.copy(autoSave = autoSave)
    }

    fun updateNotifications(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()
        _settings.value = _settings.value.copy(notificationsEnabled = enabled)
    }

    fun updateFloatingControls(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FLOATING, enabled).apply()
        _settings.value = _settings.value.copy(floatingControlsEnabled = enabled)
    }

    fun updateThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    companion object {
        private const val KEY_QUALITY = "rec_quality"
        private const val KEY_FPS = "rec_fps"
        private const val KEY_AUDIO = "rec_audio"
        private const val KEY_ORIENTATION = "rec_orientation"
        private const val KEY_TOUCH = "rec_touch"
        private const val KEY_COUNTDOWN = "rec_countdown"
        private const val KEY_SAVE_LOC = "rec_save_loc"
        private const val KEY_AUTO_SAVE = "rec_auto_save"
        private const val KEY_NOTIFICATIONS = "rec_notifications"
        private const val KEY_FLOATING = "rec_floating"
        private const val KEY_THEME = "rec_theme"
    }
}
