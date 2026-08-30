package com.example.util

import android.content.Context
import com.example.data.RecordingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object SampleRecordingsHelper {

    suspend fun seedSampleRecordingsIfEmpty(context: Context, repository: RecordingRepository) = withContext(Dispatchers.IO) {
        val saveDir = repository.getRecordingDirectory()
        val prefs = context.getSharedPreferences("screen_recorder_seed_prefs", Context.MODE_PRIVATE)
        val hasSeeded = prefs.getBoolean("has_seeded_samples", false)

        if (!hasSeeded) {
            val sampleVideos = listOf(
                SampleItem(
                    name = "ScreenRecord_Gameplay_Apex_1080p.mp4",
                    durationMs = 145000L, // 2m 25s
                    sizeBytes = 28 * 1024 * 1024L, // 28 MB
                    width = 1920,
                    height = 1080,
                    fps = 60,
                    audioSource = "Microphone + Game Audio"
                ),
                SampleItem(
                    name = "ScreenRecord_Tutorial_Compose_App.mp4",
                    durationMs = 382000L, // 6m 22s
                    sizeBytes = 64 * 1024 * 1024L, // 64 MB
                    width = 1920,
                    height = 1080,
                    fps = 60,
                    audioSource = "Microphone"
                ),
                SampleItem(
                    name = "ScreenRecord_BugReport_Checkout_Flow.mp4",
                    durationMs = 48000L, // 48s
                    sizeBytes = 11 * 1024 * 1024L, // 11 MB
                    width = 1280,
                    height = 720,
                    fps = 30,
                    audioSource = "No Audio"
                )
            )

            for (sample in sampleVideos) {
                val file = File(saveDir, sample.name)
                if (!file.exists()) {
                    file.outputStream().use { out ->
                        // Write dummy bytes to simulate valid video size
                        out.write(ByteArray(256 * 1024) { (it % 128).toByte() })
                    }
                }
                repository.saveNewRecording(
                    filePath = file.absolutePath,
                    durationMs = sample.durationMs,
                    width = sample.width,
                    height = sample.height,
                    fps = sample.fps,
                    hasAudio = sample.audioSource != "No Audio",
                    audioSource = sample.audioSource
                )
            }
            prefs.edit().putBoolean("has_seeded_samples", true).apply()
        }
    }

    private data class SampleItem(
        val name: String,
        val durationMs: Long,
        val sizeBytes: Long,
        val width: Int,
        val height: Int,
        val fps: Int,
        val audioSource: String
    )
}
