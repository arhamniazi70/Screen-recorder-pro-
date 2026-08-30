package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.RecordingRepository
import com.example.model.RecordingEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    DATE_DESC("Newest First"),
    DATE_ASC("Oldest First"),
    SIZE_DESC("Largest Size"),
    DURATION_DESC("Longest Duration"),
    NAME_ASC("Name (A - Z)")
}

class RecordingsViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context get() = getApplication()
    private val database = AppDatabase.getInstance(context)
    val recordingRepository = RecordingRepository(context, database.recordingDao())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.DATE_DESC)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    val filteredRecordings: StateFlow<List<RecordingEntity>> = combine(
        recordingRepository.allRecordings,
        _searchQuery,
        _sortOption
    ) { recordings, query, sort ->
        var list = if (query.isBlank()) {
            recordings
        } else {
            recordings.filter { it.title.contains(query, ignoreCase = true) }
        }

        when (sort) {
            SortOption.DATE_DESC -> list.sortedByDescending { it.createdAt }
            SortOption.DATE_ASC -> list.sortedBy { it.createdAt }
            SortOption.SIZE_DESC -> list.sortedByDescending { it.fileSizeBytes }
            SortOption.DURATION_DESC -> list.sortedByDescending { it.durationMs }
            SortOption.NAME_ASC -> list.sortedBy { it.title.lowercase() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dialog States
    private val _recordingToDelete = MutableStateFlow<RecordingEntity?>(null)
    val recordingToDelete: StateFlow<RecordingEntity?> = _recordingToDelete.asStateFlow()

    private val _recordingToRename = MutableStateFlow<RecordingEntity?>(null)
    val recordingToRename: StateFlow<RecordingEntity?> = _recordingToRename.asStateFlow()

    private val _recordingForDetails = MutableStateFlow<RecordingEntity?>(null)
    val recordingForDetails: StateFlow<RecordingEntity?> = _recordingForDetails.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onSortOptionChanged(option: SortOption) {
        _sortOption.value = option
    }

    fun promptDelete(recording: RecordingEntity) {
        _recordingToDelete.value = recording
    }

    fun dismissDeleteDialog() {
        _recordingToDelete.value = null
    }

    fun confirmDelete() {
        val target = _recordingToDelete.value ?: return
        viewModelScope.launch {
            recordingRepository.deleteRecording(target)
            _recordingToDelete.value = null
        }
    }

    fun promptRename(recording: RecordingEntity) {
        _recordingToRename.value = recording
    }

    fun dismissRenameDialog() {
        _recordingToRename.value = null
    }

    fun confirmRename(newTitle: String) {
        val target = _recordingToRename.value ?: return
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            recordingRepository.renameRecording(target, newTitle)
            _recordingToRename.value = null
        }
    }

    fun showDetails(recording: RecordingEntity) {
        _recordingForDetails.value = recording
    }

    fun dismissDetailsDialog() {
        _recordingForDetails.value = null
    }

    fun getShareUri(recording: RecordingEntity): Uri? {
        return recordingRepository.getShareUri(recording.filePath)
    }
}
