package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.RecordingRepository
import com.example.data.SettingsRepository
import com.example.model.RecordingEntity
import com.example.model.RecordingSettings
import com.example.service.RecordingStatus
import com.example.service.ScreenRecorderService
import com.example.util.SampleRecordingsHelper
import com.example.util.StorageUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecorderViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context get() = getApplication()
    private val database = AppDatabase.getInstance(context)
    val recordingRepository = RecordingRepository(context, database.recordingDao())
    val settingsRepository = SettingsRepository(context)

    val recordingStatus: StateFlow<RecordingStatus> = ScreenRecorderService.recordingStatusFlow

    val settings: StateFlow<RecordingSettings> = settingsRepository.settings

    val recentRecordings: StateFlow<List<RecordingEntity>> = recordingRepository.getRecentRecordings(4)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalRecordingsCount: StateFlow<Int> = recordingRepository.totalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalRecordingsSize: StateFlow<Long?> = recordingRepository.totalSize
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    private val _storageInfo = MutableStateFlow(StorageUtils.getStorageInfo(settings.value.videoQuality.bitrateKbps))
    val storageInfo: StateFlow<StorageUtils.StorageInfo> = _storageInfo.asStateFlow()

    private val _showPermissionDialog = MutableStateFlow(false)
    val showPermissionDialog: StateFlow<Boolean> = _showPermissionDialog.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _showFloatingControls = MutableStateFlow(false)
    val showFloatingControls: StateFlow<Boolean> = _showFloatingControls.asStateFlow()

    private var countdownJob: Job? = null

    init {
        viewModelScope.launch {
            SampleRecordingsHelper.seedSampleRecordingsIfEmpty(context, recordingRepository)
            refreshStorage()
        }
    }

    fun refreshStorage() {
        _storageInfo.value = StorageUtils.getStorageInfo(settings.value.videoQuality.bitrateKbps)
    }

    fun onStartRecordingRequested(onLaunchMediaProjection: () -> Unit) {
        val currentStorage = _storageInfo.value
        // Check if storage is critically low (< 50MB)
        if (currentStorage.freeBytes < 50 * 1024 * 1024L) {
            _errorMessage.value = "Insufficient storage space. Please free up at least 100MB to start recording."
            return
        }

        val countdownSecs = settings.value.countdownSeconds
        if (countdownSecs > 0) {
            startCountdown(countdownSecs, onLaunchMediaProjection)
        } else {
            onLaunchMediaProjection()
        }
    }

    private fun startCountdown(seconds: Int, onComplete: () -> Unit) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (i in seconds downTo 1) {
                ScreenRecorderService.setStatus(RecordingStatus.Countdown(i))
                delay(1000)
            }
            ScreenRecorderService.setStatus(RecordingStatus.Idle)
            onComplete()
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        ScreenRecorderService.setStatus(RecordingStatus.Idle)
    }

    fun startServiceRecording(resultCode: Int, data: Intent?) {
        val intent = Intent(context, ScreenRecorderService::class.java).apply {
            action = ScreenRecorderService.ACTION_START
            putExtra(ScreenRecorderService.EXTRA_RESULT_CODE, resultCode)
            putExtra(ScreenRecorderService.EXTRA_RESULT_DATA, data)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        if (settings.value.floatingControlsEnabled) {
            _showFloatingControls.value = true
        }
    }

    fun pauseRecording() {
        val intent = Intent(context, ScreenRecorderService::class.java).apply {
            action = ScreenRecorderService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    fun resumeRecording() {
        val intent = Intent(context, ScreenRecorderService::class.java).apply {
            action = ScreenRecorderService.ACTION_RESUME
        }
        context.startService(intent)
    }

    fun stopRecording() {
        val intent = Intent(context, ScreenRecorderService::class.java).apply {
            action = ScreenRecorderService.ACTION_STOP
        }
        context.startService(intent)
        _showFloatingControls.value = false
        refreshStorage()
    }

    fun toggleFloatingControls() {
        _showFloatingControls.value = !_showFloatingControls.value
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    fun showPermissionExplanation(show: Boolean) {
        _showPermissionDialog.value = show
    }
}
