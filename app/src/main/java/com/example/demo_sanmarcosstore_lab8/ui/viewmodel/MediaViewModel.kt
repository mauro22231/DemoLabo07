package com.example.demo_sanmarcosstore_lab8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.demo_sanmarcosstore_lab8.data.local.FileStorageManager
import com.example.demo_sanmarcosstore_lab8.data.local.entity.MediaEntity
import com.example.demo_sanmarcosstore_lab8.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MediaViewModel(
    private val mediaRepository: MediaRepository,
    private val fileStorage: FileStorageManager
) : ViewModel() {

    val mediaList = mediaRepository.allMedia.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val photoCount = mediaRepository.photoCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0
    )

    val videoCount = mediaRepository.videoCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0
    )

    fun newPhotoFile(): File {
        return fileStorage.newPhotoFile()
    }

    fun newVideoFile(): File {
        return fileStorage.newVideoFile()
    }

    fun onPhotoCaptured(
        filePath: String,
        widthPx: Int,
        heightPx: Int
    ) {
        viewModelScope.launch {
            mediaRepository.registerPhoto(
                filePath = filePath,
                widthPx = widthPx,
                heightPx = heightPx
            )
        }
    }

    fun onVideoCaptured(
        filePath: String,
        durationMs: Long
    ) {
        viewModelScope.launch {
            mediaRepository.registerVideo(
                filePath = filePath,
                durationMs = durationMs
            )
        }
    }

    fun delete(item: MediaEntity) {
        viewModelScope.launch {
            mediaRepository.delete(item)
        }
    }

    class Factory(
        private val mediaRepository: MediaRepository,
        private val fileStorage: FileStorageManager
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            return MediaViewModel(
                mediaRepository = mediaRepository,
                fileStorage = fileStorage
            ) as T
        }
    }
}