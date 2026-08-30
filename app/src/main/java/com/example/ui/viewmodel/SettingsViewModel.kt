package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SettingsRepository
import com.example.model.AudioSourceOption
import com.example.model.RecordingSettings
import com.example.model.ScreenOrientationOption
import com.example.model.ThemeMode
import com.example.model.VideoQuality
import com.example.util.StorageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context get() = getApplication()
    private val repository = SettingsRepository(context)

    val settings: StateFlow<RecordingSettings> = repository.settings

    private val _storageInfo = MutableStateFlow(StorageUtils.getStorageInfo(settings.value.videoQuality.bitrateKbps))
    val storageInfo: StateFlow<StorageUtils.StorageInfo> = _storageInfo.asStateFlow()

    private val _cacheSize = MutableStateFlow("0 B")
    val cacheSize: StateFlow<String> = _cacheSize.asStateFlow()

    // Dialog states
    private val _showPrivacyDialog = MutableStateFlow(false)
    val showPrivacyDialog: StateFlow<Boolean> = _showPrivacyDialog.asStateFlow()

    private val _showHelpDialog = MutableStateFlow(false)
    val showHelpDialog: StateFlow<Boolean> = _showHelpDialog.asStateFlow()

    private val _showAboutDialog = MutableStateFlow(false)
    val showAboutDialog: StateFlow<Boolean> = _showAboutDialog.asStateFlow()

    init {
        calculateCacheSize()
    }

    fun updateQuality(quality: VideoQuality) {
        repository.updateQuality(quality)
        _storageInfo.value = StorageUtils.getStorageInfo(quality.bitrateKbps)
    }

    fun updateFps(fps: Int) {
        repository.updateFps(fps)
    }

    fun updateAudioSource(source: AudioSourceOption) {
        repository.updateAudioSource(source)
    }

    fun updateOrientation(orientation: ScreenOrientationOption) {
        repository.updateOrientation(orientation)
    }

    fun updateTouchIndicators(show: Boolean) {
        repository.updateTouchIndicators(show)
    }

    fun updateCountdown(seconds: Int) {
        repository.updateCountdown(seconds)
    }

    fun updateSaveLocation(location: String) {
        repository.updateSaveLocation(location)
    }

    fun updateAutoSave(autoSave: Boolean) {
        repository.updateAutoSave(autoSave)
    }

    fun updateNotifications(enabled: Boolean) {
        repository.updateNotifications(enabled)
    }

    fun updateFloatingControls(enabled: Boolean) {
        repository.updateFloatingControls(enabled)
    }

    fun updateThemeMode(mode: ThemeMode) {
        repository.updateThemeMode(mode)
    }

    fun setPrivacyDialogVisible(show: Boolean) {
        _showPrivacyDialog.value = show
    }

    fun setHelpDialogVisible(show: Boolean) {
        _showHelpDialog.value = show
    }

    fun setAboutDialogVisible(show: Boolean) {
        _showAboutDialog.value = show
    }

    fun clearThumbnailCache() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val thumbDir = File(context.cacheDir, "thumbnails")
                if (thumbDir.exists()) {
                    thumbDir.deleteRecursively()
                }
                calculateCacheSize()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun calculateCacheSize() {
        viewModelScope.launch(Dispatchers.IO) {
            val thumbDir = File(context.cacheDir, "thumbnails")
            val size = if (thumbDir.exists()) {
                thumbDir.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
            } else 0L

            val formatted = when {
                size >= 1024 * 1024 -> String.format("%.2f MB", size / (1024.0 * 1024.0))
                size >= 1024 -> String.format("%.1f KB", size / 1024.0)
                else -> "$size B"
            }
            withContext(Dispatchers.Main) {
                _cacheSize.value = formatted
            }
        }
    }
}
