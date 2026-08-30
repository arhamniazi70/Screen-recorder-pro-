package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.model.RecordingEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class RecordingRepository(
    private val context: Context,
    private val recordingDao: RecordingDao
) {
    val allRecordings: Flow<List<RecordingEntity>> = recordingDao.getAllRecordings()
    val totalCount: Flow<Int> = recordingDao.getRecordingsCount()
    val totalSize: Flow<Long?> = recordingDao.getTotalSizeBytes()

    fun getRecentRecordings(limit: Int = 5): Flow<List<RecordingEntity>> {
        return recordingDao.getRecentRecordings(limit)
    }

    fun getRecordingById(id: Long): Flow<RecordingEntity?> {
        return recordingDao.getRecordingById(id)
    }

    suspend fun saveNewRecording(
        filePath: String,
        durationMs: Long,
        width: Int,
        height: Int,
        fps: Int,
        hasAudio: Boolean,
        audioSource: String
    ): Long = withContext(Dispatchers.IO) {
        val file = File(filePath)
        val title = file.name
        val sizeBytes = if (file.exists()) file.length() else 0L

        // Generate and save thumbnail
        val thumbnailPath = generateThumbnail(filePath)

        val entity = RecordingEntity(
            title = title,
            filePath = filePath,
            durationMs = durationMs,
            fileSizeBytes = sizeBytes,
            width = width,
            height = height,
            fps = fps,
            hasAudio = hasAudio,
            audioSource = audioSource,
            createdAt = System.currentTimeMillis(),
            thumbnailPath = thumbnailPath
        )
        recordingDao.insertRecording(entity)
    }

    suspend fun renameRecording(recording: RecordingEntity, newTitle: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val formattedNewTitle = if (newTitle.endsWith(".mp4", ignoreCase = true)) newTitle else "$newTitle.mp4"
            val oldFile = File(recording.filePath)
            if (oldFile.exists()) {
                val newFile = File(oldFile.parentFile, formattedNewTitle)
                val success = oldFile.renameTo(newFile)
                if (success) {
                    val updatedEntity = recording.copy(
                        title = formattedNewTitle,
                        filePath = newFile.absolutePath
                    )
                    recordingDao.updateRecording(updatedEntity)
                    return@withContext true
                }
            }
            val updatedEntity = recording.copy(title = formattedNewTitle)
            recordingDao.updateRecording(updatedEntity)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteRecording(recording: RecordingEntity) = withContext(Dispatchers.IO) {
        try {
            val file = File(recording.filePath)
            if (file.exists()) {
                file.delete()
            }
            recording.thumbnailPath?.let { thumbPath ->
                val thumbFile = File(thumbPath)
                if (thumbFile.exists()) {
                    thumbFile.delete()
                }
            }
            recordingDao.deleteRecording(recording)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteRecordingById(id: Long) = withContext(Dispatchers.IO) {
        recordingDao.deleteRecordingById(id)
    }

    private fun generateThumbnail(videoPath: String): String? {
        val videoFile = File(videoPath)
        if (!videoFile.exists() || videoFile.length() == 0L) return null

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(videoPath)
            val bitmap = retriever.getFrameAtTime(1000000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime

            if (bitmap != null) {
                val thumbDir = File(context.cacheDir, "thumbnails")
                if (!thumbDir.exists()) thumbDir.mkdirs()

                val thumbFile = File(thumbDir, "thumb_${System.currentTimeMillis()}.jpg")
                FileOutputStream(thumbFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
                bitmap.recycle()
                thumbFile.absolutePath
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun getShareUri(filePath: String): Uri? {
        val file = File(filePath)
        if (!file.exists()) return null
        return try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            null
        }
    }

    fun getRecordingDirectory(): File {
        val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
            ?: File(context.filesDir, "recordings")
        val appDir = File(moviesDir, "ScreenRecorderPro")
        if (!appDir.exists()) {
            appDir.mkdirs()
        }
        return appDir
    }
}
