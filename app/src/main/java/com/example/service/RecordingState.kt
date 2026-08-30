package com.example.service

sealed class RecordingStatus {
    object Idle : RecordingStatus()
    data class Countdown(val secondsRemaining: Int) : RecordingStatus()
    data class Recording(val durationMs: Long, val filePath: String) : RecordingStatus()
    data class Paused(val durationMs: Long, val filePath: String) : RecordingStatus()
    data class Finished(val filePath: String, val durationMs: Long) : RecordingStatus()
    data class Error(val message: String) : RecordingStatus()
}
