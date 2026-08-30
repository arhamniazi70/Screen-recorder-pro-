package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Int = 60,
    val hasAudio: Boolean = true,
    val audioSource: String = "Microphone",
    val createdAt: Long = System.currentTimeMillis(),
    val thumbnailPath: String? = null
)
